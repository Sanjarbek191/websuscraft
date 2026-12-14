package com.websus.websuscraft;

/** Texture atlas with soft, padded tiles.
 *
 *  The game draws 32x32 textures in code. The atlas keeps one padded cell per
 *  tile: 32 pixels of texture in a 64 pixel cell, with the border pixels
 *  copied into the 16 pixel padding. The padding stops linear filtering and
 *  mipmaps from mixing two neighbouring tiles, so a block face never shows a
 *  line of another block. The atlas is 32 x 32 cells of 64 pixels = 2048 x 2048,
 *  a power of two, so mipmaps are allowed. 1024 slots are enough for the
 *  whole block and item list. */
public final class TexAtlas {
    public static final int COLS = 32;
    public static final int ROWS = 32;
    /** Texture pixels per tile. */
    public static final int TILE = 32;
    /** Padding around a tile, in pixels. */
    public static final int PAD = 16;
    /** One cell = tile + 2 * padding. */
    public static final int CELL = TILE + PAD * 2;   // 64
    /** Atlas width/height = COLS * CELL = 2048. */
    public static final int W = COLS * CELL;
    public static final int H = ROWS * CELL;

    public final int[] px = new int[W * H];
    private static final int[] slotOf = new int[COLS * ROWS];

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

    /** Copy a 32x32 texture into its cell and repeat the edge into the padding. */
    private int pack(int[] tex) {
        int slot = 0;
        while (slot < used.length && slotUsed(slot)) slot++;
        if (slot >= COLS * ROWS) return 0; // atlas full
        int ox = (slot % COLS) * CELL;
        int oy = (slot / COLS) * CELL;
        for (int y = -PAD; y < TILE + PAD; y++) {
            int sy = y < 0 ? 0 : y >= TILE ? TILE - 1 : y;
            for (int x = -PAD; x < TILE + PAD; x++) {
                int sx = x < 0 ? 0 : x >= TILE ? TILE - 1 : x;
                px[(oy + PAD + y) * W + (ox + PAD + x)] = tex[sy * TILE + sx];
            }
        }
        markUsed(slot);
        return slot;
    }

    private static final boolean[] used = new boolean[COLS * ROWS];

    private static boolean slotUsed(int s) {
        return used[s];
    }

    private static void markUsed(int s) {
        used[s] = true;
    }

    public static int slotSide(int id) {
        int s = slotOf[id * 2];
        return s < 0 ? slotOf[Blocks.STONE * 2] : s;
    }

    public static int slotTop(int id) {
        int s = slotOf[id * 2 + 1];
        if (s < 0) s = slotOf[id * 2];
        return s < 0 ? slotOf[Blocks.STONE * 2] : s;
    }

    /** UVs of the texture part of a slot, not the padding. */
    public static void uvs(int slot, float[] out, int off) {
        int col = slot % COLS;
        int row = slot / COLS;
        float u0 = (col * CELL + PAD) / (float) W;
        float u1 = (col * CELL + PAD + TILE) / (float) W;
        float vTop = (row * CELL + PAD) / (float) H;
        float vBot = (row * CELL + PAD + TILE) / (float) H;
        out[off] = u0; out[off + 1] = vTop;
        out[off + 2] = u1; out[off + 3] = vTop;
        out[off + 4] = u1; out[off + 5] = vBot;
        out[off + 6] = u0; out[off + 7] = vBot;
    }
}
