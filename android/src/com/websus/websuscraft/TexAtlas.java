package com.websus.websuscraft;

/** Texture atlas built from the procedural int[] textures in Blocks. */
public final class TexAtlas {
    public static final int COLS = 8;
    public static final int ROWS = 8;
    public static final int TILE = 32;
    public static final int W = COLS * TILE;
    public static final int H = ROWS * TILE;

    public final int[] px = new int[W * H];
    private static final int[] slotOf = new int[Blocks.COUNT * 2];

    static {
        for (int i = 0; i < slotOf.length; i++) slotOf[i] = -1;
    }

    public TexAtlas() {
        for (int i = 0; i < px.length; i++) px[i] = 0xFFFF00FF; // magenta = missing
        pack(Blocks.SIDE[Blocks.STONE]);
        for (int id = 1; id < Blocks.COUNT; id++) {
            if (Blocks.SIDE[id] != null) slotOf[id * 2] = pack(Blocks.SIDE[id]);
            if (Blocks.TOP[id] != null) slotOf[id * 2 + 1] = pack(Blocks.TOP[id]);
        }
    }

    private int pack(int[] tex) {
        int slot = 0;
        while (slot < slotOf.length && slotUsed(slot)) slot++;
        if (slot >= COLS * ROWS) return 0;
        int ox = (slot % COLS) * TILE;
        int oy = (slot / COLS) * TILE;
        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                int c = tex[y * TILE + x];
                px[(oy + y) * W + (ox + x)] = c;
            }
        }
        markUsed(slot);
        return slot;
    }

    private static final boolean[] used = new boolean[COLS * ROWS];
    private static boolean slotUsed(int s) { return used[s]; }
    private static void markUsed(int s) { used[s] = true; }

    public static int slotSide(int id) {
        int s = slotOf[id * 2];
        return s < 0 ? slotOf[Blocks.STONE * 2] : s;
    }

    public static int slotTop(int id) {
        int s = slotOf[id * 2 + 1];
        if (s < 0) s = slotOf[id * 2];
        return s < 0 ? slotOf[Blocks.STONE * 2] : s;
    }

    /** UVs for a slot. GL buffer row 0 (texture pixel y=0, image top) is at v=row/ROWS. */
    public static void uvs(int slot, float[] out, int off) {
        int col = slot % COLS;
        int row = slot / COLS;
        float u0 = col / (float) COLS;
        float u1 = (col + 1) / (float) COLS;
        float vTop = row / (float) ROWS;
        float vBot = (row + 1) / (float) ROWS;
        out[off] = u0; out[off + 1] = vTop;
        out[off + 2] = u1; out[off + 3] = vTop;
        out[off + 4] = u1; out[off + 5] = vBot;
        out[off + 6] = u0; out[off + 7] = vBot;
    }
}
