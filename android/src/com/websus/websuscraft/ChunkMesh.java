package com.websus.websuscraft;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;

/** Chunk mesh built with greedy meshing: per direction and per slice a 2D
 *  mask of exposed faces is built, then neighbouring cells with the same
 *  block, texture slot and light bucket (lit/dark) are merged into one
 *  rectangle (4 vertices). UV coordinates REPEAT once per block
 *  (0..width, 0..height) and each vertex carries its atlas slot; the
 *  Android shader tiles them inside the atlas tile, the desktop software
 *  rasteriser wraps texel indices modulo the texture size. Transparent
 *  blocks (water, glass) go into {@link #trans}/{@link #transRects} so the
 *  renderer draws them after the opaque pass with blending.
 *  One mesh source for both renderers: Android consumes the arrays,
 *  desktop Renderer consumes {@link #rects}/{@link #transRects}. */
public final class ChunkMesh {
    public final int cx, cz;
    public float[] pos;    // xyz per vertex
    public float[] uv;     // repeat uv per vertex (0..rectWidth, 0..rectHeight)
    public float[] shade;  // per vertex shade (Android baked light)
    public float[] slot;   // atlas slot per vertex
    public short[] idx;
    public int indexCount;
    public ChunkMesh trans; // transparent mesh or null
    public int minY = World.H, maxY = 0; // y bounds of emitted faces (AABB)

    private ChunkMesh(int cx, int cz) { this.cx = cx; this.cz = cz; }

    private static final float[] FACE_SHADE = {0.84f, 0.84f, 1.0f, 0.70f, 0.94f, 0.94f};
    private static final int[] DX = {1, -1, 0, 0, 0, 0};
    private static final int[] DY = {0, 0, 1, -1, 0, 0};
    private static final int[] DZ = {0, 0, 0, 0, 1, -1};
    private static final int[] TRIS = {0, 2, 1, 0, 3, 2};
    // Per-corner (u,v) fractions, counter-clockwise from outside.
    // Same corner order as the historical QUAD tables (Android winding
    // TRIS={0,2,1,0,3,2}); the desktop rasteriser splits 0-1-2 / 0-2-3.
    private static final float[][][] CORNER_UV = {
        {{0,1},{1,1},{1,0},{0,0}}, // +X
        {{0,1},{1,1},{1,0},{0,0}}, // -X
        {{0,0},{1,0},{1,1},{0,1}}, // +Y
        {{0,1},{1,1},{1,0},{0,0}}, // -Y
        {{0,1},{1,1},{1,0},{0,0}}, // +Z
        {{0,1},{1,1},{1,0},{0,0}}, // -Z
    };

    /** One merged rectangle for the desktop software rasteriser. */
    public static final class Rect {
        public final int dir, blockId, slot;
        public final boolean lit;
        public final float[] corner; // 4 x xyz, world coords
        public final float[] uvRep;  // 4 x (uRepeat,vRepeat)
        Rect(int dir, int blockId, int slot, boolean lit, float[] corner, float[] uvRep) {
            this.dir = dir; this.blockId = blockId; this.slot = slot;
            this.lit = lit; this.corner = corner; this.uvRep = uvRep;
        }
    }
    public final ArrayList<Rect> rects = new ArrayList<Rect>();
    public final ArrayList<Rect> transRects = new ArrayList<Rect>();

    public static boolean isTransparent(int id) {
        return Blocks.transparent(id);
    }

    public static ChunkMesh build(World w, World.Chunk c) {
        ArrayList<Float> p = new ArrayList<Float>(4096);
        ArrayList<Float> t = new ArrayList<Float>(4096);
        ArrayList<Float> s = new ArrayList<Float>(2048);
        ArrayList<Float> sl = new ArrayList<Float>(2048);
        ArrayList<Short> ix = new ArrayList<Short>(4096);
        ArrayList<Float> tp = new ArrayList<Float>(512);
        ArrayList<Float> tt = new ArrayList<Float>(512);
        ArrayList<Float> ts = new ArrayList<Float>(256);
        ArrayList<Float> tsl = new ArrayList<Float>(256);
        ArrayList<Short> tix = new ArrayList<Short>(512);
        ChunkMesh m = new ChunkMesh(c.cx, c.cz);
        int baseX = c.cx * World.CHUNK;
        int baseZ = c.cz * World.CHUNK;

        for (int d = 0; d < 6; d++) {
            int dimU, dimV, slices;
            if (d == 2 || d == 3) { dimU = World.CHUNK; dimV = World.CHUNK; slices = World.H; }
            else { dimU = World.CHUNK; dimV = World.H; slices = World.CHUNK; }
            int[] mask = new int[dimU * dimV];
            int[] block = new int[dimU * dimV];
            int[] slotArr = new int[dimU * dimV];

            for (int slice = 0; slice < slices; slice++) {
                for (int i = 0; i < mask.length; i++) { mask[i] = 0; block[i] = 0; slotArr[i] = 0; }
                for (int v = 0; v < dimV; v++) {
                    for (int u = 0; u < dimU; u++) {
                        int[] pt = cellOf(d, slice, u, v, baseX, baseZ);
                        int x = pt[0], y = pt[1], z = pt[2];
                        int id = w.get(x, y, z);
                        if (id == Blocks.AIR) continue;
                        if (id == c.at(x & 15, y, z & 15)) { /* in this chunk */ }
                        int nx = x + DX[d], ny = y + DY[d], nz = z + DZ[d];
                        if (id == Blocks.WATER) {
                            if (w.get(nx, ny, nz) != Blocks.AIR) continue;
                            if (ny > World.SEA) continue;
                        } else {
                            if (w.opaque(nx, ny, nz)) continue;
                        }
                        if (y < m.minY) m.minY = y;
                        if (y > m.maxY) m.maxY = y;
                        int slot = (d == 2 || d == 3) ? TexAtlas.slotTop(id) : TexAtlas.slotSide(id);
                        boolean lit = ny >= w.skyAt(nx, nz);
                        int idx = v * dimU + u;
                        // id: 8 bits, atlas slot: 10 bits (1024 slots), light: 1 bit.
                        // The old 6-bit fields wrapped with more than 63 blocks.
                        mask[idx] = (((lit ? 0 : 1) << 18) | ((slot & 1023) << 8) | (id & 255)) + 1;
                        block[idx] = id;
                        slotArr[idx] = slot;
                    }
                }
                for (int v = 0; v < dimV; v++) {
                    int u = 0;
                    while (u < dimU) {
                        int idx = v * dimU + u;
                        int key = mask[idx];
                        if (key == 0) { u++; continue; }
                        int id = block[idx];
                        int slot = slotArr[idx];
                        boolean lit = ((key - 1) >> 18 & 1) == 0;
                        int wdt = 1;
                        while (u + wdt < dimU && mask[v * dimU + u + wdt] == key
                                && block[v * dimU + u + wdt] == id) wdt++;
                        int hgt = 1;
                        boolean grow = true;
                        while (grow && v + hgt < dimV) {
                            for (int k = 0; k < wdt; k++) {
                                int j = (v + hgt) * dimU + u + k;
                                if (mask[j] != key || block[j] != id) { grow = false; break; }
                            }
                            if (grow) hgt++;
                        }
                        float shade = FACE_SHADE[d] * (lit ? 1.0f : 0.68f);
                        if (id == Blocks.WATER) shade *= 0.92f;
                        boolean transp = isTransparent(id);
                        int[] pt = cellOf(d, slice, u, v, baseX, baseZ);
                        addRect(m, d, pt[0], pt[1], pt[2], wdt, hgt, id, slot, lit, shade,
                                transp ? tp : p, transp ? tt : t, transp ? ts : s,
                                transp ? tsl : sl, transp ? tix : ix,
                                transp ? m.transRects : m.rects);
                        for (int vv = v; vv < v + hgt; vv++)
                            for (int uu = u; uu < u + wdt; uu++) mask[vv * dimU + uu] = 0;
                        u += wdt;
                    }
                }
            }
        }
        m.pos = toFloats(p); m.uv = toFloats(t); m.shade = toFloats(s);
        m.slot = toFloats(sl); m.idx = toShorts(ix); m.indexCount = m.idx.length;
        if (!tix.isEmpty()) {
            ChunkMesh tm = new ChunkMesh(m.cx, m.cz);
            tm.pos = toFloats(tp); tm.uv = toFloats(tt); tm.shade = toFloats(ts);
            tm.slot = toFloats(tsl); tm.idx = toShorts(tix); tm.indexCount = tm.idx.length;
            tm.minY = m.minY; tm.maxY = m.maxY;
            m.trans = tm;
        }
        return m;
    }

    private static int[] cellOf(int d, int slice, int u, int v, int baseX, int baseZ) {
        switch (d) {
            case 0: case 1: return new int[]{baseX + slice, v, baseZ + u}; // u=z, v=y
            case 2: case 3: return new int[]{baseX + u, slice, baseZ + v}; // u=x, v=z
            default:        return new int[]{baseX + u, v, baseZ + slice}; // u=x, v=y
        }
    }

    private static void addRect(ChunkMesh m, int d, int cellX, int cellY, int cellZ,
                                int wdt, int hgt, int id, int slot, boolean lit, float shade,
                                ArrayList<Float> p, ArrayList<Float> t, ArrayList<Float> s,
                                ArrayList<Float> sl, ArrayList<Short> ix,
                                ArrayList<Rect> rectList) {
        float[][] cuv = CORNER_UV[d];
        int vc = p.size() / 3;
        // Short index limit: 32767 vertices. Skip a face that would wrap.
        if (vc + 4 > 32767) return;
        float[] corner = new float[12];
        float[] uvRep = new float[8];
        for (int k = 0; k < 4; k++) {
            float uf = cuv[k][0], vf = cuv[k][1];
            float px_, py_, pz_;
            switch (d) {
                case 0: // +X: z = cellZ + u*W, y = cellY + (1-v)*H
                    px_ = cellX + 1; py_ = cellY + (1f - vf) * hgt; pz_ = cellZ + uf * wdt; break;
                case 1: // -X: z = cellZ + (1-u)*W, y = cellY + (1-v)*H
                    px_ = cellX; py_ = cellY + (1f - vf) * hgt; pz_ = cellZ + (1f - uf) * wdt; break;
                case 2: // +Y: x = cellX + u*W, z = cellZ + v*H
                    px_ = cellX + uf * wdt; py_ = cellY + 1; pz_ = cellZ + vf * hgt; break;
                case 3: // -Y
                    px_ = cellX + uf * wdt; py_ = cellY; pz_ = cellZ + vf * hgt; break;
                case 4: // +Z: x = cellX + (1-u)*W, y = cellY + (1-v)*H
                    px_ = cellX + (1f - uf) * wdt; py_ = cellY + (1f - vf) * hgt; pz_ = cellZ + 1; break;
                default: // -Z: x = cellX + u*W, y = cellY + (1-v)*H
                    px_ = cellX + uf * wdt; py_ = cellY + (1f - vf) * hgt; pz_ = cellZ; break;
            }
            corner[k * 3] = px_; corner[k * 3 + 1] = py_; corner[k * 3 + 2] = pz_;
            float ur = uf * wdt, vr = vf * hgt;
            uvRep[k * 2] = ur; uvRep[k * 2 + 1] = vr;
            p.add(px_); p.add(py_); p.add(pz_);
            t.add(ur); t.add(vr);
            s.add(shade);
            sl.add((float) slot);
        }
        for (int k = 0; k < 6; k++) ix.add((short) (vc + TRIS[k]));
        rectList.add(new Rect(d, id, slot, lit, corner, uvRep));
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

    public static ShortBuffer toBuffer(short[] a) {
        ByteBuffer bb = ByteBuffer.allocateDirect(a.length * 2);
        bb.order(ByteOrder.nativeOrder());
        ShortBuffer sb = bb.asShortBuffer();
        sb.put(a);
        sb.position(0);
        return sb;
    }
}
