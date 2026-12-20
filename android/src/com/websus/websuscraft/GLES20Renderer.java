package com.websus.websuscraft;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** GLES 2.0 voxel renderer: one greedy mesh source, frustum culling,
 *  opaque pass first, then transparent pass (water, glass, leaves)
 *  back-to-front with blending. Chunk generation runs on a worker thread. */
public class GLES20Renderer implements GLSurfaceView.Renderer {
    private static final String TAG = "WebsusCraft";
    /** World seed. One seed always gives the same world. */
    public volatile long seed = 1337L;
    private volatile long pendingSeed = Long.MIN_VALUE;
    /** Block that the Qo'yish button places. */
    public volatile int buildBlock = Blocks.GRASS;
    /** Render distance in chunks, set by the settings window (2..8). */
    public volatile int renderDistChunks = 4;
    /** Field of view in degrees, set by the settings window (60..110). */
    public volatile float fov = 75f;
    private float aspect = 1f;
    private boolean projDirty = true;
    private static final float[] SKY = {0.55f, 0.75f, 1.0f, 1f};
    private static final float[] WATER_FOG = {0.07f, 0.2f, 0.36f, 1f};

    public World world;
    public Player player;
    public TexAtlas atlas;
    private int atlasTex;
    private int prog;
    private int aPos, aUv, aShade, aSlot;
    private int uMvp, uModelView, uFogColor, uFogNear, uFogFar, uCols, uRows, uTileMap;

    private final float[] mvp = new float[16];
    private final float[] proj = new float[16];
    private final float[] view = new float[16];
    private final float[] modelView = new float[16];
    private final float[] planes = new float[24];
    private final StringBuilder logLine = new StringBuilder();

    public volatile int lastDrawCalls;
    public volatile int lastTransparentDrawCalls;
    public volatile int lastVisibleChunks;

    private static class GpuMesh {
        FloatBuffer pos, uv, shade, slot;
        ShortBuffer idx;
        int indexCount;
        int minY, maxY;
    }
    private static class Entry {
        GpuMesh opaque;
        GpuMesh trans;
        int version;
        int cx, cz;
        float sortDist;
    }
    private final Map<Long, Entry> meshes = new HashMap<>();
    private final Map<Long, Integer> meshVersion = new HashMap<>();
    private final ArrayList<Entry> visible = new ArrayList<>();

    // Chunk meshes are built on a worker thread so the GL thread never stalls
    // on a big chunk. Finished meshes are installed in small batches per frame.
    private static final class MeshJob {
        long key;
        int cx, cz, version, gen;
        GpuMesh opaque, trans;
    }
    private static final class MeshTask implements Runnable {
        private final GLES20Renderer r;
        private final World w;
        private final World.Chunk c;
        private final long key;
        private final int version, gen;
        MeshTask(GLES20Renderer r, World w, World.Chunk c, long key, int version, int gen) {
            this.r = r; this.w = w; this.c = c; this.key = key;
            this.version = version; this.gen = gen;
        }
        @Override public void run() {
            try {
                ChunkMesh nm = ChunkMesh.build(w, c);
                MeshJob j = new MeshJob();
                j.key = key; j.cx = c.cx; j.cz = c.cz;
                j.version = version; j.gen = gen;
                j.opaque = nm.indexCount > 0 ? toGpu(nm) : null;
                j.trans = nm.trans != null ? toGpu(nm.trans) : null;
                if (gen == r.meshGen) r.meshReady.add(j);
            } catch (RuntimeException e) {
                Log.w(TAG, "mesh build failed", e);
            } finally {
                r.meshInFlight.remove(key, version);
            }
        }
    }
    private final java.util.concurrent.ExecutorService meshPool =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "ChunkMesh");
                t.setDaemon(true);
                return t;
            });
    private final java.util.concurrent.ConcurrentHashMap<Long, Integer> meshInFlight =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.concurrent.ConcurrentLinkedQueue<MeshJob> meshReady =
            new java.util.concurrent.ConcurrentLinkedQueue<>();
    private volatile int meshGen = 0;

    private long lastFrameNs = 0;
    private long lastLogNs = 0;
    private float fpsEmaVal = 0f;
    private int frameN = 0;
    private boolean evictDue;

    public volatile float joyX = 0f, joyY = 0f;
    public volatile boolean jumpHeld = false;
    public volatile boolean destroyHeld = false;
    public volatile boolean placeHeld = false;
    public volatile int selectedBlock = -1;
    public volatile int brokenCount = 0;
    public volatile int placedCount = 0;
    public volatile float fpsEma = 0f;
    int hitX, hitY, hitZ;
    int lastHitEmptyX = Integer.MIN_VALUE, lastHitEmptyY, lastHitEmptyZ;
    private boolean hasTarget = false;
    private final float[] look = new float[16];

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        if (!loadSaved()) {
            world = new World(seed);
            player = new Player();
            spawnOnLand();
        }

        atlas = new TexAtlas();
        atlasTex = uploadAtlas(atlas);

        prog = buildProgram();
        aPos = GLES20.glGetAttribLocation(prog, "aPos");
        aUv = GLES20.glGetAttribLocation(prog, "aUv");
        aShade = GLES20.glGetAttribLocation(prog, "aShade");
        aSlot = GLES20.glGetAttribLocation(prog, "aSlot");
        uMvp = GLES20.glGetUniformLocation(prog, "uMvp");
        uModelView = GLES20.glGetUniformLocation(prog, "uModelView");
        uFogColor = GLES20.glGetUniformLocation(prog, "uFogColor");
        uFogNear = GLES20.glGetUniformLocation(prog, "uFogNear");
        uFogFar = GLES20.glGetUniformLocation(prog, "uFogFar");
        uCols = GLES20.glGetUniformLocation(prog, "uCols");
        uRows = GLES20.glGetUniformLocation(prog, "uRows");
        uTileMap = GLES20.glGetUniformLocation(prog, "uTileMap");

        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_BACK);
        GLES20.glClearColor(SKY[0], SKY[1], SKY[2], 1f);
        world.asyncRequest(player.x, player.z, clampDist());
        Log.i(TAG, "GL created, seed=" + seed + " spawn y=" + player.y);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        aspect = height == 0 ? 1f : (float) width / height;
        updateProjection();
    }

    /** Render distance clamped to the supported range. */
    public int clampDist() {
        int d = renderDistChunks;
        if (d < 2) d = 2;
        if (d > 8) d = 8;
        return d;
    }

    /** Sets the field of view, clamped to 60..110 degrees. */
    public void setFov(float deg) {
        fov = Math.max(60f, Math.min(110f, deg));
        projDirty = true;
    }

    public void setRenderDistChunks(int d) {
        renderDistChunks = Math.max(2, Math.min(8, d));
    }

    /** Rebuilds the projection matrix after a FOV or render distance change. */
    public void updateProjection() {
        float f = Math.max(60f, Math.min(110f, fov));
        Matrix.perspectiveM(proj, 0, f, aspect, 0.1f, Math.max(200f, clampDist() * World.CHUNK + 60f));
        projDirty = false;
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
        if (now - lastLogNs > 2_000_000_000L) {
            lastLogNs = now;
            logLine.setLength(0);
            logLine.append("fps=").append((int) fpsEma)
                    .append(" draw=").append(lastDrawCalls)
                    .append(" trans=").append(lastTransparentDrawCalls)
                    .append(" visChunks=").append(lastVisibleChunks)
                    .append(" meshes=").append(meshes.size())
                    .append(" loaded=").append(world.loadedCount())
                    .append(" pending=").append(world.asyncPendingCount())
                    .append(" px=").append((int) player.x).append(',').append((int) player.y).append(',').append((int) player.z)
                    .append(" broken=").append(brokenCount).append(" placed=").append(placedCount);
            Log.i(TAG, logLine.toString());
        }

        if (projDirty) updateProjection();
        applyPendingSeed();
        updatePlayer(dt);
        streamChunks();

        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double cy = Math.cos(player.yaw), sy = Math.sin(player.yaw);
        double fx = cp * cy, fy = sp, fz = cp * sy;
        double ex = player.x, ey = player.eyeY(), ez = player.z;
        Matrix.setLookAtM(look, 0,
                (float) ex, (float) ey, (float) ez,
                (float) (ex + fx), (float) (ey + fy), (float) (ez + fz),
                0f, 1f, 0f);
        System.arraycopy(look, 0, view, 0, 16);
        Matrix.multiplyMM(mvp, 0, proj, 0, view, 0);
        System.arraycopy(view, 0, modelView, 0, 16);
        extractPlanes();

        if (destroyHeld) {
            int id = selectedBlock;
            if (hasTarget && id > 0 && id != Blocks.BEDROCK && id != Blocks.WATER && hitY >= 1) {
                world.set(hitX, hitY, hitZ, Blocks.AIR);
                brokenCount++;
                Sound.playBlock("break");
            }
            destroyHeld = false;
        }
        if (placeHeld) {
            int bx = lastHitEmptyX, by = lastHitEmptyY, bz = lastHitEmptyZ;
            if (hasTarget && bx != Integer.MIN_VALUE && by >= 0 && by < World.H
                    && Blocks.placeable(buildBlock)
                    && !Blocks.solid(world.get(bx, by, bz))
                    && !overlapsPlayer(bx, by, bz)) {
                world.set(bx, by, bz, buildBlock);
                placedCount++;
                Sound.playBlock("place");
            }
            placeHeld = false;
        }

        boolean underwater = world.get((int) Math.floor(ex), (int) Math.floor(ey), (int) Math.floor(ez)) == Blocks.WATER;
        if (underwater) {
            GLES20.glClearColor(WATER_FOG[0], WATER_FOG[1], WATER_FOG[2], 1f);
        } else {
            GLES20.glClearColor(SKY[0], SKY[1], SKY[2], 1f);
        }

        visible.clear();
        int draws = 0;
        for (Entry e : meshes.values()) {
            if (chunkInFrustum(e.cx, e.cz, e.opaque != null ? e.opaque.minY : 0,
                    e.opaque != null ? e.opaque.maxY : World.H)) {
                double dx = e.cx * World.CHUNK + 8 - ex;
                double dz = e.cz * World.CHUNK + 8 - ez;
                e.sortDist = (float) (dx * dx + dz * dz);
                visible.add(e);
            }
        }
        lastVisibleChunks = visible.size();

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(prog);
        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uModelView, 1, false, modelView, 0);
        if (underwater) {
            GLES20.glUniform4f(uFogColor, WATER_FOG[0], WATER_FOG[1], WATER_FOG[2], 1f);
            GLES20.glUniform1f(uFogNear, 0f);
            GLES20.glUniform1f(uFogFar, 28f);
        } else {
            int bf = world.fogAt((int) Math.floor(ex), (int) Math.floor(ez));
            float fr = (((bf >> 16) & 255) / 255f + SKY[0]) * 0.5f;
            float fg = (((bf >> 8) & 255) / 255f + SKY[1]) * 0.5f;
            float fb = ((bf & 255) / 255f + SKY[2]) * 0.5f;
            GLES20.glUniform4f(uFogColor, fr, fg, fb, 1f);
            float fogFar = clampDist() * World.CHUNK - 6f;
            if (fogFar < 24f) fogFar = 24f;
            GLES20.glUniform1f(uFogNear, fogFar * 0.55f);
            GLES20.glUniform1f(uFogFar, fogFar);
        }
        GLES20.glUniform1f(uCols, TexAtlas.COLS);
        GLES20.glUniform1f(uRows, TexAtlas.ROWS);
        GLES20.glUniform3f(uTileMap, TexAtlas.CELL / (float) TexAtlas.W,
                TexAtlas.PAD / (float) TexAtlas.W, TexAtlas.TILE / (float) TexAtlas.W);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, atlasTex);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(prog, "uTex"), 0);

        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aUv);
        GLES20.glEnableVertexAttribArray(aShade);
        GLES20.glEnableVertexAttribArray(aSlot);
        GLES20.glDisable(GLES20.GL_BLEND);
        int transparentDraws = 0;
        for (Entry e : visible) {
            if (e.opaque != null && e.opaque.indexCount > 0) {
                drawMesh(e.opaque);
                draws++;
            }
        }
        // Transparent: farthest chunks first.
        visible.sort((a, b) -> Float.compare(b.sortDist, a.sortDist));
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        for (Entry e : visible) {
            if (e.trans != null && e.trans.indexCount > 0) {
                drawMesh(e.trans);
                transparentDraws++;
            }
        }
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aUv);
        GLES20.glDisableVertexAttribArray(aShade);
        GLES20.glDisableVertexAttribArray(aSlot);
        lastDrawCalls = draws;
        lastTransparentDrawCalls = transparentDraws;
    }

    /** Name of the Android save, the same as on the desktop. */
    public static final String WORLD_NAME = "dunyo";

    /** Reads the last save into a fresh world. False when there is none. */
    private boolean loadSaved() {
        if (!SaveGame.exists(WORLD_NAME)) return false;
        try {
            SaveGame.Data d = SaveGame.readLevel(WORLD_NAME);
            World w = new World(d.seed);
            SaveGame.readEdits(WORLD_NAME, w);
            world = w;
            player = new Player();
            player.x = d.x;
            player.y = d.y;
            player.z = d.z;
            player.yaw = d.yaw;
            player.pitch = d.pitch;
            seed = d.seed;
            if (d.slot >= 0 && d.slot < 9 && d.hotbar[d.slot] > 0 && d.hotbar[d.slot] < Blocks.COUNT) {
                buildBlock = d.hotbar[d.slot];
            }
            Log.i(TAG, "save loaded seed=" + seed + " at " + d.x + "," + d.y + "," + d.z);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "save could not be read, new world starts", e);
            return false;
        }
    }

    /** Writes the world at once. Called by the activity and the autosave timer. */
    public boolean saveWorld(int[] hotbar, int slot) {
        if (world == null || player == null) return false;
        SaveGame.Data d = new SaveGame.Data();
        d.seed = seed;
        d.mode = 1;
        d.x = player.x;
        d.y = player.y;
        d.z = player.z;
        d.yaw = player.yaw;
        d.pitch = player.pitch;
        d.slot = Math.max(0, Math.min(8, slot));
        d.hotbar = new int[9];
        d.counts = new int[9];
        for (int i = 0; i < 9; i++) {
            d.hotbar[i] = i < hotbar.length ? hotbar[i] : Blocks.AIR;
            d.counts[i] = 0;
        }
        boolean ok = SaveGame.save(WORLD_NAME, d, world);
        Log.i(TAG, "save " + (ok ? "ok" : "failed") + " seed=" + seed);
        return ok;
    }

    /** Starts a new world with this seed on the GL thread. */
    public void requestNewWorld(long s) {
        pendingSeed = s;
    }

    private void applyPendingSeed() {
        long s = pendingSeed;
        if (s == Long.MIN_VALUE) return;
        pendingSeed = Long.MIN_VALUE;
        seed = s;
        world = new World(seed);
        meshes.clear();
        meshVersion.clear();
        meshGen++;
        meshInFlight.clear();
        meshReady.clear();
        spawnOnLand();
        world.asyncRequest(player.x, player.z, clampDist());
        Log.i(TAG, "new world seed=" + seed + " spawn=" + (int) player.x + "," + (int) player.z);
    }

    /**
     * Finds dry land near the origin from the terrain function (no chunk is
     * generated by the search) and puts the player on it.
     */
    private void spawnOnLand() {
        int bx = 0, bz = 0, best = -1;
        for (int r = 0; r <= 600 && best < 0; r += 4) {
            for (int dz = -r; dz <= r && best < 0; dz += 2) {
                for (int dx = -r; dx <= r; dx += 2) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int h = world.heightAt(dx, dz);
                    if (h <= World.SEA + 4 || h >= World.H - 20) continue;
                    // Stay away from the coast so the player starts on land.
                    if (world.heightAt(dx + 24, dz) <= World.SEA + 2) continue;
                    if (world.heightAt(dx - 24, dz) <= World.SEA + 2) continue;
                    if (world.heightAt(dx, dz + 24) <= World.SEA + 2) continue;
                    if (world.heightAt(dx, dz - 24) <= World.SEA + 2) continue;
                    if (world.biomeAt(dx, dz) == World.OCEAN) continue;
                    bx = dx;
                    bz = dz;
                    best = h;
                    break;
                }
            }
        }
        if (best < 0) best = Math.max(World.SEA + 1, world.heightAt(0, 0));
        // Do not start inside a tree: find a clear column near the spot.
        int[] sp = world.findSpawn(bx, bz);
        bx = sp[0];
        best = sp[1];
        bz = sp[2];
        player.x = bx + 0.5;
        player.z = bz + 0.5;
        player.y = best + 2;
        player.vy = 0;
        player.yaw = -Math.PI / 2;
        player.pitch = -0.05;
    }

    private void drawMesh(GpuMesh m) {
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, m.pos);
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 0, m.uv);
        GLES20.glVertexAttribPointer(aShade, 1, GLES20.GL_FLOAT, false, 0, m.shade);
        GLES20.glVertexAttribPointer(aSlot, 1, GLES20.GL_FLOAT, false, 0, m.slot);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, m.indexCount,
                GLES20.GL_UNSIGNED_SHORT, m.idx);
    }

    private void extractPlanes() {
        for (int b = 0; b < 4; b++) {
            int r0 = b;
            int r1 = 3 - b;
            for (int i = 0; i < 4; i++) {
                planes[b * 4 + i] = mvp[i * 4 + 3] + (b < 2 ? mvp[i * 4 + r0] : -mvp[i * 4 + r1]);
            }
        }
        for (int p = 0; p < 6; p++) {
            float a = planes[p * 4], bb = planes[p * 4 + 1], c = planes[p * 4 + 2], d = planes[p * 4 + 3];
            float len = (float) Math.sqrt(a * a + bb * bb + c * c);
            if (len > 0) {
                planes[p * 4] = a / len;
                planes[p * 4 + 1] = bb / len;
                planes[p * 4 + 2] = c / len;
                planes[p * 4 + 3] = d / len;
            }
        }
    }

    private boolean chunkInFrustum(int cx, int cz, int minY, int maxY) {
        float minX = cx * (float) World.CHUNK, maxX = minX + World.CHUNK;
        float minZ = cz * (float) World.CHUNK, maxZ = minZ + World.CHUNK;
        float loY = Math.max(0, minY - 1), hiY = Math.min(World.H, maxY + 2);
        for (int p = 0; p < 6; p++) {
            float a = planes[p * 4], b = planes[p * 4 + 1], c = planes[p * 4 + 2], d = planes[p * 4 + 3];
            float px = a >= 0 ? maxX : minX;
            float py = b >= 0 ? hiY : loY;
            float pz = c >= 0 ? maxZ : minZ;
            if (a * px + b * py + c * pz + d < 0) return false;
        }
        return true;
    }

    private long joyLogNs;
    private double stepDist = 0;
    private boolean wasInWater = false;
    private void updatePlayer(float dt) {
        double forward = -joyY;
        double strafe = joyX;
        if (Math.abs(joyX) > 0.02 || Math.abs(joyY) > 0.02) {
            long now = System.nanoTime();
            if (now - joyLogNs > 1_000_000_000L) {
                joyLogNs = now;
                Log.i(TAG, "joy x=" + joyX + " y=" + joyY + " yaw=" + player.yaw);
            }
        }
        player.step(world, dt, forward, strafe, jumpHeld, false, false, 4.3);
        // Footsteps on ground and splashes in water.
        boolean moving = Math.abs(forward) > 0.02 || Math.abs(strafe) > 0.02;
        if (player.inWater) {
            if (!wasInWater) Sound.play("splash");
            stepDist += dt * 3.0;
            if (moving && stepDist > 1.6) { stepDist = 0; Sound.play("splash"); }
        } else if (player.onGround && moving) {
            stepDist += dt * 4.3;
            if (stepDist > 1.9) { stepDist = 0; Sound.playBlock("step"); }
        } else {
            stepDist = 2.0;
        }
        wasInWater = player.inWater;
        selectedBlock = raycastBlock();
    }

    private int raycastBlock() {
        hasTarget = false;
        lastHitEmptyX = Integer.MIN_VALUE;
        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double ox = player.x;
        double oy = player.eyeY();
        double oz = player.z;
        // View direction with pitch: the horizontal part shrinks when looking up or down.
        double dirX = Math.cos(player.yaw) * cp;
        double dirZ = Math.sin(player.yaw) * cp;
        double dirY = sp;
        int px = (int) Math.floor(ox), py = (int) Math.floor(oy), pz = (int) Math.floor(oz);
        for (double t = 0.05; t <= 5.0; t += 0.05) {
            int bx = (int) Math.floor(ox + dirX * t);
            int by = (int) Math.floor(oy + dirY * t);
            int bz = (int) Math.floor(oz + dirZ * t);
            if (bx == px && by == py && bz == pz) continue;
            int id = world.get(bx, by, bz);
            if (id != Blocks.AIR && Blocks.solid(id)) {
                hitX = bx; hitY = by; hitZ = bz;
                // The empty cell to place into is the cell the ray came from.
                lastHitEmptyX = px; lastHitEmptyY = py; lastHitEmptyZ = pz;
                hasTarget = true;
                return id;
            }
            px = bx; py = by; pz = bz;
        }
        return -1;
    }

    /** True when a block at this cell would cover the player body. */
    private boolean overlapsPlayer(int x, int y, int z) {
        return player.x + Player.RADIUS > x && player.x - Player.RADIUS < x + 1
                && player.z + Player.RADIUS > z && player.z - Player.RADIUS < z + 1
                && player.y + Player.HEIGHT > y && player.y < y + 1;
    }

    private void streamChunks() {
        int rd = clampDist();
        world.asyncRequest(player.x, player.z, rd);
        world.asyncTick(16);
        world.buildVis(4);
        if (++frameN % 120 == 0) evictDue = true;
        if (evictDue) {
            evictDue = false;
            world.evict(player.x, player.z, rd);
        }

        int pcx = (int) Math.floor(player.x / World.CHUNK);
        int pcz = (int) Math.floor(player.z / World.CHUNK);
        int limit = rd + 2;

        // Install finished meshes: a few per frame keeps the frame time short.
        int applied = 0;
        MeshJob job;
        while (applied < 6 && (job = meshReady.poll()) != null) {
            if (job.gen != meshGen) continue;
            if (Math.abs(job.cx - pcx) > limit || Math.abs(job.cz - pcz) > limit) continue;
            World.Chunk c = world.loaded(job.cx, job.cz);
            if (c == null || c.visDirty || c.meshVersion != job.version) continue;
            Entry ne = new Entry();
            ne.cx = job.cx;
            ne.cz = job.cz;
            ne.version = job.version;
            ne.opaque = job.opaque;
            ne.trans = job.trans;
            meshes.put(job.key, ne);
            meshVersion.put(job.key, job.version);
            applied++;
        }

        // Queue missing or changed chunks for the mesh worker thread.
        int queued = 0;
        for (int dz = -rd; dz <= rd && queued < 4; dz++) {
            for (int dx = -rd; dx <= rd && queued < 4; dx++) {
                long k = World.key(pcx + dx, pcz + dz);
                World.Chunk c = world.loaded(pcx + dx, pcz + dz);
                if (c == null || c.visDirty) continue;
                Entry e = meshes.get(k);
                Integer built = meshVersion.get(k);
                if (e != null && built != null && built == c.meshVersion) continue;
                Integer inFlight = meshInFlight.get(k);
                if (inFlight != null && inFlight == c.meshVersion) continue;
                meshInFlight.put(k, c.meshVersion);
                meshPool.execute(new MeshTask(this, world, c, k, c.meshVersion, meshGen));
                queued++;
            }
        }

        Iterator<Map.Entry<Long, Entry>> it = meshes.entrySet().iterator();
        while (it.hasNext()) {
            long k = it.next().getKey();
            int cx = (int) (k >> 32), cz = (int) k;
            if (Math.abs(cx - pcx) > limit || Math.abs(cz - pcz) > limit) {
                it.remove();
                meshVersion.remove(k);
            }
        }
    }

    private static GpuMesh toGpu(ChunkMesh m) {
        GpuMesh g = new GpuMesh();
        g.pos = ChunkMesh.toBuffer(m.pos);
        g.uv = ChunkMesh.toBuffer(m.uv);
        g.shade = ChunkMesh.toBuffer(m.shade);
        g.slot = ChunkMesh.toBuffer(m.slot);
        g.idx = ChunkMesh.toBuffer(m.idx);
        g.indexCount = m.indexCount;
        g.minY = m.minY;
        g.maxY = m.maxY;
        return g;
    }

    private int uploadAtlas(TexAtlas at) {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0]);
        // 32 px tiles in 64 px padded cells: linear filtering and mipmaps are
        // safe, because the 16 px padding holds copies of the edge pixels.
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocateDirect(at.px.length * 4);
        buf.order(java.nio.ByteOrder.nativeOrder());
        buf.asIntBuffer().put(at.px);
        buf.position(0);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, TexAtlas.W, TexAtlas.H, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf);
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
        // Stop at 1/16 size: smaller mips would average whole cells together.
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, 0x813D /* GL_TEXTURE_MAX_LEVEL */, 4);
        return tex[0];
    }

    private int buildProgram() {
        String vs =
                "attribute vec3 aPos;\n" +
                "attribute vec2 aUv;\n" +
                "attribute float aShade;\n" +
                "attribute float aSlot;\n" +
                "uniform mat4 uMvp;\n" +
                "uniform mat4 uModelView;\n" +
                "uniform float uCols;\n" +
                "uniform float uRows;\n" +
                "uniform vec3 uTileMap;\n" +
                "varying vec2 vUv;\n" +
                "varying float vShade;\n" +
                "varying float vDist;\n" +
                "void main(){\n" +
                "  vec4 mv = uModelView * vec4(aPos, 1.0);\n" +
                "  gl_Position = uMvp * vec4(aPos, 1.0);\n" +
                "  float col = mod(aSlot, uCols);\n" +
                "  float row = floor(aSlot / uCols);\n" +
                "  vec2 tile = fract(aUv);\n" +
                "  vUv = vec2(col * uTileMap.x + uTileMap.y + tile.x * uTileMap.z,\n" +
                "             row * uTileMap.x + uTileMap.y + tile.y * uTileMap.z);\n" +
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
