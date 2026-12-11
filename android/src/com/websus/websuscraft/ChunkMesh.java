package com.websus.websuscraft;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;

/** Builds a GLES vertex/index buffer for one chunk: only exposed faces. */
public final class ChunkMesh {
    public final int cx, cz;
    public float[] pos;   // xyz per vertex
    public float[] uv;    // uv per vertex
    public float[] shade; // per vertex: face shade * day light (fog in shader)
    public short[] idx;
    public int indexCount;

    private ChunkMesh(int cx, int cz) { this.cx = cx; this.cz = cz; }

    // Face shade (top brightest, bottom darkest) — same feel as desktop Renderer.
    private static final float[] FACE_SHADE = {0.74f, 0.74f, 1.0f, 0.52f, 0.88f, 0.88f};
    // directions: 0:+X 1:-X 2:+Y 3:-Y 4:+Z 5:-Z
    private static final int[][] DIRS = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    // quad corners per face: x,y,z,u,v (u,v = 0..1 within the tile)
    private static final float[][][] QUAD = {
        // +X
        {{1,0,0, 0,1},{1,0,1, 1,1},{1,1,1, 1,0},{1,1,0, 0,0}},
        // -X
        {{0,0,1, 0,1},{0,0,0, 1,1},{0,1,0, 1,0},{0,1,1, 0,0}},
        // +Y
        {{0,1,0, 0,0},{1,1,0, 1,0},{1,1,1, 1,1},{0,1,1, 0,1}},
        // -Y (bottom: order reversed so the normal points down, like the other faces point out)
        {{0,0,1, 0,1},{1,0,1, 1,1},{1,0,0, 1,0},{0,0,0, 0,0}},
        // +Z
        {{1,0,1, 0,1},{0,0,1, 1,1},{0,1,1, 1,0},{1,1,1, 0,0}},
        // -Z
        {{0,0,0, 0,1},{1,0,0, 1,1},{1,1,0, 1,0},{0,1,0, 0,0}},
    };
    // Winding is counter-clockwise seen from outside the block (OpenGL front face).
    private static final int[] TRIS = {0, 2, 1, 0, 3, 2};

    public static ChunkMesh build(World w, World.Chunk c) {
        ArrayList<Float> p = new ArrayList<>(8192);
        ArrayList<Float> t = new ArrayList<>(8192);
        ArrayList<Float> s = new ArrayList<>(4096);
        ArrayList<Short> ix = new ArrayList<>(8192);
        int baseX = c.cx * World.CHUNK;
        int baseZ = c.cz * World.CHUNK;
        int vc = 0;
        float[] uvTmp = new float[8];

        for (int y = 0; y < World.H; y++) {
            for (int lz = 0; lz < World.CHUNK; lz++) {
                for (int lx = 0; lx < World.CHUNK; lx++) {
                    int id = c.at(lx, y, lz);
                    if (id == Blocks.AIR) continue;
                    int wx = baseX + lx, wz = baseZ + lz;
                    for (int d = 0; d < 6; d++) {
                        int[] dir = DIRS[d];
                        int nx = wx + dir[0], ny = y + dir[1], nz = wz + dir[2];
                        if (id == Blocks.WATER) {
                            if (w.get(nx, ny, nz) != Blocks.AIR) continue;
                            if (ny >= World.SEA) continue; // water top face handled by air above
                        } else {
                            if (w.opaque(nx, ny, nz)) continue;
                        }
                        boolean lit = ny >= w.skyAt(nx, nz);
                        float shade = FACE_SHADE[d] * (lit ? 1.0f : 0.42f);
                        if (id == Blocks.WATER) shade *= 0.92f;
                        int slot = (d == 2 || d == 3) ? TexAtlas.slotTop(id) : TexAtlas.slotSide(id);
                        TexAtlas.uvs(slot, uvTmp, 0);
                        float[][] q = QUAD[d];
                        for (int i = 0; i < 4; i++) {
                            p.add((float) (wx + q[i][0]));
                            p.add((float) (y + q[i][1]));
                            p.add((float) (wz + q[i][2]));
                            int ui = (int) (q[i][3] * 1.999f); // 0 or 1
                            int vi = (int) (q[i][4] * 1.999f);
                            // uvTmp layout: (u0,vTop)(u1,vTop)(u1,vBot)(u0,vBot)
                            // quad v=0 -> texture top (vTop), v=1 -> texture bottom (vBot)
                            t.add(uvTmp[ui * 2]);
                            t.add(vi == 0 ? uvTmp[1] : uvTmp[5]);
                            s.add(shade);
                        }
                        for (int k = 0; k < 6; k++) ix.add((short) (vc + TRIS[k]));
                        vc += 4;
                    }
                }
            }
        }
        ChunkMesh m = new ChunkMesh(c.cx, c.cz);
        m.pos = toFloats(p);
        m.uv = toFloats(t);
        m.shade = toFloats(s);
        m.idx = toShorts(ix);
        m.indexCount = m.idx.length;
        return m;
    }

    private static float[] toFloats(ArrayList<Float> l) {
        float[] a = new float[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    private static short[] toShorts(ArrayList<Short> l) {
        short[] a = new short[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    public static FloatBuffer toBuffer(float[] a) {
        ByteBuffer bb = ByteBuffer.allocateDirect(a.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(a);
        fb.position(0);
        return fb;
    }

    public static java.nio.ShortBuffer toBuffer(short[] a) {
        ByteBuffer bb = ByteBuffer.allocateDirect(a.length * 2);
        bb.order(ByteOrder.nativeOrder());
        java.nio.ShortBuffer sb = bb.asShortBuffer();
        sb.put(a);
        sb.position(0);
        return sb;
    }
}
