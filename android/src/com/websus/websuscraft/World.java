package com.websus.websuscraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.*;


/**
 * An endless block world built from 16 x 128 x 16 chunks. A chunk is made the
 * first time it comes near the player and is dropped again when the player
 * walks far away. Nothing is saved on disk; the seed makes the world repeat.
 */
public final class World {
    public static final int H = 128, SEA = 62, CHUNK = 16;

    public final long seed;

    private final Map<Long, Chunk> chunks = new HashMap<>();
    private final Map<Long, List<int[]>> pending = new ConcurrentHashMap<>();
    private final List<Chunk> dirty = new ArrayList<>();
    private final List<Chunk> near = new ArrayList<>();
    private final Object asyncLock = new Object();
    private final ConcurrentLinkedDeque<Long> asyncQueue = new ConcurrentLinkedDeque<>();
    private final Set<Long> asyncQueued = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
    private final ConcurrentHashMap<Long, Chunk> asyncDone = new ConcurrentHashMap<>();
    private Thread asyncThread;
    private volatile boolean asyncStop;
    private volatile double asyncPX, asyncPZ;
    private volatile int asyncRadius;
    private volatile int asyncPending;


    /** One 16 x 128 x 16 column of blocks. */
    public static final class Chunk {
        public final int cx, cz;
        public final byte[] b = new byte[CHUNK * H * CHUNK];
        public final int[] top = new int[CHUNK * CHUNK];
        public int[] vis = new int[2048];
        public int visCount;
        public boolean visDirty = true;
        /** Bumped each time the visible-block list is rebuilt. The renderer
         *  rebuilds a chunk mesh when this changes (a neighbour loading can
         *  hide border faces, so old meshes must not be kept). */
        public int meshVersion;

        Chunk(int cx, int cz) {
            this.cx = cx;
            this.cz = cz;
        }

        public int at(int x, int y, int z) {
            return b[(y * CHUNK + z) * CHUNK + x];
        }

        void put(int x, int y, int z, int id) {
            b[(y * CHUNK + z) * CHUNK + x] = (byte) id;
        }
    }

    public World(long seed) {
        this.seed = seed;
    }

    // ---------------------------------------------------------------- access

    public static long key(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xffffffffL);
    }

    public Chunk loaded(int cx, int cz) {
        return chunks.get(key(cx, cz));
    }

    /** Returns the chunk, making it first when it is not loaded yet. */
    public Chunk chunk(int cx, int cz) {
        long k = key(cx, cz);
        Chunk c = chunks.get(k);
        if (c != null) return c;
        c = generate(cx, cz);
        List<int[]> add = pending.remove(k);
        if (add != null) {
            for (int[] e : add) {
                int lx = e[0] & 15, lz = e[2] & 15;
                if (e[1] >= 0 && e[1] < H) c.put(lx, e[1], lz, e[3]);
            }
        }
        computeTop(c);
        chunks.put(k, c);
        cached = c;
        dirty.add(c);
        // A new chunk can hide border faces of its neighbours: mark them dirty
        // so their meshes are rebuilt without the now-covered faces.
        int[][] nb = {{cx - 1, cz}, {cx + 1, cz}, {cx, cz - 1}, {cx, cz + 1}};
        for (int[] n : nb) {
            Chunk o = chunks.get(key(n[0], n[1]));
            if (o != null && !o.visDirty) {
                o.visDirty = true;
                dirty.add(o);
            }
        }
        return c;
    }

    private Chunk cached;

    /** Fast lookup with a one chunk cache: blocks are read in runs. */
    private Chunk chunkAt(int x, int z) {
        int cx = x >> 4, cz = z >> 4;
        Chunk c = cached;
        if (c != null && c.cx == cx && c.cz == cz) return c;
        c = chunks.get(key(cx, cz));
        if (c != null) cached = c;
        return c;
    }

    public int get(int x, int y, int z) {
        if (y < 0 || y >= H) return Blocks.AIR;
        Chunk c = chunkAt(x, z);
        if (c == null) return Blocks.AIR;
        return c.at(x & 15, y, z & 15);
    }

    public boolean inside(int x, int z) {
        return true;
    }

    public boolean solid(int x, int y, int z) {
        if (y < 0) return true;
        if (y >= H) return false;
        return Blocks.solid(get(x, y, z));
    }

    public boolean opaque(int x, int y, int z) {
        if (y < 0) return true;
        if (y >= H) return false;
        return Blocks.opaque(get(x, y, z));
    }

    public boolean isWater(int x, int y, int z) {
        return get(x, y, z) == Blocks.WATER;
    }

    public void set(int x, int y, int z, int id) {
        if (y < 0 || y >= H) return;
        Chunk c = chunk(x >> 4, z >> 4);
        int lx = x & 15, lz = z & 15;
        if (c.at(lx, y, lz) == id) return;
        c.put(lx, y, lz, id);
        c.visDirty = true;
        if (!dirty.contains(c)) dirty.add(c);
        refreshTop(c, lx, lz);
        markDirty(x - 1, z);
        markDirty(x + 1, z);
        markDirty(x, z - 1);
        markDirty(x, z + 1);
    }

    private void markDirty(int x, int z) {
        Chunk c = chunkAt(x, z);
        if (c == null) return;
        c.visDirty = true;
        if (!dirty.contains(c)) dirty.add(c);
    }

    public int skyAt(int x, int z) {
        Chunk c = chunkAt(x, z);
        if (c == null) return H;
        return c.top[(z & 15) * CHUNK + (x & 15)];
    }

    /** Highest solid block of a column. */
    public int topSolid(int x, int z) {
        Chunk c = chunkAt(x, z);
        if (c == null) c = chunk(x >> 4, z >> 4);
        return c.top[(z & 15) * CHUNK + (x & 15)];
    }

    private void refreshTop(Chunk c, int lx, int lz) {
        for (int y = H - 1; y >= 0; y--) {
            if (Blocks.solid(c.at(lx, y, lz))) {
                c.top[lz * CHUNK + lx] = y;
                return;
            }
        }
        c.top[lz * CHUNK + lx] = 0;
    }

    private void computeTop(Chunk c) {
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                refreshTop(c, lx, lz);
            }
        }
    }

    // ------------------------------------------------------------ async gen
    /** Queues missing chunks around the player. Never blocks the caller. */
    public void asyncRequest(double px, double pz, int radius) {
        asyncPX = px; asyncPZ = pz; asyncRadius = radius;
    }
    private void startAsyncThreadLocked() {
        if (asyncThread != null && asyncThread.isAlive()) return;
        asyncStop = false;
        asyncThread = new Thread(this::asyncLoop, "WorldGen");
        asyncThread.setDaemon(true);
        asyncThread.start();
    }
    private void asyncLoop() {
        while (!asyncStop) {
            Long k;
            synchronized (asyncLock) {
                while (asyncQueue.isEmpty() && !asyncStop) {
                    try { asyncLock.wait(100); } catch (InterruptedException e) { return; }
                }
                if (asyncStop) return;
                k = asyncQueue.pollFirst();
            }
            int cx = (int) (k >> 32), cz = (int) (k & 0xffffffffL);
            int pcx = (int) Math.floor(asyncPX / CHUNK), pcz = (int) Math.floor(asyncPZ / CHUNK);
            if (Math.abs(cx - pcx) > asyncRadius + 2 || Math.abs(cz - pcz) > asyncRadius + 2) {
                asyncQueued.remove(k); synchronized (asyncLock) { asyncPending--; } continue;
            }
            Chunk c = generate(cx, cz);
            List<int[]> add;
            synchronized (pending) { add = pending.remove(k); }
            if (add != null) for (int[] e : add) { int lx = e[0] & 15, lz = e[2] & 15; if (e[1] >= 0 && e[1] < H) c.put(lx, e[1], lz, e[3]); }
            computeTop(c);
            asyncDone.put(k, c);
        }
    }
    /** Installs finished chunks on the main thread and queues the next ring. */
    public int asyncTick(int budget) {
        synchronized (asyncLock) { startAsyncThreadLocked(); }
        int installed = 0;
        for (Map.Entry<Long, Chunk> e : asyncDone.entrySet()) {
            if (installed >= budget) break;
            if (asyncDone.remove(e.getKey(), e.getValue())) {
                asyncQueued.remove(e.getKey());
                install(e.getValue());
                installed++;
            }
        }
        queueAround(asyncPX, asyncPZ, asyncRadius);
        return installed;
    }
    private void queueAround(double px, double pz, int radius) {
        int pcx = (int) Math.floor(px / CHUNK), pcz = (int) Math.floor(pz / CHUNK);
        for (int r = 0; r <= radius; r++) for (int dz = -r; dz <= r; dz++) for (int dx = -r; dx <= r; dx++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
            long k = key(pcx + dx, pcz + dz);
            if (chunks.containsKey(k) || asyncDone.containsKey(k) || !asyncQueued.add(k)) continue;
            asyncQueue.addLast(k); asyncPending++;
        }
        synchronized (asyncLock) { asyncLock.notifyAll(); }
    }
    private void install(Chunk c) {
        long k = key(c.cx, c.cz);
        if (chunks.containsKey(k)) return;
        chunks.put(k, c); cached = c; dirty.add(c);
        int[][] nb = {{c.cx - 1, c.cz}, {c.cx + 1, c.cz}, {c.cx, c.cz - 1}, {c.cx, c.cz + 1}};
        for (int[] n : nb) { Chunk o = chunks.get(key(n[0], n[1])); if (o != null && !o.visDirty) { o.visDirty = true; dirty.add(o); } }
    }
    public int loadedCount() { return chunks.size(); }
    public int asyncPendingCount() { return asyncPending; }
    public void shutdownAsync() { asyncStop = true; synchronized (asyncLock) { asyncLock.notifyAll(); } }

    // ---------------------------------------------------------------- loading

    /** Loads chunks around the player, nearest first, a few per call. */
    public int ensureAround(double px, double pz, int radius, int budget) {
        int pcx = (int) Math.floor(px / CHUNK), pcz = (int) Math.floor(pz / CHUNK);
        int made = 0;
        for (int r = 0; r <= radius && made < budget; r++) {
            for (int dz = -r; dz <= r && made < budget; dz++) {
                for (int dx = -r; dx <= r && made < budget; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    long k = key(pcx + dx, pcz + dz);
                    if (chunks.containsKey(k)) continue;
                    chunk(pcx + dx, pcz + dz);
                    made++;
                }
            }
        }
        return made;
    }

    /** Drops chunks that are farther than keep chunks from the player. */
    public void evict(double px, double pz, int keep) {
        int pcx = (int) Math.floor(px / CHUNK), pcz = (int) Math.floor(pz / CHUNK);
        int limit = keep + 3;
        Iterator<Map.Entry<Long, Chunk>> it = chunks.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Chunk> e = it.next();
            Long k = e.getKey();
            Chunk c = e.getValue();
            if (Math.abs(c.cx - pcx) > limit || Math.abs(c.cz - pcz) > limit) {
                it.remove();
                dirty.remove(c);
                asyncQueued.remove(k);
                asyncDone.remove(k);
            }
        }
        Iterator<Long> pk = pending.keySet().iterator();
        while (pk.hasNext()) {
            long k = pk.next();
            int cx = (int) (k >> 32), cz = (int) k;
            if (Math.abs(cx - pcx) > limit || Math.abs(cz - pcz) > limit) pk.remove();
        }
    }

    /** Loaded chunks around a point, nearest first. */
    public List<Chunk> nearChunks(double px, double pz, double radiusBlocks) {
        near.clear();
        int pcx = (int) Math.floor(px / CHUNK), pcz = (int) Math.floor(pz / CHUNK);
        int r = (int) Math.ceil(radiusBlocks / CHUNK) + 1;
        double limit = radiusBlocks * radiusBlocks;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                Chunk c = chunks.get(key(pcx + dx, pcz + dz));
                if (c == null) continue;
                double mx = c.cx * CHUNK + CHUNK / 2.0 - px;
                double mz = c.cz * CHUNK + CHUNK / 2.0 - pz;
                if (mx * mx + mz * mz > limit + 400) continue;
                near.add(c);
            }
        }
        final double ox = px, oz = pz;
        near.sort((a, b) -> {
            double ax = a.cx * CHUNK + 8 - ox, az = a.cz * CHUNK + 8 - oz;
            double bx = b.cx * CHUNK + 8 - ox, bz = b.cz * CHUNK + 8 - oz;
            return Double.compare(ax * ax + az * az, bx * bx + bz * bz);
        });
        return near;
    }

    /** Rebuilds the list of visible blocks for a few changed chunks. */
    public void buildVis(int budget) {
        int done = 0;
        for (int i = 0; i < dirty.size() && done < budget; ) {
            Chunk c = dirty.get(i);
            if (!c.visDirty) {
                dirty.remove(i);
                continue;
            }
            rebuildVis(c);
            done++;
            dirty.remove(i);
        }
    }

    private void rebuildVis(Chunk c) {
        int count = 0;
        int baseX = c.cx * CHUNK, baseZ = c.cz * CHUNK;
        for (int y = 0; y < H; y++) {
            for (int lz = 0; lz < CHUNK; lz++) {
                for (int lx = 0; lx < CHUNK; lx++) {
                    int id = c.at(lx, y, lz);
                    if (id == Blocks.AIR) continue;
                    if (!exposed(baseX + lx, y, baseZ + lz, id)) continue;
                    if (count == c.vis.length) {
                        int[] bigger = new int[c.vis.length * 2];
                        System.arraycopy(c.vis, 0, bigger, 0, count);
                        c.vis = bigger;
                    }
                    c.vis[count++] = lx | (lz << 4) | (y << 8);
                }
            }
        }
        c.visCount = count;
        c.visDirty = false;
        c.meshVersion++;
    }

    private static final int[][] DIRS = {
        {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private boolean exposed(int x, int y, int z, int id) {
        for (int[] d : DIRS) {
            int ny = y + d[1];
            if (ny < 0) continue;
            if (ny >= H) return true;
            int nid = get(x + d[0], ny, z + d[2]);
            if (nid == Blocks.AIR) return true;
            if (id != Blocks.WATER && nid == Blocks.WATER) return true;
        }
        return false;
    }

    // ------------------------------------------------------------ generation

    private String getBiome(double temp, double moist) {
        if (temp > 0.8 && moist < 0.3) return "desert";
        if (temp > 0.7 && moist > 0.8) return "forest";
        if (temp < 0.4 && moist > 0.7) return "taiga";
        if (moist > 0.8) return "plains";
        if (temp > 0.75 && moist > 0.6) return "mountains";
        return "plains";
    }

    private Chunk generate(int cx, int cz) {
        Chunk c = new Chunk(cx, cz);
        Random rnd = new Random(seed * 31 + cx * 341873128712L + cz * 132897987541L);
        int baseX = cx * CHUNK, baseZ = cz * CHUNK;
        int[] heights = new int[CHUNK * CHUNK];
        String[] biomes = new String[CHUNK * CHUNK];

        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int wx = baseX + lx, wz = baseZ + lz;
                double temp = noise(wx / 280.0, wz / 280.0, seed + 11);
                double moist = noise(wx / 140.0, wz / 140.0, seed + 23);
                String biome = getBiome(temp, moist);
                biomes[lz * CHUNK + lx] = biome;
                double hill = noise(wx / 82.0, wz / 82.0, seed + 35);
                int baseHeight;
                double amp = 8;
                switch (biome) {
                    case "desert": baseHeight = 44; amp = 10; break;
                    case "forest": baseHeight = 50; amp = 12; break;
                    case "taiga": baseHeight = 52; amp = 15; break;
                    case "mountains": baseHeight = 55; amp = 20; break;
                    default: baseHeight = 48; break;
                }
                int h = baseHeight + (int) Math.round((temp - 0.5) * 6 + (moist - 0.5) * 8
                        + (hill - 0.5) * amp + (noise(wx / 28.0, wz / 28.0, seed + 47) - 0.5) * 5 + (noise(wx / 10.0, wz / 10.0, seed + 59) - 0.5) * 2);
                if (h < 8) h = 8;
                if (h > H - 30) h = H - 30;
                heights[lz * CHUNK + lx] = h;
                for (int y = 0; y <= h; y++) {
                    int id = Blocks.AIR;
                    boolean isBeach = h <= SEA + 2 && y >= h - 2;
                    switch (biome) {
                        case "desert":
                            if (y == 0) id = Blocks.BEDROCK;
                            else if (y < 3 && rnd.nextInt(4) != 0) id = Blocks.BEDROCK;
                            else if (y < h - 4) id = Blocks.STONE;
                            else if (y < h - 2) id = Blocks.SAND;
                            else id = Blocks.SAND;
                            break;
                        case "forest":
                            if (y == 0) id = Blocks.BEDROCK;
                            else if (y < 3 && rnd.nextInt(4) != 0) id = Blocks.BEDROCK;
                            else if (y < h - 6) id = Blocks.STONE;
                            else if (y < h - 4) id = Blocks.DIRT;
                            else id = Blocks.GRASS;
                            break;
                        case "taiga":
                            if (y == 0) id = Blocks.BEDROCK;
                            else if (y < 3 && rnd.nextInt(4) != 0) id = Blocks.BEDROCK;
                            else if (y < h - 6) id = Blocks.STONE;
                            else if (y < h - 4) id = Blocks.DIRT;
                            else id = Blocks.GRASS;
                            break;
                        case "mountains":
                            if (y == 0) id = Blocks.BEDROCK;
                            else if (y < 3 && rnd.nextInt(4) != 0) id = Blocks.BEDROCK;
                            else if (y < h - 6) id = Blocks.STONE;
                            else if (y < h - 4) id = Blocks.DIRT;
                            else id = Blocks.GRASS;
                            break;
                        default: // plains
                            if (y == 0) id = Blocks.BEDROCK;
                            else if (y < 3 && rnd.nextInt(4) != 0) id = Blocks.BEDROCK;
                            else if (y < h - 4) id = Blocks.STONE;
                            else if (y < h) id = Blocks.DIRT;
                            else id = Blocks.GRASS;
                    }
                    c.put(lx, y, lz, id);
                }
                for (int y = h + 1; y <= SEA; y++) c.put(lx, y, lz, Blocks.WATER);
                c.top[lz * CHUNK + lx] = Math.max(h, SEA);
            }
        }

        // Place biome-specific trees
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                String biome = biomes[lz * CHUNK + lx];
                int h = heights[lz * CHUNK + lx];
                if (biome == "forest" || biome == "taiga") {
                    if (h > SEA + 1 && h >= H - 24) {
                        int id = c.at(lx, h, lz);
                        if (id == Blocks.GRASS && hash(lx, lz, seed + 331) < 0.02) tree(c, lx, h + 1, lz, baseX, baseZ);
                    }
                } else if (biome == "desert") {
                    if (h > SEA + 1 && h >= H - 24) {
                        int id = c.at(lx, h, lz);
                        if (id == Blocks.SAND && hash(lx, lz, seed + 337) < 0.004) cactus(c, lx, h + 1, lz);
                    }
                }
            }
        }

        caves(c, baseX, baseZ);
        ores(c, rnd, baseX, baseZ);
        int village = villageHash(cx, cz);
        boolean madeVillage = false;
        if (village == 1 && flat(heights)) madeVillage = village(c, baseX, baseZ, heights);
        // Trees placed above
        trees(c, rnd, baseX, baseZ, village == 1 || madeVillage);
        computeTop(c);
        return c;
    }

    private static boolean flat(int[] heights) {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int h : heights) {
            if (h < min) min = h;
            if (h > max) max = h;
        }
        return max - min <= 4;
    }

    private void caves(Chunk c, int baseX, int baseZ) {
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int wx = baseX + lx, wz = baseZ + lz;
                int top = Math.min(c.top[lz * CHUNK + lx] - 4, SEA - 3);
                for (int y = 4; y < top; y++) {
                    if (c.at(lx, y, lz) != Blocks.STONE) continue;
                    double n1 = noise3(wx / 34.0, y / 20.0, wz / 34.0, seed + 71);
                    double n2 = noise3(wx / 30.0, y / 17.0, wz / 30.0, seed + 83);
                    if (Math.abs(n1 - 0.5) < 0.055 && Math.abs(n2 - 0.5) < 0.075) {
                        c.put(lx, y, lz, Blocks.AIR);
                    }
                }
            }
        }
    }

    private void ores(Chunk c, Random rnd, int baseX, int baseZ) {
        vein(c, rnd, Blocks.COAL, 40, 7, 6, 52, baseX, baseZ);
        vein(c, rnd, Blocks.IRON, 26, 5, 5, 46, baseX, baseZ);
        vein(c, rnd, Blocks.GOLD, 9, 4, 3, 32, baseX, baseZ);
        vein(c, rnd, Blocks.DIAMOND, 4, 3, 2, 18, baseX, baseZ);
        vein(c, rnd, Blocks.GRAVEL, 10, 6, 4, 54, baseX, baseZ);
    }

    private void vein(Chunk c, Random rnd, int block, int count, int size, int minY, int maxY,
                      int baseX, int baseZ) {
        for (int i = 0; i < count; i++) {
            int lx = rnd.nextInt(CHUNK), lz = rnd.nextInt(CHUNK);
            int cy = minY + rnd.nextInt(Math.max(1, maxY - minY));
            for (int j = 0; j < size; j++) {
                int x = lx + rnd.nextInt(3) - 1;
                int y = cy + rnd.nextInt(3) - 1;
                int z = lz + rnd.nextInt(3) - 1;
                if (x < 0 || z < 0 || x >= CHUNK || z >= CHUNK || y < 1 || y >= H - 1) continue;
                if (c.at(x, y, z) == Blocks.STONE) c.put(x, y, z, block);
            }
        }
    }

    /** 1 when a chunk holds a village. The spawn area stays open. */
    private int villageHash(int cx, int cz) {
        if (Math.abs(cx) <= 1 && Math.abs(cz) <= 1) return 0;
        return hash(cx, cz, seed + 911) < 0.035 ? 1 : 0;
    }

    private boolean village(Chunk c, int baseX, int baseZ, int[] heights) {
        int ground = heights[8 * CHUNK + 8];
        if (ground < SEA + 2) return false;
        // a small house: 7 x 5 planks, glass windows, brick roof
        int x0 = 4, z0 = 4, w = 7, d = 5;
        for (int lz = z0; lz < z0 + d; lz++) {
            for (int lx = x0; lx < x0 + w; lx++) {
                int h = heights[lz * CHUNK + lx];
                for (int y = h + 1; y <= h + 4; y++) c.put(lx, y, lz, Blocks.AIR);
                if (h < ground) {
                    for (int y = h + 1; y <= ground; y++) c.put(lx, y, lz, Blocks.DIRT);
                }
            }
        }
        for (int y = ground + 1; y <= ground + 3; y++) {
            for (int lz = z0; lz < z0 + d; lz++) {
                for (int lx = x0; lx < x0 + w; lx++) {
                    boolean edge = lx == x0 || lx == x0 + w - 1 || lz == z0 || lz == z0 + d - 1;
                    if (!edge) continue;
                    boolean corner = (lx == x0 || lx == x0 + w - 1) && (lz == z0 || lz == z0 + d - 1);
                    boolean window = !corner && y == ground + 2 && ((lx + lz) % 3 == 0);
                    int id = corner ? Blocks.LOG : window ? Blocks.GLASS : Blocks.PLANKS;
                    c.put(lx, y, lz, id);
                }
            }
        }
        for (int lz = z0 - 1; lz <= z0 + d; lz++) {
            for (int lx = x0 - 1; lx <= x0 + w; lx++) {
                c.put(lx, ground + 4, lz, Blocks.BRICK);
            }
        }
        c.put(x0 + 3, ground + 1, z0 + d - 1, Blocks.AIR);
        c.put(x0 + 3, ground + 2, z0 + d - 1, Blocks.AIR);
        // a road through the chunk
        for (int lx = 0; lx < CHUNK; lx++) {
            int h = heights[(8) * CHUNK + lx];
            for (int lz = 7; lz <= 8; lz++) {
                c.put(lx, h, lz, Blocks.GRAVEL);
                c.put(lx, h + 1, lz, Blocks.AIR);
            }
        }
        // a lit torch by the door
        c.put(x0 + 2, ground + 2, z0 + d - 1, Blocks.TORCH);
        return true;
    }

    private void trees(Chunk c, Random rnd, int baseX, int baseZ, boolean skip) {
        if (skip) return;
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int h = c.top[lz * CHUNK + lx];
                if (h <= SEA + 1 || h >= H - 24) continue;
                if (h + 8 >= H) continue;
                int id = c.at(lx, h, lz);
                int wx = baseX + lx, wz = baseZ + lz;
                double forest = noise(wx / 92.0, wz / 92.0, seed + 137);
                if (id == Blocks.GRASS) {
                    double p = forest > 0.58 ? 0.022 : 0.004;
                    if (hash(wx, wz, seed + 331) < p) tree(c, lx, h + 1, lz, wx, wz);
                } else if (id == Blocks.SAND && hash(wx, wz, seed + 337) < 0.004) {
                    cactus(c, lx, h + 1, lz);
                }
            }
        }
    }

    private void tree(Chunk c, int lx, int baseY, int lz, int wx, int wz) {
        int th = 4 + (int) (hash(wx, wz, seed + 401) * 3);
        for (int i = 0; i < th; i++) put(c, wx, baseY + i, wz, Blocks.LOG);
        int top = baseY + th - 1;
        for (int dy = -2; dy <= 1; dy++) {
            int rad = dy <= -1 ? 2 : 1;
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx == 0 && dz == 0 && dy <= 0) continue;
                    if (dy >= 0 && Math.abs(dx) == rad && Math.abs(dz) == rad) continue;
                    put(c, wx + dx, top + dy, wz + dz, Blocks.LEAVES);
                }
            }
        }
    }

    private void cactus(Chunk c, int lx, int baseY, int lz) {
        int th = 2 + (int) (hash(lx, lz, seed + 419) * 3);
        for (int i = 0; i < th; i++) c.put(lx, baseY + i, lz, Blocks.CACTUS);
    }

    /** Writes a block, or keeps it for the neighbour chunk that is not loaded yet. */
    private void put(Chunk c, int wx, int wy, int wz, int id) {
        if (wy < 0 || wy >= H) return;
        int cx = wx >> 4, cz = wz >> 4;
        if (cx == c.cx && cz == c.cz) {
            c.put(wx & 15, wy, wz & 15, id);
        } else if (blocksOverwrite(wx, wy, wz)) {
            synchronized (pending) {
                List<int[]> list = pending.get(key(cx, cz));
                if (list == null) {
                    list = new ArrayList<>();
                    pending.put(key(cx, cz), list);
                }
                if (list.size() < 6000) list.add(new int[]{wx, wy, wz, id});
            }
        }
    }

    /** Leaves only fill air in a chunk that does not exist yet. */
    private boolean blocksOverwrite(int x, int y, int z) {
        Chunk c = chunks.get(key(x >> 4, z >> 4));
        return c == null || c.at(x & 15, y, z & 15) == Blocks.AIR;
    }

    // ---------------------------------------------------------------- noise

    private static double hash(int x, int z, long s) {
        long h = x * 374761393L + z * 668265263L + s * 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777215.0;
    }

    private static double hash3(int x, int y, int z, long s) {
        long h = x * 374761393L + y * 668265263L + z * 1274126177L + s * 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777215.0;
    }

    public static double noise(double x, double z, long s) {
        int xi = (int) Math.floor(x), zi = (int) Math.floor(z);
        double fx = x - xi, fz = z - zi;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        double a = hash(xi, zi, s), b = hash(xi + 1, zi, s);
        double c = hash(xi, zi + 1, s), d = hash(xi + 1, zi + 1, s);
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
    }

    public static double noise3(double x, double y, double z, long s) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
        double fx = x - xi, fy = y - yi, fz = z - zi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        double c000 = hash3(xi, yi, zi, s), c100 = hash3(xi + 1, yi, zi, s);
        double c010 = hash3(xi, yi + 1, zi, s), c110 = hash3(xi + 1, yi + 1, zi, s);
        double c001 = hash3(xi, yi, zi + 1, s), c101 = hash3(xi + 1, yi, zi + 1, s);
        double c011 = hash3(xi, yi + 1, zi + 1, s), c111 = hash3(xi + 1, yi + 1, zi + 1, s);
        double x00 = c000 * (1 - fx) + c100 * fx;
        double x10 = c010 * (1 - fx) + c110 * fx;
        double x01 = c001 * (1 - fx) + c101 * fx;
        double x11 = c011 * (1 - fx) + c111 * fx;
        double y0 = x00 * (1 - fy) + x10 * fy;
        double y1 = x01 * (1 - fy) + x11 * fy;
        return y0 * (1 - fz) + y1 * fz;
    }
}
