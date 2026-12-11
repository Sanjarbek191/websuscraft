package com.websus.websuscraft;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** GLES 2.0 voxel renderer: textured chunk meshes, fog, face shading. */
public class GLES20Renderer implements GLSurfaceView.Renderer {
    private static final String TAG = "WebsusCraft";
    private static final long SEED = 1337L;
    private static final int RADIUS_CHUNKS = 5;      // 4..6 as requested
    private static final float FOG_NEAR = 42f;
    private static final float FOG_FAR = 86f;        // ~5.4 chunks in blocks
    private static final float[] SKY = {0.55f, 0.75f, 1.0f, 1f};

    public World world;
    public Player player;
    public TexAtlas atlas;
    private int atlasTex;
    private int prog;
    private int aPos, aUv, aShade, uMvp, uModelView, uFogColor, uFogNear, uFogFar;

    private final float[] mvp = new float[16];
    private final float[] proj = new float[16];
    private final float[] view = new float[16];
    private final float[] modelView = new float[16];

    private static class GpuMesh {
        FloatBuffer pos, uv, shade;
        ShortBuffer idx;
        int indexCount;
    }
    private final Map<Long, GpuMesh> gpu = new HashMap<>();
    private final Map<Long, ChunkMesh> cpu = new HashMap<>(); // java-side cache, rebuilt when visDirty

    private long lastFrameNs = 0;
    private float fpsEmaVal = 0f;
    private int frameN = 0;

    // movement input, set from MainActivity touch handlers (GL thread reads)
    public volatile float joyX = 0f, joyY = 0f; // -1..1, joyY: forward is -1 (up on screen)
    public volatile boolean jumpHeld = false;
    public volatile boolean destroyHeld = false;
    public volatile boolean placeHeld = false;
    public volatile int selectedBlock = -1;
    public volatile int brokenCount = 0;
    public volatile int placedCount = 0;
    public volatile float fpsEma = 0f;
    int hitX, hitY, hitZ;
    int lastHitEmptyX = Integer.MIN_VALUE, lastHitEmptyY, lastHitEmptyZ;

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        world = new World(SEED);
        player = new Player();
        // Spawn on dry land: spiral outward from the origin for a column
        // whose top is above sea level, so the player never starts underwater.
        double sx = 8.5, sz = 8.5;
        int top = world.topSolid((int) sx, (int) sz);
        search:
        for (int r = 0; r <= 320; r += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int t = world.topSolid((int) (8.5 + dx), (int) (8.5 + dz));
                    if (t > World.SEA && t < World.H - 20) {
                        sx = 8.5 + dx;
                        sz = 8.5 + dz;
                        top = t;
                        break search;
                    }
                }
            }
        }
        player.x = sx;
        player.z = sz;
        player.y = top + 2;
        player.yaw = -Math.PI / 2;
        player.pitch = -0.05;

        atlas = new TexAtlas();
        atlasTex = uploadAtlas(atlas);

        prog = buildProgram();
        aPos = GLES20.glGetAttribLocation(prog, "aPos");
        aUv = GLES20.glGetAttribLocation(prog, "aUv");
        aShade = GLES20.glGetAttribLocation(prog, "aShade");
        uMvp = GLES20.glGetUniformLocation(prog, "uMvp");
        uModelView = GLES20.glGetUniformLocation(prog, "uModelView");
        uFogColor = GLES20.glGetUniformLocation(prog, "uFogColor");
        uFogNear = GLES20.glGetUniformLocation(prog, "uFogNear");
        uFogFar = GLES20.glGetUniformLocation(prog, "uFogFar");

        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_BACK);
        GLES20.glClearColor(SKY[0], SKY[1], SKY[2], 1f);
        Log.i(TAG, "GL created, spawn y=" + player.y + " top=" + top);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        float aspect = height == 0 ? 1f : (float) width / height;
        Matrix.perspectiveM(proj, 0, 75f, aspect, 0.1f, 300f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = lastFrameNs == 0 ? 1f / 60f : (now - lastFrameNs) / 1e9f;
        lastFrameNs = now;
        if (dt <= 0) dt = 1f / 60f;
        if (dt > 0.1f) dt = 0.1f;
        float inst = 1f / dt;
        fpsEmaVal = fpsEmaVal == 0 ? inst : fpsEmaVal * 0.92f + inst * 0.08f;
        fpsEma = fpsEmaVal;
        if (++frameN % 120 == 0) {
            Log.i(TAG, "fps~" + (int) fpsEma + " ms=" + (int) (dt * 1000)
                    + " chunks=" + gpu.size() + " px=" + (int) player.x + ","
                    + (int) player.y + "," + (int) player.z + " broken=" + brokenCount + " placed=" + placedCount + " sel=" + selectedBlock);
        }

        updatePlayer(dt);
        streamChunks();

        // view matrix from yaw/pitch (same basis as desktop Renderer)
        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double cy = Math.cos(player.yaw), sy = Math.sin(player.yaw);
        double fx = cp * cy, fy = sp, fz = cp * sy;
        double ex = player.x, ey = player.eyeY(), ez = player.z;
        float[] look = new float[16];
        Matrix.setLookAtM(look, 0,
                (float) ex, (float) ey, (float) ez,
                (float) (ex + fx), (float) (ey + fy), (float) (ez + fz),
                0f, 1f, 0f);
        System.arraycopy(look, 0, view, 0, 16);
        Matrix.multiplyMM(mvp, 0, proj, 0, view, 0);
        // modelView (identity model) gives view-space depth for fog
        System.arraycopy(view, 0, modelView, 0, 16);

        // handle destroy/place per frame when held
        if (destroyHeld) {
            int id = player.selectedBlock;
            if (id >= 0) {
                int bx = hitX, by = hitY, bz = hitZ;
                world.set(bx, by, bz, Blocks.AIR);
                brokenCount++;
            }
            destroyHeld = false; // single press per tap
        }
        if (placeHeld) {
            int bx = lastHitEmptyX, by = lastHitEmptyY, bz = lastHitEmptyZ;
            if (bx != Integer.MIN_VALUE) {
                world.set(bx, by, bz, Blocks.GRASS);
                placedCount++;
            }
            placeHeld = false; // single press per tap
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(prog);
        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uModelView, 1, false, modelView, 0);
        GLES20.glUniform4f(uFogColor, SKY[0] * 0.92f, SKY[1] * 0.95f, SKY[2], 1f);
        GLES20.glUniform1f(uFogNear, FOG_NEAR);
        GLES20.glUniform1f(uFogFar, FOG_FAR);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, atlasTex);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(prog, "uTex"), 0);

        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aUv);
        GLES20.glEnableVertexAttribArray(aShade);
        for (GpuMesh m : gpu.values()) {
            if (m.indexCount == 0) continue;
            GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, m.pos);
            GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 0, m.uv);
            GLES20.glVertexAttribPointer(aShade, 1, GLES20.GL_FLOAT, false, 0, m.shade);
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, m.indexCount,
                    GLES20.GL_UNSIGNED_SHORT, m.idx);
        }
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aUv);
        GLES20.glDisableVertexAttribArray(aShade);
    }

    private long joyLogNs;
    private void updatePlayer(float dt) {
        double forward = -joyY;   // joystick up (joyY<0) => forward
        double strafe = joyX;
        if (Math.abs(joyX) > 0.02 || Math.abs(joyY) > 0.02) {
            long now = System.nanoTime();
            if (now - joyLogNs > 1_000_000_000L) {
                joyLogNs = now;
                Log.i(TAG, "joy x=" + joyX + " y=" + joyY + " yaw=" + player.yaw);
            }
        }
        double speed = 4.3;
        player.step(world, dt, forward, strafe, jumpHeld, false, false, speed);
        // raycast to find selected block in front of player
        player.selectedBlock = raycastBlock();
    }

    /** Raycast from player eye position forward to find first solid block. Returns block id or -1. */
    private int raycastBlock() {
        double ox = player.x;
        double oy = player.eyeY();
        double oz = player.z;
        double dirX = player.dirX();
        double dirZ = player.dirZ();
        double dirY = Math.sin(player.pitch);
        // sample along the ray up to 5 blocks
        for (float t = 0.5f; t <= 5.0f; t += 0.25f) {
            int bx = (int) Math.floor(ox + dirX * t);
            int by = (int) Math.floor(oy + dirY * t);
            int bz = (int) Math.floor(oz + dirZ * t);
            int id = world.get(bx, by, bz);
            if (id != Blocks.AIR && Blocks.solid(id)) {
                hitX = bx; hitY = by; hitZ = bz;
                int px = bx - (dirX > 0 ? 1 : dirX < 0 ? -1 : 0);
                int pz = bz - (dirZ > 0 ? 1 : dirZ < 0 ? -1 : 0);
                int py = by - (dirY > 0 ? 1 : dirY < 0 ? -1 : 0);
                lastHitEmptyX = px; lastHitEmptyY = py; lastHitEmptyZ = pz;
                return id;
            }
            lastHitEmptyX = bx; lastHitEmptyY = by; lastHitEmptyZ = bz;
        }
        return -1;
    }

    private void streamChunks() {
        double px = player.x, pz = player.z;
        int made = world.ensureAround(px, pz, RADIUS_CHUNKS, 3);
        world.buildVis(3);
        world.evict(px, pz, RADIUS_CHUNKS);

        int pcx = (int) Math.floor(px / World.CHUNK);
        int pcz = (int) Math.floor(pz / World.CHUNK);
        // build/rebuild meshes for loaded chunks near player, a few per frame
        int budget = 3;
        for (int dz = -RADIUS_CHUNKS; dz <= RADIUS_CHUNKS && budget > 0; dz++) {
            for (int dx = -RADIUS_CHUNKS; dx <= RADIUS_CHUNKS && budget > 0; dx++) {
                long k = World.key(pcx + dx, pcz + dz);
                World.Chunk c = world.loaded(pcx + dx, pcz + dz);
                if (c == null) continue;
                if (c.visDirty) continue; // wait until buildVis cleared it
                GpuMesh g = gpu.get(k);
                ChunkMesh cm = cpu.get(k);
                int ver = meshVersion.getOrDefault(k, -1);
                if (g == null || cm == null || ver != c.meshVersion) {
                    ChunkMesh nm = ChunkMesh.build(world, c);
                    cpu.put(k, nm);
                    gpu.put(k, toGpu(nm));
                    meshVersion.put(k, c.meshVersion);
                    budget--;
                }
            }
        }
        // drop far meshes
        int limit = RADIUS_CHUNKS + 1;
        Iterator<Map.Entry<Long, GpuMesh>> it = gpu.entrySet().iterator();
        while (it.hasNext()) {
            long k = it.next().getKey();
            int cx = (int) (k >> 32), cz = (int) k;
            if (Math.abs(cx - pcx) > limit || Math.abs(cz - pcz) > limit) {
                it.remove();
                cpu.remove(k);
                meshVersion.remove(k);
            }
        }
    }

    private final Map<Long, Integer> meshVersion = new HashMap<>(); // key -> version built
    private final Map<Long, Integer> meshBuiltFrame = new HashMap<>();

    private GpuMesh toGpu(ChunkMesh m) {
        GpuMesh g = new GpuMesh();
        g.pos = ChunkMesh.toBuffer(m.pos);
        g.uv = ChunkMesh.toBuffer(m.uv);
        g.shade = ChunkMesh.toBuffer(m.shade);
        g.idx = ChunkMesh.toBuffer(m.idx);
        g.indexCount = m.indexCount;
        return g;
    }

    private int uploadAtlas(TexAtlas at) {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocateDirect(at.px.length * 4);
        buf.order(java.nio.ByteOrder.nativeOrder());
        buf.asIntBuffer().put(at.px);
        buf.position(0);
        // GL texImage2D expects rows bottom-to-top; our atlas rows are top-to-bottom,
        // so flip vertically here by uploading with row 0 at v=0 — handled in TexAtlas.uvs.
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, TexAtlas.W, TexAtlas.H, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf);
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
        return tex[0];
    }

    private int buildProgram() {
        String vs =
                "attribute vec3 aPos;\n" +
                "attribute vec2 aUv;\n" +
                "attribute float aShade;\n" +
                "uniform mat4 uMvp;\n" +
                "uniform mat4 uModelView;\n" +
                "varying vec2 vUv;\n" +
                "varying float vShade;\n" +
                "varying float vDist;\n" +
                "void main(){\n" +
                "  vec4 mv = uModelView * vec4(aPos, 1.0);\n" +
                "  gl_Position = uMvp * vec4(aPos, 1.0);\n" +
                "  vUv = aUv;\n" +
                "  vShade = aShade;\n" +
                "  vDist = -mv.z;\n" +
                "}\n";
        String fs =
                "precision mediump float;\n" +
                "varying vec2 vUv;\n" +
                "varying float vShade;\n" +
                "varying float vDist;\n" +
                "uniform sampler2D uTex;\n" +
                "uniform vec4 uFogColor;\n" +
                "uniform float uFogNear;\n" +
                "uniform float uFogFar;\n" +
                "void main(){\n" +
                "  vec4 c = texture2D(uTex, vUv);\n" +
                "  if (c.a < 0.01) discard;\n" +
                "  c.rgb *= vShade;\n" +
                "  float f = clamp((vDist - uFogNear) / max(uFogFar - uFogNear, 0.001), 0.0, 1.0);\n" +
                "  c.rgb = mix(c.rgb, uFogColor.rgb, f*f);\n" +
                "  gl_FragColor = c;\n" +
                "}\n";
        int v = compile(GLES20.GL_VERTEX_SHADER, vs);
        int f = compile(GLES20.GL_FRAGMENT_SHADER, fs);
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, v);
        GLES20.glAttachShader(p, f);
        GLES20.glLinkProgram(p);
        int[] st = new int[1];
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, st, 0);
        if (st[0] == 0) throw new RuntimeException("link: " + GLES20.glGetProgramInfoLog(p));
        return p;
    }

    private int compile(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        int[] st = new int[1];
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, st, 0);
        if (st[0] == 0) throw new RuntimeException("shader: " + GLES20.glGetShaderInfoLog(s));
        return s;
    }
}
