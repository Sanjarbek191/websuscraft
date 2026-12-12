package com.websus.websuscraft;

/** Texture atlas: 16x16 pixel tiles, 256×256 total atlas.
 * Each block's procedural texture stays 32×32 (TEX_SIZE), but the atlas
 * slot is 16×16 pixels — the shader samples the top‑left 16×16 region of
 * the 32×32 texture, preserving pixel detail while keeping the atlas small.
 * Mipmap is enabled (LINEAR_MIPMAP_LINEAR) so the texture filters smoothly
 * on mobile; NEAREST + mipmap preserves the pixel‑art look at a distance. */
public final class TexAtlas {
    /** 16 columns × 16 rows = 256 slots, enough for all block types. */
    public static final int COLS = 16;
    public static final int ROWS = 16;
    /** Each slot is 16×16 pixels in the atlas. */
    public static final int TILE = 16;
    /** Atlas width/height = COLS × TILE = 256. */
    public static final int W = COLS * TILE;   // 256
    public static final int H = ROWS * TILE;  // 256

    public final int[] px = new int[W * H];
    private static final int[] slotOf = new int[Blocks.COUNT * 2];

    static {
        for (int i = 0; i < slotOf.length; i++) slotOf[i] = -1;
    }

    public TexAtlas() {
        java.util.Arrays.fill(used, false);
        java.util.Arrays.fill(slotOf, -1);
        for (int i = 0; i < px.length; i++) px[i] = 0xFFFF00FF; // magenta = missing
        pack(Blocks.SIDE[Blocks.STONE]);
        for (int id = 1; id < Blocks.COUNT; id++) {
            if (Blocks.SIDE[id] != null) slotOf[id * 2] = pack(Blocks.SIDE[id]);
            if (Blocks.TOP[id] != null) slotOf[id * 2 + 1] = pack(Blocks.TOP[id]);
        }
    }

    /** Pack a 32×32 texture into the 16×16 atlas slot: takes the top‑left 16×16 region. */
    private int pack(int[] tex) {
        int slot = 0;
        while (slot < slotOf.length && slotUsed(slot)) slot++;
        if (slot >= COLS * ROWS) return 0; // atlas full
        int ox = (slot % COLS) * TILE;
        int oy = (slot / COLS) * TILE;
        // copy top‑left 16×16 region from the 32×32 source texture
        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                int c = tex[y * 32 + x];   // source is 32×32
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

    /** UVs for a slot. The atlas is 256×256 with 16×16 slots.
     *  u0..u1,vTop..vBot map to one 16×16 slot. */
    public static void uvs(int slot, float[] out, int off) {
        int col = slot % COLS;
        int row = slot / ROWS;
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