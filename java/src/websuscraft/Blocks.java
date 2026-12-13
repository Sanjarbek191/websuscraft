package websuscraft;

import java.awt.image.BufferedImage;
import java.util.Random;

/** Block ids, their names in four languages, breaking times and 32x32 soft textures drawn in code. */
public final class Blocks {
    public static final int AIR = 0, GRASS = 1, DIRT = 2, STONE = 3, COBBLE = 4,
            PLANKS = 5, LOG = 6, LEAVES = 7, SAND = 8, BRICK = 9, BEDROCK = 10, WATER = 11,
            COAL = 12, IRON = 13, GOLD = 14, DIAMOND = 15, GLASS = 16, CACTUS = 17, GRAVEL = 18,
            TORCH = 19, COPPER = 20, SNOW = 21, GRASS_JUNGLE = 22, GRASS_SAVANNA = 23,
            BIRCH_LOG = 24, BIRCH_LEAVES = 25, SPRUCE_LOG = 26, SPRUCE_LEAVES = 27;
    public static final int COUNT = 28;

    public static final String[] NAME = {
        "Havo", "O'tli blok", "Tuproq", "Tosh", "Xarsang tosh", "Yog'och taxta",
        "Yog'och", "Barglar", "Qum", "G'isht", "Asos tosh", "Suv",
        "Ko'mir rudasi", "Temir rudasi", "Oltin rudasi", "Olmos rudasi",
        "Shisha", "Kaktus", "Shag'al", "Mash'al", "Mis rudasi", "Qor",
        "Jungla o'ti", "Savanna o'ti", "Qayin yog'ochi", "Qayin barglari",
        "Qoraqarag'ay yog'ochi", "Qoraqarag'ay barglari"
    };

    /** Block names indexed like {@link #NAME}: Latin Uzbek, Cyrillic Uzbek, Russian, English. */
    public static final String[][] NAME_LANG = {
        NAME,
        {"", "Ўтли блок", "Тупроқ", "Тош", "Харсанг тош", "Ёғоч тахта", "Ёғоч", "Барглар",
            "Қум", "Ғишт", "Асос тош", "Сув", "Кўмир рудаси", "Темир рудаси", "Олтин рудаси",
            "Олмос рудаси", "Шиша", "Кактус", "Шағал", "Машъал", "Мис рудаси", "Қор",
            "Жунгла ўти", "Саванна ўти", "Қайин ёғочи", "Қайин барглари",
            "Қорақарағай ёғочи", "Қорақарағай барглари"},
        {"", "Блок травы", "Земля", "Камень", "Булыжник", "Доски", "Бревно", "Листва",
            "Песок", "Кирпич", "Коренная порода", "Вода", "Угольная руда", "Железная руда",
            "Золотая руда", "Алмазная руда", "Стекло", "Кактус", "Гравий", "Факел",
            "Медная руда", "Снег", "Трава джунглей", "Трава саванны", "Берёза",
            "Берёзовая листва", "Ель", "Еловая листва"},
        {"", "Grass block", "Dirt", "Stone", "Cobblestone", "Oak planks", "Log", "Leaves",
            "Sand", "Bricks", "Bedrock", "Water", "Coal ore", "Iron ore", "Gold ore",
            "Diamond ore", "Glass", "Cactus", "Gravel", "Torch", "Copper ore", "Snow",
            "Jungle grass", "Savanna grass", "Birch log", "Birch leaves",
            "Spruce log", "Spruce leaves"}
    };

    /** Seconds to break a block by hand. */
    public static final double[] HARD = new double[COUNT];

    public static final int[][] SIDE = new int[COUNT][];
    public static final int[][] TOP = new int[COUNT][];
    // ICON-BEGIN
    public static final BufferedImage[] ICON = new BufferedImage[COUNT];
    // ICON-END
    public static final int TEX_SIZE = 32;

    private Blocks() {}

    static {
        for (int i = 1; i < COUNT; i++) HARD[i] = 1.0;
        HARD[GRASS] = 0.55;
        HARD[DIRT] = 0.5;
        HARD[STONE] = 1.6;
        HARD[COBBLE] = 1.7;
        HARD[PLANKS] = 1.2;
        HARD[LOG] = 1.3;
        HARD[LEAVES] = 0.2;
        HARD[SAND] = 0.5;
        HARD[BRICK] = 1.8;
        HARD[BEDROCK] = 1e9;
        HARD[WATER] = 1e9;
        HARD[COAL] = 2.4;
        HARD[IRON] = 2.8;
        HARD[GOLD] = 2.8;
        HARD[DIAMOND] = 3.4;
        HARD[GLASS] = 0.4;
        HARD[CACTUS] = 0.4;
        HARD[GRAVEL] = 0.6;
        HARD[TORCH] = 0.05;
        HARD[COPPER] = 2.2;
        HARD[SNOW] = 0.3;
        HARD[GRASS_JUNGLE] = 0.55;
        HARD[GRASS_SAVANNA] = 0.55;
        HARD[BIRCH_LOG] = 1.1;
        HARD[BIRCH_LEAVES] = 0.2;
        HARD[SPRUCE_LOG] = 1.3;
        HARD[SPRUCE_LEAVES] = 0.2;
        build();
    }

    public static boolean solid(int id) {
        return id != AIR && id != WATER && id != TORCH;
    }

    /** Leaves of any tree, used by the rendering passes. */
    public static boolean leaves(int id) {
        return id == LEAVES || id == BIRCH_LEAVES || id == SPRUCE_LEAVES;
    }

    public static boolean opaque(int id) {
        return id != AIR && id != WATER && id != TORCH && id != GLASS && !leaves(id);
    }

    /** Blocks drawn in the transparent pass, after the opaque world. */
    public static boolean transparent(int id) {
        return id == WATER || id == GLASS || leaves(id);
    }

    public static int col(int r, int g, int b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int colA(int r, int g, int b, int a) {
        return (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : v > 255 ? 255 : v;
    }

    private static int texIdx(int x, int y) {
        return y * TEX_SIZE + x;
    }

    private static int[] blank() {
        return new int[TEX_SIZE * TEX_SIZE];
    }

    private static int n(Random r, int amount) {
        return r.nextInt(amount * 2 + 1) - amount;
    }

    // One 3x3 box blur pass. Wraps around the edges so a texture stays
    // tileable and has no hard line where it repeats. The alpha channel is
    // kept: see-through pixels of leaves and glass stay see-through.
    private static int[] blurOnce(int[] src) {
        int[] dst = new int[TEX_SIZE * TEX_SIZE];
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int sr = 0, sg = 0, sb = 0, sa = 0, opaque = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    int ny = ((y + dy) % TEX_SIZE + TEX_SIZE) % TEX_SIZE;
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = ((x + dx) % TEX_SIZE + TEX_SIZE) % TEX_SIZE;
                        int c = src[texIdx(ny, nx)];
                        sa += (c >>> 24) & 255;
                        if ((c >>> 24) == 0) continue;
                        opaque++;
                        sr += (c >> 16) & 255;
                        sg += (c >> 8) & 255;
                        sb += c & 255;
                    }
                }
                int a = sa / 9;
                if (opaque == 0) {
                    dst[texIdx(y, x)] = 0;
                } else {
                    dst[texIdx(y, x)] = colA(sr / opaque, sg / opaque, sb / opaque, a);
                }
            }
        }
        return dst;
    }

    // Two blur passes: removes pixel dots, keeps the soft detail.
    private static int[] smooth(int[] src) {
        return src == null ? null : blurOnce(blurOnce(src));
    }

    private static void build() {
        Random r = new Random(7);
        TOP[GRASS] = grassTop(new Random(11), 88, 132, 56);
        SIDE[GRASS] = grassSide(new Random(71), 88, 128, 55);
        TOP[GRASS_JUNGLE] = grassTop(new Random(12), 58, 154, 44);
        SIDE[GRASS_JUNGLE] = grassSide(new Random(72), 58, 148, 44);
        TOP[GRASS_SAVANNA] = grassTop(new Random(13), 152, 158, 74);
        SIDE[GRASS_SAVANNA] = grassSide(new Random(73), 148, 152, 72);
        TOP[DIRT] = SIDE[DIRT] = dirt(r);
        TOP[STONE] = SIDE[STONE] = stone(new Random(3));
        TOP[COBBLE] = SIDE[COBBLE] = cobble(r);
        TOP[PLANKS] = SIDE[PLANKS] = planks(r);
        SIDE[LOG] = logSide(new Random(4), 96, 76, 48);
        TOP[LOG] = logTop(r, 176, 148, 108);
        TOP[LEAVES] = SIDE[LEAVES] = leaves(new Random(5), 48, 108, 40);
        TOP[SAND] = SIDE[SAND] = sand(r);
        TOP[BRICK] = SIDE[BRICK] = brick(r);
        TOP[BEDROCK] = SIDE[BEDROCK] = bedrock(r);
        TOP[WATER] = SIDE[WATER] = water(new Random(9));
        TOP[COAL] = SIDE[COAL] = ore(new Random(21), 52, 52, 52);
        TOP[IRON] = SIDE[IRON] = ore(new Random(22), 198, 160, 118);
        TOP[GOLD] = SIDE[GOLD] = ore(new Random(23), 240, 208, 60);
        TOP[DIAMOND] = SIDE[DIAMOND] = ore(new Random(24), 90, 230, 226);
        TOP[GLASS] = SIDE[GLASS] = glass(new Random(25));
        TOP[CACTUS] = SIDE[CACTUS] = cactus(new Random(26));
        TOP[GRAVEL] = SIDE[GRAVEL] = gravel(new Random(27));
        TOP[TORCH] = SIDE[TORCH] = torch(new Random(28));
        TOP[COPPER] = SIDE[COPPER] = ore(new Random(29), 214, 122, 84);
        TOP[SNOW] = SIDE[SNOW] = snow(new Random(30));
        SIDE[BIRCH_LOG] = birchLog(new Random(31));
        TOP[BIRCH_LOG] = logTop(r, 222, 208, 180);
        TOP[BIRCH_LEAVES] = SIDE[BIRCH_LEAVES] = leaves(new Random(32), 96, 148, 58);
        SIDE[SPRUCE_LOG] = logSide(new Random(33), 72, 52, 34);
        TOP[SPRUCE_LOG] = logTop(r, 132, 100, 72);
        TOP[SPRUCE_LEAVES] = SIDE[SPRUCE_LEAVES] = leaves(new Random(34), 36, 84, 58);
        for (int id = 1; id < COUNT; id++) {
            // Blur only the solid textures: leaves, glass and the torch must
            // keep their see-through pixels sharp.
            if (leaves(id) || id == GLASS || id == TORCH) continue;
            if (SIDE[id] != null) SIDE[id] = smooth(SIDE[id]);
            if (TOP[id] != null && TOP[id] != SIDE[id]) TOP[id] = smooth(TOP[id]);
        }
        // ICON-BEGIN
        for (int id = 1; id < COUNT; id++) {
            int[] tex = SIDE[id] != null ? SIDE[id] : TOP[id];
            if (tex == null) tex = SIDE[STONE];
            ICON[id] = icon(tex);
        }
        // ICON-END
    }

    // ICON-BEGIN
    private static BufferedImage icon(int[] tex) {
        BufferedImage img = new BufferedImage(TEX_SIZE, TEX_SIZE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                img.setRGB(x, y, tex[texIdx(x, y)]);
            }
        }
        return img;
    }
    // ICON-END

    private static int[] grassTop(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 11);
                int patch = (x * 5 + y * 11) % 19 < 2 ? -13 : 0;
                t[texIdx(y, x)] = col(cr + v / 2, cg + v + patch, cb + v / 2);
            }
        }
        return t;
    }

    private static int[] grassSide(Random r, int cr, int cg, int cb) {
        int[] t = dirt(r);
        int depth = 3 + (r.nextInt(3) + 1);
        for (int x = 0; x < TEX_SIZE; x++) {
            for (int y = 0; y < depth; y++) {
                int v = n(r, 8);
                t[texIdx(y, x)] = col(cr + v / 2, cg + v, cb + v / 2);
            }
        }
        return t;
    }

    private static int[] dirt(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 10);
                int speck = r.nextInt(11) == 0 ? -14 : 0;
                t[texIdx(y, x)] = col(136 + v + speck, 98 + v + speck, 68 + v + speck);
            }
        }
        return t;
    }

    private static int[] stone(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 8);
                int blotch = ((x / 8) * 3 + (y / 9) * 7) % 11 == 0 ? -12 : 0;
                int g = 127 + v + blotch;
                t[texIdx(y, x)] = col(g, g, g);
            }
        }
        return t;
    }

    private static int[] cobble(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int shift = (y / 8) * 3;
                boolean mortar = (x + shift) % 5 == 0 || y % 4 == 0;
                int cell = (x + shift) / 5 + (y / 4) * 13;
                int base = 108 + new Random(cell * 31L + 3).nextInt(34);
                int v = n(r, 5);
                t[texIdx(y, x)] = mortar ? col(74 + v, 74 + v, 74 + v) : col(base + v, base + v, base + v);
            }
        }
        return t;
    }

    private static int[] planks(Random r) {
        int[] t = blank();
        int[] baseColors = new int[4];
        for (int i = 0; i < 4; i++) {
            baseColors[i] = 168 + new Random(i * 91L + 5).nextInt(22);
        }
        for (int y = 0; y < TEX_SIZE; y++) {
            int row = y / 8;
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean line = y % 8 == 7;
                boolean seam = (x + row * 6) % 9 == 0;
                int v = line ? baseColors[row] - 40 : seam ? baseColors[row] - 22 : baseColors[row];
                int j = n(r, 5);
                t[texIdx(y, x)] = col(v + j, (int) (v * 0.78) + j, (int) (v * 0.50) + j);
            }
        }
        return t;
    }

    private static int[] logSide(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        int[] column = new int[TEX_SIZE];
        for (int x = 0; x < TEX_SIZE; x++) {
            column[x] = 96 + new Random(x * 13L + 1).nextInt(26);
        }
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int base = column[x];
                int v = n(r, 6);
                if (x % 5 == 0) base -= 12;
                t[texIdx(y, x)] = col(cr + (base - 96) / 2 + v, cg + (base - 96) * 2 / 3 + v,
                        cb + (base - 96) / 3 + v);
            }
        }
        return t;
    }

    /** Birch bark: pale bark with dark dashes. */
    private static int[] birchLog(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 7);
                int dash = (x * 7 + y * 3) % 11 < 2 ? -70 : 0;
                t[texIdx(y, x)] = col(214 + v + dash, 208 + v + dash, 190 + v + dash);
            }
        }
        return t;
    }

    private static int[] logTop(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double dx = x - TEX_SIZE / 2.0, dy = y - TEX_SIZE / 2.0;
                int ring = ((int) (Math.sqrt(dx * dx + dy * dy) * 1.6)) % 2;
                int base = ring == 0 ? 18 : -10;
                int v = n(r, 6);
                t[texIdx(y, x)] = col(cr + base + v, cg + base + v, cb + base + v);
            }
        }
        return t;
    }

    // Leaves: broad clusters of light and shade with a few rounded gaps, then
    // one blur pass. No single texel stands out, so a tree never looks like a
    // black or dotted shape.
    private static int[] leaves(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double wave = Math.sin(x * 0.55 + y * 0.31) * 7 + Math.cos(y * 0.72 - x * 0.24) * 6;
                int v = n(r, 4) + (int) Math.round(wave);
                boolean gap = (x * 7 + y * 13) % 23 == 0 || (x * 3 + y * 5) % 31 == 0;
                t[texIdx(y, x)] = gap ? 0 : colA(cr + v / 2, cg + v, cb + v / 2, 218);
            }
        }
        return blurOnce(t);
    }

    private static int[] sand(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 7);
                int dot = r.nextInt(13) == 0 ? -12 : 0;
                t[texIdx(y, x)] = col(220 + v + dot, 208 + v + dot, 158 + v + dot);
            }
        }
        return t;
    }

    private static int[] snow(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 5);
                int spark = r.nextInt(17) == 0 ? 12 : 0;
                t[texIdx(y, x)] = col(238 + v + spark, 242 + v + spark, 250 + v + spark);
            }
        }
        return t;
    }

    private static int[] brick(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            int row = y / 4;
            int shift = (row % 2) * 4;
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean mortar = y % 4 == 0 || (x + shift) % 8 == 0;
                int base = 148 + new Random(row * 11L + (x + shift) / 8 + 1).nextInt(26);
                int v = n(r, 5);
                t[texIdx(y, x)] = mortar ? col(178 + v, 172 + v, 160 + v) : col(base + v, 68 + v / 2, 54 + v / 2);
            }
        }
        return t;
    }

    private static int[] bedrock(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int base = 74 + n(r, 18);
                if (r.nextInt(7) == 0) base -= 26;
                t[texIdx(y, x)] = col(base, base, base);
            }
        }
        return t;
    }

    private static int[] water(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int wave = ((x + y * 3) % 7 == 0) ? 16 : 0;
                int v = n(r, 4);
                t[texIdx(y, x)] = colA(42 + v + wave / 2, 96 + v + wave, 196 + v + wave, 165);
            }
        }
        return t;
    }

    private static int[] ore(Random r, int cr, int cg, int cb) {
        int[] t = stone(new Random(5));
        for (int i = 0; i < 10; i++) {
            int bx = 1 + r.nextInt(TEX_SIZE - 2), by = 1 + r.nextInt(TEX_SIZE - 2);
            int rad = 1 + r.nextInt(2);
            for (int dy = -rad; dy <= rad; dy++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx * dx + dy * dy > rad * rad + 1) continue;
                    int x = bx + dx, y = by + dy;
                    if (x < 0 || x >= TEX_SIZE || y < 0 || y >= TEX_SIZE) continue;
                    int v = n(r, 16);
                    t[texIdx(y, x)] = col(cr + v, cg + v, cb + v);
                }
            }
        }
        return t;
    }

    private static int[] glass(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean frame = x == 0 || y == 0 || x == TEX_SIZE - 1 || y == TEX_SIZE - 1;
                int v = n(r, 4);
                t[texIdx(y, x)] = frame ? colA(196 + v, 226 + v, 240 + v, 230) : colA(160 + v, 202 + v, 228 + v, 60);
            }
        }
        return t;
    }

    private static int[] cactus(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 8);
                boolean rib = x % 8 == 0 || x % 8 == 7;
                int base = rib ? 44 : 62;
                int c = col(base + v / 2, 112 + v, base + v / 2);
                if (!rib && r.nextInt(9) == 0) c = col(210, 220, 170);
                t[texIdx(y, x)] = c;
            }
        }
        return t;
    }

    private static int[] torch(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean stick = x >= TEX_SIZE / 2 - 1 && x <= TEX_SIZE / 2 && y >= TEX_SIZE / 2 - 1;
                boolean flame = x >= TEX_SIZE / 2 - 3 && x <= TEX_SIZE / 2 + 2 && y >= 1 && y <= TEX_SIZE / 2 + 2;
                int v = n(r, 6);
                if (flame) {
                    int heat = 255 - (y - 1) * 14;
                    t[texIdx(y, x)] = col(255, 170 + heat / 5 + v, 40 + v);
                } else if (stick) {
                    t[texIdx(y, x)] = col(126 + v, 88 + v, 44 + v);
                } else {
                    t[texIdx(y, x)] = 0x00000000;
                }
            }
        }
        return t;
    }

    private static int[] gravel(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int cell = (x / 8) * 7 + (y / 8) * 13;
                int base = 112 + new Random(cell * 17L + 3).nextInt(38) + n(r, 6);
                t[texIdx(y, x)] = col(base, base - 2, base - 6);
            }
        }
        return t;
    }
}
