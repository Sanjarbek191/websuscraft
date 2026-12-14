package websuscraft;

import java.awt.image.BufferedImage;
import java.util.Random;

/** Block ids, their names in four languages, breaking times and 32x32 soft textures drawn in code. */
public final class Blocks {
    public static final int AIR = 0,
            GRASS = 1, DIRT = 2, COARSE_DIRT = 3, CLAY = 4, SAND = 5, RED_SAND = 6,
            GRAVEL = 7, STONE = 8, GRANITE = 9, DIORITE = 10, ANDESITE = 11, CHALK = 12,
            BASALT = 13, LIMESTONE = 14, SNOW = 15, ICE = 16, GRASS_TUFT = 17, LIANA = 18,
            WATER = 19, LAVA = 20, COBBLE = 21, MOSSY_COBBLE = 22, BEDROCK = 23, TORCH = 24,
            CACTUS = 25, SANDSTONE = 26, STONE_BRICKS = 27, SMOOTH_STONE = 28, BRICK = 29,
            WHITE_CONCRETE = 30, GRAY_CONCRETE = 31, BLACK_CONCRETE = 32, OBSIDIAN = 33,
            GLASS = 34, GLASS_RED = 35, GLASS_BLUE = 36, GLASS_GREEN = 37, GLASS_YELLOW = 38,
            GLASS_PURPLE = 39, GLASS_BLACK = 40, CARPET = 41,
            WOOL_WHITE = 42, WOOL_BLACK = 43, WOOL_RED = 44, WOOL_BLUE = 45, WOOL_GREEN = 46,
            WOOL_YELLOW = 47, WOOL_ORANGE = 48, WOOL_PURPLE = 49, WOOL_PINK = 50,
            WOOL_CYAN = 51, WOOL_BROWN = 52, WOOL_GRAY = 53,
            LOG = 54, PLANKS = 55, LEAVES = 56, STRIPPED_LOG = 57,
            BIRCH_LOG = 58, BIRCH_PLANKS = 59, BIRCH_LEAVES = 60, BIRCH_STRIPPED = 61,
            SPRUCE_LOG = 62, SPRUCE_PLANKS = 63, SPRUCE_LEAVES = 64, SPRUCE_STRIPPED = 65,
            JUNGLE_LOG = 66, JUNGLE_PLANKS = 67, JUNGLE_LEAVES = 68, JUNGLE_STRIPPED = 69,
            ACACIA_LOG = 70, ACACIA_PLANKS = 71, ACACIA_LEAVES = 72, ACACIA_STRIPPED = 73,
            COAL = 74, COPPER = 75, IRON = 76, GOLD = 77, DIAMOND = 78, EMERALD = 79,
            REDSTONE = 80, LAPIS = 81, GRASS_JUNGLE = 82, GRASS_SAVANNA = 83,
            SWORD = 84, PICKAXE = 85, AXE = 86, SHOVEL = 87, SPEAR = 88, STICK = 89,
            COAL_ITEM = 90, IRON_INGOT = 91, GOLD_INGOT = 92, DIAMOND_ITEM = 93,
            APPLE = 94, BREAD = 95, WHEAT = 96, MEAT = 97, EGG = 98;
    public static final int COUNT = 99;
    /** First id that is a carried item and not a block. */
    public static final int ITEM_FIRST = SWORD;

    /** Inventory groups. */
    public static final int CAT_ALL = 0, CAT_NATURAL = 1, CAT_WOOD = 2, CAT_ORE = 3,
            CAT_BUILD = 4, CAT_WOOL = 5, CAT_ITEM = 6, CAT_COUNT = 7;
    public static final int[] CAT_OF = new int[COUNT];

    public static final String[] NAME = {
        "Havo", "O'tli blok", "Tuproq", "Qo'pol tuproq", "Loy", "Qum", "Qizil qum",
        "Shag'al", "Tosh", "Granit", "Diorit", "Andezit", "Bo'r", "Bazalt", "Ohaktosh",
        "Qor", "Muz", "Maysa", "Liana", "Suv", "Lava", "Xarsang tosh", "Moxli tosh",
        "Asos tosh", "Mash'al", "Kaktus", "Qumtosh", "Tosh g'isht", "Silliq tosh", "G'isht",
        "Oq beton", "Kulrang beton", "Qora beton", "Obsidian", "Shisha",
        "Qizil shisha", "Ko'k shisha", "Yashil shisha", "Sariq shisha", "Binafsha shisha",
        "Qora shisha", "Gilam",
        "Oq jun", "Qora jun", "Qizil jun", "Ko'k jun", "Yashil jun", "Sariq jun",
        "To'q sariq jun", "Binafsha jun", "Pushti jun", "Moviy jun", "Jigarrang jun",
        "Kulrang jun",
        "Eman yog'ochi", "Eman taxta", "Eman barglari", "Tozalangan eman",
        "Qayin yog'ochi", "Qayin taxta", "Qayin barglari", "Tozalangan qayin",
        "Qoraqarag'ay yog'ochi", "Qoraqarag'ay taxta", "Qoraqarag'ay barglari",
        "Tozalangan qoraqarag'ay",
        "Tropik yog'ochi", "Tropik taxta", "Tropik barglari", "Tozalangan tropik",
        "Akatsiya yog'ochi", "Akatsiya taxta", "Akatsiya barglari", "Tozalangan akatsiya",
        "Ko'mir rudasi", "Mis rudasi", "Temir rudasi", "Oltin rudasi", "Olmos rudasi",
        "Zumrad rudasi", "Qizil tosh rudasi", "Lapis rudasi", "Jungla o'ti", "Savanna o'ti",
        "Qilich", "Ketmon", "Bolta", "Kurak", "Nayza", "Tayoq", "Ko'mir",
        "Temir quyma", "Oltin quyma", "Olmos", "Olma", "Non", "Bug'doy", "Go'sht", "Tuxum"
    };

    /** Block names indexed like {@link #NAME}: Latin Uzbek, Cyrillic Uzbek, Russian, English. */
    public static final String[][] NAME_LANG = {
        NAME,
        {"", "Ўтли блок", "Тупроқ", "Қўпол тупроқ", "Лой", "Қум", "Қизил қум", "Шағал",
            "Тош", "Гранит", "Диорит", "Андезит", "Бўр", "Базальт", "Оҳактош", "Қор",
            "Муз", "Майса", "Лиана", "Сув", "Лава", "Харсанг тош", "Мохли тош",
            "Асос тош", "Машъал", "Кактус", "Қумтош", "Тош ғишт", "Силлиқ тош",
            "Ғишт", "Оқ бетон", "Кулранг бетон", "Қора бетон", "Обсидиан", "Шиша",
            "Қизил шиша", "Кўк шиша", "Яшил шиша", "Сариқ шиша", "Бинафша шиша",
            "Қора шиша", "Гилам", "Оқ жун", "Қора жун", "Қизил жун", "Кўк жун",
            "Яшил жун", "Сариқ жун", "Тўқ сариқ жун", "Бинафша жун", "Пушти жун",
            "Мовий жун", "Жигарранг жун", "Кулранг жун",
            "Эман ёғочи", "Эман тахта", "Эман барглари", "Тозалганган эман",
            "Қайин ёғочи", "Қайин тахта", "Қайин барглари", "Тозалганган қайин",
            "Қорақарағай ёғочи", "Қорақарағай тахта", "Қорақарағай барглари",
            "Тозалганган қорақарағай",
            "Тропик ёғочи", "Тропик тахта", "Тропик барглари", "Тозалганган тропик",
            "Акация ёғочи", "Акация тахта", "Акация барглари", "Тозалганган акация",
            "Кўмир рудаси", "Мис рудаси", "Темир рудаси", "Олтин рудаси", "Олмос рудаси",
            "Зумрад рудаси", "Қизил тош рудаси", "Лапис рудаси", "Жунгла ўти",
            "Саванна ўти", "Қилич", "Кетмон", "Болта", "Курак", "Найза", "Таёқ", "Кўмир",
            "Темир қуйма", "Олтин қуйма", "Олмос", "Олма", "Нон", "Буғдой", "Гўшт", "Тухум"},
        {"", "Блок травы", "Земля", "Грубая земля", "Глина", "Песок", "Красный песок",
            "Гравий", "Камень", "Гранит", "Диорит", "Андезит", "Мел", "Базальт",
            "Известняк", "Снег", "Лёд", "Трава", "Лиана", "Вода", "Лава", "Булыжник",
            "Мшистый камень", "Коренная порода", "Факел", "Кактус", "Песчаник",
            "Каменный кирпич", "Гладкий камень", "Кирпич", "Белый бетон", "Серый бетон",
            "Чёрный бетон", "Обсидиан", "Стекло", "Красное стекло", "Синее стекло",
            "Зелёное стекло", "Жёлтое стекло", "Фиолетовое стекло", "Чёрное стекло",
            "Ковёр", "Белая шерсть", "Чёрная шерсть", "Красная шерсть", "Синяя шерсть",
            "Зелёная шерсть", "Жёлтая шерсть", "Оранжевая шерсть", "Фиолетовая шерсть",
            "Розовая шерсть", "Голубая шерсть", "Коричневая шерсть", "Серая шерсть",
            "Дубовое бревно", "Дубовые доски", "Дубовая листва", "Обтёсанный дуб",
            "Берёзовое бревно", "Берёзовые доски", "Берёзовая листва", "Обтёсанная берёза",
            "Еловое бревно", "Еловые доски", "Еловая листва", "Обтёсанная ель",
            "Тропическое бревно", "Тропические доски", "Тропическая листва",
            "Обтёсанное тропическое дерево", "Бревно акации", "Доски акации",
            "Листва акации", "Обтёсанная акация", "Угольная руда", "Медная руда",
            "Железная руда", "Золотая руда", "Алмазная руда", "Изумрудная руда",
            "Руда красного камня", "Руда лазурита", "Трава джунглей", "Трава саванны",
            "Меч", "Кирка", "Топор", "Лопата", "Копьё", "Палка", "Уголь",
            "Железный слиток", "Золотой слиток", "Алмаз", "Яблоко", "Хлеб", "Пшеница",
            "Мясо", "Яйцо"},
        {"", "Grass block", "Dirt", "Coarse dirt", "Clay", "Sand", "Red sand", "Gravel",
            "Stone", "Granite", "Diorite", "Andesite", "Chalk", "Basalt", "Limestone",
            "Snow", "Ice", "Grass tuft", "Liana", "Water", "Lava", "Cobblestone",
            "Mossy cobblestone", "Bedrock", "Torch", "Cactus", "Sandstone", "Stone bricks",
            "Smooth stone", "Bricks", "White concrete", "Gray concrete", "Black concrete",
            "Obsidian", "Glass", "Red glass", "Blue glass", "Green glass", "Yellow glass",
            "Purple glass", "Black glass", "Carpet", "White wool", "Black wool", "Red wool",
            "Blue wool", "Green wool", "Yellow wool", "Orange wool", "Purple wool",
            "Pink wool", "Cyan wool", "Brown wool", "Gray wool",
            "Oak log", "Oak planks", "Oak leaves", "Stripped oak",
            "Birch log", "Birch planks", "Birch leaves", "Stripped birch",
            "Spruce log", "Spruce planks", "Spruce leaves", "Stripped spruce",
            "Jungle log", "Jungle planks", "Jungle leaves", "Stripped jungle",
            "Acacia log", "Acacia planks", "Acacia leaves", "Stripped acacia",
            "Coal ore", "Copper ore", "Iron ore", "Gold ore", "Diamond ore", "Emerald ore",
            "Redstone ore", "Lapis ore", "Jungle grass", "Savanna grass",
            "Sword", "Pickaxe", "Axe", "Shovel", "Spear", "Stick", "Coal",
            "Iron ingot", "Gold ingot", "Diamond", "Apple", "Bread", "Wheat", "Meat", "Egg"}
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
        HARD[COARSE_DIRT] = 0.5;
        HARD[CLAY] = 0.6;
        HARD[SAND] = 0.5;
        HARD[RED_SAND] = 0.5;
        HARD[GRAVEL] = 0.6;
        HARD[STONE] = 1.6;
        HARD[GRANITE] = 1.7;
        HARD[DIORITE] = 1.7;
        HARD[ANDESITE] = 1.7;
        HARD[CHALK] = 1.2;
        HARD[BASALT] = 1.8;
        HARD[LIMESTONE] = 1.5;
        HARD[SNOW] = 0.3;
        HARD[ICE] = 0.6;
        HARD[GRASS_TUFT] = 0.05;
        HARD[LIANA] = 0.15;
        HARD[WATER] = 1e9;
        HARD[LAVA] = 1e9;
        HARD[COBBLE] = 1.7;
        HARD[MOSSY_COBBLE] = 1.7;
        HARD[BEDROCK] = 1e9;
        HARD[TORCH] = 0.05;
        HARD[CACTUS] = 0.4;
        HARD[SANDSTONE] = 1.4;
        HARD[STONE_BRICKS] = 1.8;
        HARD[SMOOTH_STONE] = 1.6;
        HARD[BRICK] = 1.8;
        HARD[WHITE_CONCRETE] = 1.8;
        HARD[GRAY_CONCRETE] = 1.8;
        HARD[BLACK_CONCRETE] = 1.8;
        HARD[OBSIDIAN] = 6.0;
        HARD[GLASS] = 0.4;
        for (int id = GLASS_RED; id <= GLASS_BLACK; id++) HARD[id] = 0.4;
        HARD[CARPET] = 0.3;
        for (int id = WOOL_WHITE; id <= WOOL_GRAY; id++) HARD[id] = 0.4;
        HARD[LOG] = 1.3;
        HARD[PLANKS] = 1.2;
        HARD[LEAVES] = 0.2;
        HARD[STRIPPED_LOG] = 1.2;
        HARD[BIRCH_LOG] = 1.1;
        HARD[BIRCH_PLANKS] = 1.2;
        HARD[BIRCH_LEAVES] = 0.2;
        HARD[BIRCH_STRIPPED] = 1.1;
        HARD[SPRUCE_LOG] = 1.3;
        HARD[SPRUCE_PLANKS] = 1.2;
        HARD[SPRUCE_LEAVES] = 0.2;
        HARD[SPRUCE_STRIPPED] = 1.2;
        HARD[JUNGLE_LOG] = 1.3;
        HARD[JUNGLE_PLANKS] = 1.2;
        HARD[JUNGLE_LEAVES] = 0.2;
        HARD[JUNGLE_STRIPPED] = 1.2;
        HARD[ACACIA_LOG] = 1.3;
        HARD[ACACIA_PLANKS] = 1.2;
        HARD[ACACIA_LEAVES] = 0.2;
        HARD[ACACIA_STRIPPED] = 1.2;
        HARD[COAL] = 2.4;
        HARD[COPPER] = 2.2;
        HARD[IRON] = 2.8;
        HARD[GOLD] = 2.8;
        HARD[DIAMOND] = 3.4;
        HARD[EMERALD] = 3.2;
        HARD[REDSTONE] = 2.8;
        HARD[LAPIS] = 2.8;
        HARD[GRASS_JUNGLE] = 0.55;
        HARD[GRASS_SAVANNA] = 0.55;
        fillCats();
        build();
    }

    private static void fillCats() {
        for (int i = 1; i < ITEM_FIRST; i++) CAT_OF[i] = CAT_NATURAL;
        for (int id = STONE_BRICKS; id <= CARPET; id++) CAT_OF[id] = CAT_BUILD;
        CAT_OF[SANDSTONE] = CAT_BUILD;
        for (int id = WOOL_WHITE; id <= WOOL_GRAY; id++) CAT_OF[id] = CAT_WOOL;
        for (int id = LOG; id <= ACACIA_STRIPPED; id++) CAT_OF[id] = CAT_WOOD;
        for (int id = COAL; id <= LAPIS; id++) CAT_OF[id] = CAT_ORE;
        for (int id = ITEM_FIRST; id < COUNT; id++) CAT_OF[id] = CAT_ITEM;
    }

    public static boolean solid(int id) {
        return id != AIR && id != WATER && id != LAVA && id != TORCH
                && id != GRASS_TUFT && id != LIANA && !item(id);
    }

    /** A carried thing that can not be put in the world. */
    public static boolean item(int id) {
        return id >= ITEM_FIRST && id < COUNT;
    }

    /** True when a block can be placed into the world. */
    public static boolean placeable(int id) {
        return id > AIR && id < ITEM_FIRST;
    }

    /** Leaves of any tree, used by the rendering passes. */
    public static boolean leaves(int id) {
        return id == LEAVES || id == BIRCH_LEAVES || id == SPRUCE_LEAVES
                || id == JUNGLE_LEAVES || id == ACACIA_LEAVES;
    }

    /** See-through solids drawn in the transparent pass. */
    public static boolean glassy(int id) {
        return id == GLASS || id == ICE || (id >= GLASS_RED && id <= GLASS_BLACK);
    }

    public static boolean opaque(int id) {
        return id != AIR && id != WATER && id != LAVA && id != TORCH
                && id != GRASS_TUFT && id != LIANA && !glassy(id) && !leaves(id);
    }

    /** Blocks drawn in the transparent pass, after the opaque world. */
    public static boolean transparent(int id) {
        return id == WATER || glassy(id) || leaves(id);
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

    // Textures that must keep their sharp edges: leaves, glass, plants, ice.
    private static boolean keepSharp(int id) {
        return leaves(id) || glassy(id) || id == TORCH || id == GRASS_TUFT
                || id == LIANA || item(id);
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
        TOP[COARSE_DIRT] = SIDE[COARSE_DIRT] = coarseDirt(new Random(74));
        TOP[CLAY] = SIDE[CLAY] = clay(new Random(75));
        TOP[STONE] = SIDE[STONE] = stone(new Random(3));
        TOP[COBBLE] = SIDE[COBBLE] = cobble(r);
        TOP[MOSSY_COBBLE] = SIDE[MOSSY_COBBLE] = mossyCobble(new Random(76));
        TOP[PLANKS] = SIDE[PLANKS] = planks(r, 168, 132, 84);
        SIDE[LOG] = logSide(new Random(4), 96, 76, 48);
        TOP[LOG] = logTop(r, 176, 148, 108);
        TOP[LEAVES] = SIDE[LEAVES] = leaves(new Random(5), 48, 108, 40);
        TOP[SAND] = SIDE[SAND] = sand(r, 220, 208, 158);
        TOP[RED_SAND] = SIDE[RED_SAND] = sand(new Random(77), 206, 128, 74);
        TOP[BRICK] = SIDE[BRICK] = brick(r);
        TOP[BEDROCK] = SIDE[BEDROCK] = bedrock(r);
        TOP[WATER] = SIDE[WATER] = water(new Random(9));
        TOP[LAVA] = SIDE[LAVA] = lava(new Random(10));
        TOP[COAL] = SIDE[COAL] = ore(new Random(21), 52, 52, 52);
        TOP[IRON] = SIDE[IRON] = ore(new Random(22), 198, 160, 118);
        TOP[GOLD] = SIDE[GOLD] = ore(new Random(23), 240, 208, 60);
        TOP[DIAMOND] = SIDE[DIAMOND] = ore(new Random(24), 90, 230, 226);
        TOP[EMERALD] = SIDE[EMERALD] = ore(new Random(78), 44, 208, 88);
        TOP[REDSTONE] = SIDE[REDSTONE] = ore(new Random(79), 210, 40, 40);
        TOP[LAPIS] = SIDE[LAPIS] = ore(new Random(80), 40, 74, 196);
        TOP[GLASS] = SIDE[GLASS] = glass(new Random(25), 176, 210, 232);
        TOP[CACTUS] = SIDE[CACTUS] = cactus(new Random(26));
        TOP[GRAVEL] = SIDE[GRAVEL] = gravel(new Random(27));
        TOP[TORCH] = SIDE[TORCH] = torch(new Random(28));
        TOP[COPPER] = SIDE[COPPER] = ore(new Random(29), 214, 122, 84);
        TOP[SNOW] = SIDE[SNOW] = snow(new Random(30));
        TOP[ICE] = SIDE[ICE] = ice(new Random(81));

        // Rocks that only change their colour.
        TOP[GRANITE] = SIDE[GRANITE] = tintedStone(new Random(82), 152, 96, 84);
        TOP[DIORITE] = SIDE[DIORITE] = tintedStone(new Random(83), 204, 204, 200);
        TOP[ANDESITE] = SIDE[ANDESITE] = tintedStone(new Random(84), 130, 132, 132);
        TOP[CHALK] = SIDE[CHALK] = tintedStone(new Random(85), 232, 232, 222);
        TOP[LIMESTONE] = SIDE[LIMESTONE] = limestone(new Random(86));
        TOP[BASALT] = SIDE[BASALT] = basalt(new Random(87));
        TOP[OBSIDIAN] = SIDE[OBSIDIAN] = obsidian(new Random(88));
        TOP[SANDSTONE] = SIDE[SANDSTONE] = sandstone(new Random(89));
        TOP[STONE_BRICKS] = SIDE[STONE_BRICKS] = stoneBricks(new Random(90));
        TOP[SMOOTH_STONE] = SIDE[SMOOTH_STONE] = smoothStone(new Random(91));
        TOP[WHITE_CONCRETE] = SIDE[WHITE_CONCRETE] = concrete(new Random(92), 226, 228, 228);
        TOP[GRAY_CONCRETE] = SIDE[GRAY_CONCRETE] = concrete(new Random(93), 124, 126, 126);
        TOP[BLACK_CONCRETE] = SIDE[BLACK_CONCRETE] = concrete(new Random(94), 34, 34, 38);

        // Plants.
        TOP[GRASS_TUFT] = SIDE[GRASS_TUFT] = grassTuft(new Random(95), 88, 150, 60);
        TOP[LIANA] = SIDE[LIANA] = liana(new Random(96), 56, 118, 46);

        // Coloured glass, wool and carpet.
        int[][] glassCols = {
            {GLASS_RED, 226, 70, 70}, {GLASS_BLUE, 70, 120, 226}, {GLASS_GREEN, 80, 200, 96},
            {GLASS_YELLOW, 232, 220, 80}, {GLASS_PURPLE, 168, 90, 210},
            {GLASS_BLACK, 40, 40, 48}
        };
        for (int i = 0; i < glassCols.length; i++) {
            int id = glassCols[i][0];
            TOP[id] = SIDE[id] = glass(new Random(100 + i), glassCols[i][1], glassCols[i][2],
                    glassCols[i][3]);
        }
        int[][] woolCols = {
            {WOOL_WHITE, 232, 232, 228}, {WOOL_BLACK, 40, 40, 44}, {WOOL_RED, 186, 62, 56},
            {WOOL_BLUE, 62, 88, 176}, {WOOL_GREEN, 90, 150, 62}, {WOOL_YELLOW, 224, 200, 74},
            {WOOL_ORANGE, 216, 130, 52}, {WOOL_PURPLE, 140, 78, 170}, {WOOL_PINK, 224, 156, 176},
            {WOOL_CYAN, 88, 168, 184}, {WOOL_BROWN, 130, 92, 60}, {WOOL_GRAY, 120, 120, 122}
        };
        for (int i = 0; i < woolCols.length; i++) {
            int id = woolCols[i][0];
            TOP[id] = SIDE[id] = wool(new Random(200 + i), woolCols[i][1], woolCols[i][2],
                    woolCols[i][3]);
        }
        TOP[CARPET] = SIDE[CARPET] = carpet(new Random(230), 176, 56, 52);

        // The five tree sets: log, planks, leaves and a stripped log.
        int[][] trees = {
            {LOG, PLANKS, LEAVES, STRIPPED_LOG, 96, 76, 48, 168, 140, 96},
            {BIRCH_LOG, BIRCH_PLANKS, BIRCH_LEAVES, BIRCH_STRIPPED, 214, 208, 190, 226, 218, 196},
            {SPRUCE_LOG, SPRUCE_PLANKS, SPRUCE_LEAVES, SPRUCE_STRIPPED, 72, 52, 34, 132, 100, 72},
            {JUNGLE_LOG, JUNGLE_PLANKS, JUNGLE_LEAVES, JUNGLE_STRIPPED, 84, 68, 42, 158, 132, 88},
            {ACACIA_LOG, ACACIA_PLANKS, ACACIA_LEAVES, ACACIA_STRIPPED, 112, 74, 44, 180, 128, 84}
        };
        for (int i = 0; i < trees.length; i++) {
            int[] t = trees[i];
            if (t[0] != BIRCH_LOG) SIDE[t[0]] = logSide(new Random(300 + i), t[4], t[5], t[6]);
            TOP[t[0]] = logTop(r, t[4] + 80, t[5] + 72, t[6] + 60);
            SIDE[t[1]] = planks(new Random(310 + i), t[7], t[8], t[9]);
            TOP[t[1]] = SIDE[t[1]];
            SIDE[t[2]] = leaves(new Random(320 + i), t[4], t[5] + 20, t[6]);
            TOP[t[2]] = SIDE[t[2]];
            SIDE[t[3]] = strippedLog(new Random(330 + i), t[7], t[8], t[9]);
            TOP[t[3]] = logTop(r, t[4] + 40, t[5] + 30, t[6] + 20);
        }

        // Items: drawn with a see-through background.
        SIDE[SWORD] = sword(new Random(400));
        SIDE[PICKAXE] = pickaxe(new Random(401));
        SIDE[AXE] = axe(new Random(402));
        SIDE[SHOVEL] = shovel(new Random(403));
        SIDE[SPEAR] = spear(new Random(404));
        SIDE[STICK] = stick(new Random(405));
        SIDE[COAL_ITEM] = lump(new Random(406), 40, 40, 42);
        SIDE[IRON_INGOT] = ingot(new Random(407), 200, 200, 206);
        SIDE[GOLD_INGOT] = ingot(new Random(408), 238, 200, 70);
        SIDE[DIAMOND_ITEM] = gem(new Random(409), 90, 226, 220);
        SIDE[APPLE] = apple(new Random(410));
        SIDE[BREAD] = bread(new Random(411));
        SIDE[WHEAT] = wheat(new Random(412));
        SIDE[MEAT] = meat(new Random(413));
        SIDE[EGG] = egg(new Random(414));

        for (int id = 1; id < COUNT; id++) {
            // Blur only the solid textures: leaves, glass, plants and items
            // must keep their see-through pixels sharp.
            if (keepSharp(id)) continue;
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

    // ------------------------------------------------------------ ground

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

    /** Dirt with small dark pebbles. */
    private static int[] coarseDirt(Random r) {
        int[] t = dirt(r);
        for (int i = 0; i < 26; i++) {
            int cx = r.nextInt(TEX_SIZE), cy = r.nextInt(TEX_SIZE);
            int rad = 1 + r.nextInt(2);
            int v = n(r, 8);
            for (int dy = -rad; dy <= rad; dy++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx * dx + dy * dy > rad * rad) continue;
                    int x = ((cx + dx) % TEX_SIZE + TEX_SIZE) % TEX_SIZE;
                    int y = ((cy + dy) % TEX_SIZE + TEX_SIZE) % TEX_SIZE;
                    t[texIdx(y, x)] = col(104 + v, 78 + v, 56 + v);
                }
            }
        }
        return t;
    }

    private static int[] clay(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 5);
                int band = (y / 7) % 2 == 0 ? 4 : 0;
                t[texIdx(y, x)] = col(158 + v + band, 172 + v + band, 184 + v + band);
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

    /** Stone with a colour: granite, diorite, andesite, chalk. */
    private static int[] tintedStone(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 9);
                int blotch = ((x / 7) * 5 + (y / 6) * 3) % 13 == 0 ? -14 : 0;
                int light = ((x * 3 + y * 7) % 17 == 0) ? 12 : 0;
                t[texIdx(y, x)] = col(cr + v + blotch + light, cg + v + blotch + light,
                        cb + v + blotch + light);
            }
        }
        return t;
    }

    /** Pale stone with small shell marks. */
    private static int[] limestone(Random r) {
        int[] t = tintedStone(r, 200, 196, 176);
        for (int i = 0; i < 14; i++) {
            int cx = r.nextInt(TEX_SIZE), cy = r.nextInt(TEX_SIZE);
            int v = n(r, 8);
            for (int k = 0; k < 5; k++) {
                int x = (cx + k) % TEX_SIZE, y = (cy + ((k * 3) % 2)) % TEX_SIZE;
                t[texIdx(y, x)] = col(168 + v, 162 + v, 140 + v);
            }
        }
        return t;
    }

    private static int[] basalt(Random r) {
        int[] t = blank();
        int[] column = new int[TEX_SIZE];
        for (int x = 0; x < TEX_SIZE; x++) column[x] = 62 + new Random(x * 29L + 7).nextInt(20);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 5);
                int base = column[x] + v;
                if (x % 6 == 0) base -= 12;
                t[texIdx(y, x)] = col(base + 6, base + 4, base + 10);
            }
        }
        return t;
    }

    private static int[] obsidian(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 6);
                int glint = (x * 5 + y * 9) % 23 == 0 ? 22 : 0;
                t[texIdx(y, x)] = col(32 + v + glint, 26 + v + glint, 52 + v + glint);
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

    /** Cobble with green moss in the joints. */
    private static int[] mossyCobble(Random r) {
        int[] t = cobble(r);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int shift = (y / 8) * 3;
                boolean mortar = (x + shift) % 5 == 0 || y % 4 == 0;
                if (!mortar) continue;
                int v = n(r, 10);
                if (r.nextInt(4) != 0) t[texIdx(y, x)] = col(72 + v, 104 + v, 56 + v);
            }
        }
        return t;
    }

    private static int[] planks(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            int row = y / 8;
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean line = y % 8 == 7;
                boolean seam = (x + row * 6) % 9 == 0;
                int k = line ? -40 : seam ? -22 : 0;
                int j = n(r, 6);
                t[texIdx(y, x)] = col(cr + k + j, cg + k + j, cb + k + j);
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

    /** Stripped log: pale wood with long streaks. */
    private static int[] strippedLog(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 6);
                int streak = (x * 5 + (y / 12) * 3) % 7 == 0 ? -14 : 0;
                t[texIdx(y, x)] = col(cr + v + streak, cg + v + streak, cb + v + streak);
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

    private static int[] sand(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 7);
                int dot = r.nextInt(13) == 0 ? -12 : 0;
                t[texIdx(y, x)] = col(cr + v + dot, cg + v + dot, cb + v + dot);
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

    /** Clear blue ice with a few long cracks. */
    private static int[] ice(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 5);
                boolean crack = (x * 3 - y * 2) % 19 == 0;
                int cr = 168 + v, cg = 208 + v, cb = 236 + v;
                if (crack) { cr -= 20; cg -= 16; cb -= 12; }
                t[texIdx(y, x)] = colA(cr, cg, cb, 242);
            }
        }
        return t;
    }

    private static int[] lava(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double wave = Math.sin(x * 0.42 + y * 0.28) * 18 + Math.cos(y * 0.5 - x * 0.2) * 14;
                int v = n(r, 10) + (int) Math.round(wave);
                int hot = (x * 5 + y * 7) % 13 == 0 ? 30 : 0;
                t[texIdx(y, x)] = col(228 + v / 3 + hot, 96 + v + hot / 2, 24 + v / 2);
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

    private static int[] glass(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean frame = x == 0 || y == 0 || x == TEX_SIZE - 1 || y == TEX_SIZE - 1;
                int v = n(r, 4);
                t[texIdx(y, x)] = frame ? colA(Math.min(255, cr + 40 + v), Math.min(255, cg + 40 + v),
                        Math.min(255, cb + 40 + v), 230) : colA(cr + v, cg + v, cb + v, 60);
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

    private static int[] sandstone(Random r) {
        int[] t = sand(r, 222, 210, 160);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                if (y % 10 == 0 || (y % 10 == 9 && (x + y) % 5 == 0)) {
                    t[texIdx(y, x)] = col(188 + n(r, 5), 176 + n(r, 5), 132 + n(r, 5));
                }
            }
        }
        return t;
    }

    private static int[] stoneBricks(Random r) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            int row = y / 8;
            int shift = (row % 2) * 8;
            for (int x = 0; x < TEX_SIZE; x++) {
                boolean mortar = y % 8 == 0 || (x + shift) % 16 == 0;
                int v = n(r, 5);
                int base = 118 + new Random(row * 7L + (x + shift) / 16 + 1).nextInt(20);
                if (mortar) t[texIdx(y, x)] = col(78 + v, 78 + v, 80 + v);
                else t[texIdx(y, x)] = col(base + v, base + v, base + 2 + v);
            }
        }
        return t;
    }

    private static int[] smoothStone(Random r) {
        int[] t = stone(r);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int c = t[texIdx(y, x)];
                int g = ((c >> 8) & 255);
                if (y % 9 == 0) g -= 10;
                t[texIdx(y, x)] = col(g, g, g);
            }
        }
        return t;
    }

    /** Flat concrete: very little noise, no pattern. */
    private static int[] concrete(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 3);
                if (r.nextInt(23) == 0) v -= 8;
                t[texIdx(y, x)] = col(cr + v, cg + v, cb + v);
            }
        }
        return t;
    }

    /** Soft wool: fine fibres and a gentle weave. */
    private static int[] wool(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int v = n(r, 7);
                int weave = ((x + y) % 4 == 0) ? 5 : ((x - y) % 4 == 0) ? -5 : 0;
                t[texIdx(y, x)] = col(cr + v + weave, cg + v + weave, cb + v + weave);
            }
        }
        return t;
    }

    private static int[] carpet(Random r, int cr, int cg, int cb) {
        int[] t = wool(r, cr, cg, cb);
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                if (x == 0 || y == 0 || x == TEX_SIZE - 1 || y == TEX_SIZE - 1) {
                    int v = n(r, 5);
                    t[texIdx(y, x)] = col(cr - 26 + v, cg - 22 + v, cb - 20 + v);
                }
            }
        }
        return t;
    }

    /** Short grass: green blades on a see-through background. */
    private static int[] grassTuft(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        int blades = 11;
        for (int i = 0; i < blades; i++) {
            int bx = 2 + r.nextInt(TEX_SIZE - 4);
            int top = 3 + r.nextInt(TEX_SIZE / 2);
            int bend = r.nextInt(5) - 2;
            for (int y = TEX_SIZE - 1; y >= top; y--) {
                int x = bx + (int) Math.round(bend * (TEX_SIZE - 1 - y) / (double) (TEX_SIZE - top));
                int v = n(r, 14) + (y < TEX_SIZE / 2 ? 12 : 0);
                if (x >= 0 && x < TEX_SIZE) t[texIdx(y, x)] = colA(cr + v, cg + v, cb + v, 245);
            }
        }
        return t;
    }

    /** Liana: hanging green strands with gaps between them. */
    private static int[] liana(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int i = 0; i < 7; i++) {
            int bx = 1 + r.nextInt(TEX_SIZE - 2);
            int start = r.nextInt(8);
            int end = TEX_SIZE - r.nextInt(10);
            for (int y = start; y < end; y++) {
                int x = bx + (r.nextInt(3) == 0 ? (r.nextBoolean() ? 1 : 0) : 0);
                int v = n(r, 12);
                if (x < TEX_SIZE) t[texIdx(y, x)] = colA(cr + v, cg + v, cb + v, 245);
                if (r.nextInt(3) == 0) {
                    int lx = x - 1;
                    if (lx >= 0) t[texIdx(y, lx)] = colA(cr + v - 6, cg + v - 4, cb + v - 6, 235);
                }
            }
        }
        return t;
    }

    // ------------------------------------------------------------- items

    private static void dot(int[] t, int x, int y, int c) {
        if (x < 0 || y < 0 || x >= TEX_SIZE || y >= TEX_SIZE) return;
        if (((c >>> 24) & 255) == 0) return;
        t[texIdx(y, x)] = c;
    }

    private static void thickLine(int[] t, double x0, double y0, double x1, double y1,
                                  double rad, int c) {
        double dx = x1 - x0, dy = y1 - y0;
        double len2 = dx * dx + dy * dy;
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double px_ = x + 0.5, py_ = y + 0.5;
                double u = len2 == 0 ? 0 : ((px_ - x0) * dx + (py_ - y0) * dy) / len2;
                u = u < 0 ? 0 : u > 1 ? 1 : u;
                double ddx = px_ - (x0 + dx * u), ddy = py_ - (y0 + dy * u);
                if (ddx * ddx + ddy * ddy <= rad * rad) dot(t, x, y, c);
            }
        }
    }

    private static void oval(int[] t, double cx, double cy, double rx, double ry, int c) {
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double dx = (x + 0.5 - cx) / rx, dy = (y + 0.5 - cy) / ry;
                if (dx * dx + dy * dy <= 1.0) dot(t, x, y, c);
            }
        }
    }

    private static void fillRect(int[] t, int x0, int y0, int x1, int y1, int c) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) dot(t, x, y, c);
        }
    }

    /** Adds a little grain to the opaque pixels of an item. */
    private static void jitter(int[] t, Random r, int amount) {
        for (int i = 0; i < t.length; i++) {
            int c = t[i];
            if (((c >>> 24) & 255) == 0) continue;
            int v = n(r, amount);
            t[i] = colA(((c >> 16) & 255) + v, ((c >> 8) & 255) + v, (c & 255) + v, (c >>> 24) & 255);
        }
    }

    private static int[] sword(Random r) {
        int[] t = blank();
        thickLine(t, 12.5, 19.5, 26.0, 6.0, 1.7, col(198, 204, 214));
        thickLine(t, 13.0, 19.0, 25.5, 6.5, 0.7, col(240, 245, 255));
        thickLine(t, 9.0, 16.5, 16.0, 23.5, 1.4, col(176, 146, 66));
        thickLine(t, 7.5, 24.5, 12.0, 20.0, 1.6, col(92, 62, 38));
        dot(t, 6, 26, col(70, 46, 28));
        jitter(t, r, 6);
        return t;
    }

    private static int[] pickaxe(Random r) {
        int[] t = blank();
        thickLine(t, 7.5, 26.0, 20.0, 13.5, 1.6, col(120, 88, 54));
        thickLine(t, 9.0, 11.0, 24.0, 7.5, 1.9, col(186, 190, 198));
        thickLine(t, 9.0, 11.0, 7.0, 15.0, 1.5, col(186, 190, 198));
        thickLine(t, 24.0, 7.5, 26.0, 12.0, 1.5, col(186, 190, 198));
        thickLine(t, 10.0, 10.5, 23.0, 7.6, 0.6, col(222, 226, 234));
        jitter(t, r, 6);
        return t;
    }

    private static int[] axe(Random r) {
        int[] t = blank();
        thickLine(t, 7.0, 26.0, 18.0, 15.0, 1.6, col(120, 88, 54));
        thickLine(t, 16.5, 7.0, 24.0, 15.0, 2.2, col(188, 192, 200));
        thickLine(t, 24.0, 8.0, 26.0, 15.0, 1.4, col(214, 218, 226));
        oval(t, 20.0, 11.0, 4.0, 3.4, col(188, 192, 200));
        jitter(t, r, 6);
        return t;
    }

    private static int[] shovel(Random r) {
        int[] t = blank();
        thickLine(t, 7.0, 26.0, 19.0, 14.0, 1.6, col(120, 88, 54));
        oval(t, 22.0, 10.5, 3.6, 4.6, col(190, 194, 202));
        thickLine(t, 22.0, 15.0, 22.0, 6.0, 0.8, col(224, 228, 236));
        jitter(t, r, 6);
        return t;
    }

    private static int[] spear(Random r) {
        int[] t = blank();
        thickLine(t, 5.0, 27.0, 23.0, 9.0, 1.3, col(126, 92, 56));
        thickLine(t, 21.0, 11.0, 27.0, 5.0, 1.6, col(198, 202, 210));
        thickLine(t, 23.0, 9.0, 26.0, 6.0, 0.6, col(236, 240, 248));
        thickLine(t, 19.0, 13.0, 21.0, 15.0, 1.0, col(96, 70, 42));
        jitter(t, r, 6);
        return t;
    }

    private static int[] stick(Random r) {
        int[] t = blank();
        thickLine(t, 9.0, 24.5, 23.0, 10.5, 1.4, col(122, 90, 54));
        thickLine(t, 10.0, 23.5, 22.0, 11.5, 0.5, col(150, 114, 72));
        jitter(t, r, 7);
        return t;
    }

    private static int[] lump(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        oval(t, 16.0, 17.0, 7.5, 6.5, col(cr, cg, cb));
        oval(t, 13.0, 14.5, 2.6, 2.0, col(cr + 40, cg + 40, cb + 40));
        jitter(t, r, 10);
        return t;
    }

    private static int[] ingot(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        fillRect(t, 8, 15, 24, 21, col(cr, cg, cb));
        fillRect(t, 10, 12, 22, 14, col(cr + 18, cg + 18, cb + 18));
        fillRect(t, 10, 22, 22, 23, col(cr - 40, cg - 40, cb - 40));
        fillRect(t, 8, 15, 9, 21, col(cr - 24, cg - 24, cb - 24));
        fillRect(t, 12, 13, 20, 14, col(cr + 40, cg + 40, cb + 40));
        jitter(t, r, 6);
        return t;
    }

    private static int[] gem(Random r, int cr, int cg, int cb) {
        int[] t = blank();
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                double dx = Math.abs(x + 0.5 - 16.0) / 8.0, dy = Math.abs(y + 0.5 - 16.0) / 9.0;
                if (dx + dy <= 1.0) dot(t, x, y, col(cr, cg, cb));
                if (dx + dy <= 1.0 && dx + dy > 0.55 && dx < dy) {
                    dot(t, x, y, col(cr + 30, cg + 20, cb + 20));
                }
            }
        }
        thickLine(t, 13.0, 10.0, 12.0, 14.0, 0.8, col(220, 255, 250));
        jitter(t, r, 6);
        return t;
    }

    private static int[] apple(Random r) {
        int[] t = blank();
        oval(t, 16.0, 18.0, 7.6, 7.2, col(196, 48, 44));
        oval(t, 13.0, 15.0, 2.4, 2.2, col(226, 96, 84));
        thickLine(t, 16.0, 11.0, 16.5, 6.5, 0.9, col(96, 66, 36));
        oval(t, 20.0, 8.5, 3.0, 1.8, col(76, 148, 60));
        jitter(t, r, 7);
        return t;
    }

    private static int[] bread(Random r) {
        int[] t = blank();
        oval(t, 16.0, 17.0, 8.4, 5.6, col(196, 142, 72));
        oval(t, 16.0, 15.2, 7.2, 3.4, col(220, 172, 98));
        for (int i = -1; i <= 1; i++) {
            thickLine(t, 12.0 + i * 4, 13.0, 15.0 + i * 4, 20.0, 0.8, col(168, 112, 56));
        }
        jitter(t, r, 7);
        return t;
    }

    private static int[] wheat(Random r) {
        int[] t = blank();
        int[] xs = {9, 16, 23};
        for (int i = 0; i < xs.length; i++) {
            int x = xs[i];
            thickLine(t, x, 27.0, x + (i - 1) * 2, 7.0, 0.9, col(186, 158, 66));
            for (int k = 0; k < 5; k++) {
                int y = 8 + k * 3;
                oval(t, x + (i - 1) * 2 * (k / 5.0) + 1.4, y, 1.7, 1.2, col(226, 198, 92));
                oval(t, x + (i - 1) * 2 * (k / 5.0) - 1.4, y + 1, 1.5, 1.1, col(206, 176, 76));
            }
        }
        jitter(t, r, 7);
        return t;
    }

    private static int[] meat(Random r) {
        int[] t = blank();
        oval(t, 17.0, 16.0, 8.0, 6.6, col(178, 62, 58));
        oval(t, 17.0, 15.0, 5.8, 4.4, col(206, 92, 82));
        thickLine(t, 8.0, 25.0, 12.0, 21.0, 1.6, col(232, 226, 206));
        oval(t, 7.0, 26.0, 2.2, 2.0, col(238, 232, 212));
        jitter(t, r, 7);
        return t;
    }

    private static int[] egg(Random r) {
        int[] t = blank();
        oval(t, 16.0, 16.5, 6.0, 8.0, col(238, 228, 198));
        oval(t, 13.5, 12.5, 2.0, 2.2, col(250, 244, 224));
        for (int i = 0; i < 9; i++) {
            int x = 11 + r.nextInt(10), y = 11 + r.nextInt(12);
            dot(t, x, y, col(206, 192, 158));
        }
        jitter(t, r, 5);
        return t;
    }
}
