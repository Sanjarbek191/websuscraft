package com.websus.websuscraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * An endless block world built from 16 x 128 x 16 chunks. A chunk is made the
 * first time it comes near the player and is dropped again when the player
 * walks far away. Nothing is saved on disk; the seed makes the world repeat.
 *
 * The land shape is a pure function of the world seed and the world position
 * ({@link #heightAt}, {@link #biomeAt}), so two neighbouring chunks always
 * agree on their shared border: no seam, no hole. Trees that cross a border
 * are written into the neighbour through {@link #put}.
 */
public final class World {
    public static final int H = 128, SEA = 62, CHUNK = 16;

    // ------------------------------------------------------------- biomes
    public static final int BIOME_COUNT = 12;
    public static final int PLAINS = 0, FOREST = 1, BIRCH = 2, DARK_FOREST = 3, DESERT = 4,
            SAVANNA = 5, JUNGLE = 6, TAIGA = 7, SNOWY = 8, MOUNTAINS = 9, SWAMP = 10, OCEAN = 11;

    /** Biome names: Uzbek (Latin), Uzbek (Cyrillic), Russian, English. */
    public static final String[][] BIOME_NAMES = {
        {"Tekislik", "O'rmon", "Qayin o'rmoni", "Qorong'i o'rmon", "Cho'l", "Savanna",
            "Jungla", "Tayga", "Qorli tekislik", "Tog'lar", "Botqoq", "Okean"},
        {"Текислик", "Ўрмон", "Қайин ўрмони", "Қоронғи ўрмон", "Чўл", "Саванна",
            "Жунгла", "Тайга", "Қорли текислик", "Тоғлар", "Ботқоқ", "Океан"},
        {"Равнина", "Лес", "Берёзовый лес", "Тёмный лес", "Пустыня", "Саванна",
            "Джунгли", "Тайга", "Снежная равнина", "Горы", "Болото", "Океан"},
        {"Plains", "Forest", "Birch forest", "Dark forest", "Desert", "Savanna",
            "Jungle", "Taiga", "Snowy plains", "Mountains", "Swamp", "Ocean"}
    };

    /** Fog colour of every biome (0xRRGGBB). */
    public static final int[] BIOME_FOG = {
        0xC8DFF6, 0xB6D2E8, 0xC4DCEC, 0x9FB2BE, 0xE8D8B0, 0xE0DAB8,
        0xB8DCC0, 0xAEC6D8, 0xE4EEF6, 0xD8E2EE, 0xB8C8B0, 0xA8C6E4
    };
    /** Water colour seen from under water (0xRRGGBB). */
    public static final int[] BIOME_WATER = {
        0x123050, 0x123050, 0x123050, 0x102A38, 0x1A4A6A, 0x1A4A6A,
        0x123A3A, 0x123050, 0x1A3A5A, 0x1A3A5A, 0x203A28, 0x0E2A48
    };
    /** Grass and leaf tint of every biome (0xRRGGBB). */
    public static final int[] BIOME_GRASS = {
        0x6FA84C, 0x5E9C42, 0x7FB055, 0x466E36, 0xA8A050, 0xA8A050,
        0x3E9A3A, 0x4E7A48, 0xB8C8C0, 0x6E9A50, 0x4E6E44, 0x6FA84C
    };

    public final long seed;

    private final Map<Long, Chunk> chunks = new ConcurrentHashMap<>();
    /** Blocks the player changed, per chunk: key = (y << 8) | (z << 4) | x. */
    public final Map<Long, Map<Integer, Integer>> edits = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<Long, List<int[]>> pending = new ConcurrentHashMap<>();
    private final List<Chunk> dirty = new ArrayList<>();
    private final List<Chunk> near = new ArrayList<>();
    private final Object asyncLock = new Object();
    private final ConcurrentLinkedDeque<Long> asyncQueue = new ConcurrentLinkedDeque<>();
    private final Set<Long> asyncQueued = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
    private final ConcurrentHashMap<Long, Chunk> asyncDone = new ConcurrentHashMap<>();
    /** Blocks written into a chunk that was already loaded (tree borders). Applied on the main thread. */
    private final ConcurrentLinkedDeque<int[]> latePuts = new ConcurrentLinkedDeque<>();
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
        List<int[]> add;
        synchronized (pending) { add = pending.remove(k); }
        if (add != null) {
            for (int[] e : add) {
                int lx = e[0] & 15, lz = e[2] & 15;
                if (e[1] >= 0 && e[1] < H) c.put(lx, e[1], lz, e[3]);
            }
            computeTop(c);
        }
        if (applyEdits(c)) computeTop(c);
        chunks.put(k, c);
        cached = c;
        dirty.add(c);
        // A new chunk can hide border faces of its neighbours: mark them dirty
        // so their meshes are rebuilt without the now-covered faces.
        int[][] nb = {{cx - 1, cz}, {cx + 1, cz}, {cx, cz - 1}, {cx, cz + 1}};
        for (int[] n : nb) {
            Chunk o = chunks.get(key(n[0], n[1]));
            if (o != null && !o.visDirty) { o.visDirty = true; dirty.add(o); }
        }
        return c;
    }

    private volatile Chunk cached;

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
        recordEdit(x, y, z, id);
        c.visDirty = true;
        if (!dirty.contains(c)) dirty.add(c);
        refreshTop(c, lx, lz);
        markDirty(x - 1, z);
        markDirty(x + 1, z);
        markDirty(x, z - 1);
        markDirty(x, z + 1);
    }

    /** Remembers one changed block for the save file. */
    private void recordEdit(int x, int y, int z, int id) {
        if (y < 0 || y >= H) return;
        Long k = key(x >> 4, z >> 4);
        Map<Integer, Integer> m = edits.get(k);
        if (m == null) {
            m = new java.util.concurrent.ConcurrentHashMap<>();
            edits.put(k, m);
        }
        m.put((y << 8) | ((z & 15) << 4) | (x & 15), id);
    }

    /** Adds a saved change without touching a loaded chunk. */
    public void addEdit(int x, int y, int z, int id) {
        recordEdit(x, y, z, id);
        Chunk c = chunks.get(key(x >> 4, z >> 4));
        if (c != null) {
            c.put(x & 15, y, z & 15, id);
            c.visDirty = true;
            if (!dirty.contains(c)) dirty.add(c);
            refreshTop(c, x & 15, z & 15);
        }
    }

    /** Writes the saved changes of one chunk into it. True when any apply. */
    private boolean applyEdits(Chunk c) {
        Map<Integer, Integer> m = edits.get(key(c.cx, c.cz));
        if (m == null || m.isEmpty()) return false;
        for (Map.Entry<Integer, Integer> e : m.entrySet()) {
            int idx = e.getKey();
            int lx = idx & 15, lz = (idx >> 4) & 15, y = idx >> 8;
            if (y < 0 || y >= H) continue;
            c.put(lx, y, lz, e.getValue());
        }
        return true;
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
            if (add != null) {
                for (int[] e : add) {
                    int lx = e[0] & 15, lz = e[2] & 15;
                    if (e[1] >= 0 && e[1] < H) c.put(lx, e[1], lz, e[3]);
                }
                computeTop(c);
            }
            // Keep the finished queue small: the main thread installs it fast.
            while (!asyncStop && asyncDone.size() > 512) {
                try { Thread.sleep(5); } catch (InterruptedException e) { return; }
            }
            if (asyncStop) return;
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
                synchronized (asyncLock) { if (asyncPending > 0) asyncPending--; }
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
            asyncQueue.addLast(k);
            synchronized (asyncLock) { asyncPending++; }
        }
        synchronized (asyncLock) { asyncLock.notifyAll(); }
    }
    private void install(Chunk c) {
        long k = key(c.cx, c.cz);
        if (chunks.containsKey(k)) return;
        if (applyEdits(c)) computeTop(c);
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
                if (cached == c) cached = null;
                if (asyncQueued.remove(k)) {
                    synchronized (asyncLock) { if (asyncPending > 0) asyncPending--; }
                }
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

    /**
     * Applies blocks that a tree wrote across a chunk border after the
     * neighbour was already loaded. Runs on the main thread so the chunk data
     * and the dirty list are never changed from the world generation thread.
     */
    private void applyLatePuts() {
        int[] e;
        while ((e = latePuts.poll()) != null) {
            int wx = e[0], wy = e[1], wz = e[2], id = e[3];
            if (wy < 0 || wy >= H) continue;
            long k = key(wx >> 4, wz >> 4);
            Chunk o = chunks.get(k);
            if (o == null) {
                // The neighbour is not loaded yet: keep the block for its generation.
                synchronized (pending) {
                    List<int[]> list = pending.get(k);
                    if (list == null) {
                        list = new ArrayList<>();
                        pending.put(k, list);
                    }
                    if (list.size() < 6000) list.add(e);
                }
                continue;
            }
            int lx = wx & 15, lz = wz & 15;
            if (o.at(lx, wy, lz) != Blocks.AIR) continue;
            o.put(lx, wy, lz, id);
            o.visDirty = true;
            refreshTop(o, lx, lz);
            if (!dirty.contains(o)) dirty.add(o);
        }
    }

    /** Rebuilds the list of visible blocks for a few changed chunks. */
    public void buildVis(int budget) {
        applyLatePuts();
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

    // ------------------------------------------------------------ climates

    /** Smooth blend of a noise value between two edges. */
    private static double smooth(double a, double b, double v) {
        if (v <= a) return 0;
        if (v >= b) return 1;
        double t = (v - a) / (b - a);
        return t * t * (3 - 2 * t);
    }

    private double fbm(double x, double z, long s, int oct) {
        double sum = 0, amp = 0.5, norm = 0;
        for (int i = 0; i < oct; i++) {
            sum += noise(x, z, s + i * 131) * amp;
            norm += amp;
            x *= 2.01; z *= 2.03; amp *= 0.5;
        }
        return sum / norm;
    }

    /** Adds contrast so the noise really covers the whole 0..1 range. */
    private static double spread(double v, double strength) {
        double t = (v - 0.5) * strength + 0.5;
        return t < 0 ? 0 : t > 1 ? 1 : t;
    }

    /** 0..1 heat. Large areas of the same heat. */
    public double tempAt(int x, int z) {
        return spread(fbm(x / 420.0, z / 420.0, seed + 11, 2), 2.1);
    }

    /** 0..1 wetness. */
    public double moistAt(int x, int z) {
        return spread(fbm(x / 260.0, z / 260.0, seed + 23, 2), 2.1);
    }

    /** 0..1 continent: 0 is deep ocean, 1 is inland. */
    public double contAt(int x, int z) {
        return spread(fbm(x / 620.0, z / 620.0, seed + 37, 2), 1.9);
    }

    /** 0..1 mountain mask. */
    private double mountainAt(int x, int z) {
        return smooth(0.55, 0.80, spread(fbm(x / 300.0, z / 300.0, seed + 53, 2), 1.7));
    }

    /** Height of the ground in this column. Pure function: no chunk state. */
    public int heightAt(int wx, int wz) {
        return heightAtCalc(wx, wz, tempAt(wx, wz), moistAt(wx, wz), contAt(wx, wz), mountainAt(wx, wz));
    }

    /** Height from the climate values already computed for this column. */
    private int heightAtCalc(int wx, int wz, double t, double m, double cont, double mt) {
        double hill = fbm(wx / 110.0, wz / 72.0, seed + 35, 2);
        double detail = fbm(wx / 24.0, wz / 24.0, seed + 47, 2);
        // Land sits above the sea; low wet areas and river beds go below it.
        double base = 69 + (t - 0.5) * 8 + (m - 0.5) * 5;
        double amp = 6 + (1 - m) * 7 + t * 4;
        double h = base + (hill - 0.5) * amp * 2 + (detail - 0.5) * 3;

        // Mountains: a ridge noise gives long sharp chains with snowy peaks.
        if (mt > 0) {
            double ridge = 1.0 - Math.abs(fbm(wx / 180.0, wz / 180.0, seed + 61, 2) * 2 - 1);
            h += mt * (16 + ridge * 58);
        }

        // Ocean shelf: land height fades into the sea floor.
        double inland = smooth(0.28, 0.41, cont);
        double oceanFloor = SEA - 11 - hill * 11;
        h = oceanFloor + (h - oceanFloor) * inland;

        // Rivers: a narrow band of the noise is cut down below sea level, so
        // the water connects to the sea instead of stopping in the land.
        double river = Math.abs(fbm(wx / 330.0, wz / 330.0, seed + 71, 1) - 0.5);
        double riverW = 0.016 + 0.012 * inland;
        if (river < riverW) {
            double k = river / riverW;
            double bed = SEA - 6 + k * 7;
            if (h > bed) h = bed;
        }
        int y = (int) Math.round(h);
        if (y < 6) y = 6;
        if (y > H - 26) y = H - 26;
        return y;
    }

    /** Which biome covers this column. */
    public int biomeAt(int wx, int wz) {
        double t = tempAt(wx, wz), m = moistAt(wx, wz), cont = contAt(wx, wz), mt = mountainAt(wx, wz);
        int h = heightAtCalc(wx, wz, t, m, cont, mt);
        return biomeAtCalc(wx, wz, h, t, m, cont, mt);
    }

    /** Biome from the height and climate values already computed for this column. */
    private int biomeAtCalc(int wx, int wz, int h, double t, double m, double cont, double mt) {
        if (h < SEA - 2 && cont < 0.47) return OCEAN;
        if (mt > 0.55 && h > 76) return MOUNTAINS;
        if (t < 0.24) return SNOWY;
        if (t < 0.40 && m > 0.40) return TAIGA;
        if (t > 0.76 && m < 0.34) return DESERT;
        if (t > 0.66 && m < 0.52) return SAVANNA;
        if (t > 0.70 && m > 0.66) return JUNGLE;
        if (m > 0.74 && h <= SEA + 5 && t > 0.35) return SWAMP;
        if (m > 0.62) return t < 0.58 ? DARK_FOREST : FOREST;
        if (m > 0.42 && t < 0.62) return BIRCH;
        if (m > 0.46) return FOREST;
        return PLAINS;
    }

    /**
     * Finds a standable column near (wx, wz): ground at the terrain height
     * with no tree or plant above it. Returns {x, groundY, z}.
     */
    public int[] findSpawn(int wx, int wz) {
        for (int r = 0; r <= 16; r++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = wx + dx, z = wz + dz;
                    int h = heightAt(x, z);
                    if (h <= SEA + 1 || h >= H - 24) continue;
                    if (topSolid(x, z) != h) continue;
                    return new int[]{x, h, z};
                }
            }
        }
        return new int[]{wx, Math.max(SEA + 1, heightAt(wx, wz)), wz};
    }

    /** Fog colour of the biome at a block position. */
    public int fogAt(int x, int z) {
        return BIOME_FOG[biomeAt(x, z)];
    }

    /** Water colour of the biome at a block position. */
    public int waterAt(int x, int z) {
        return BIOME_WATER[biomeAt(x, z)];
    }

    // ------------------------------------------------------------ generation

    private int surfaceFor(int biome, int h, int y) {
        if (h <= SEA + 2 && h >= SEA - 4) return Blocks.SAND;    // beach
        switch (biome) {
            case DESERT:
                return Blocks.SAND;
            case SNOWY:
                return Blocks.SNOW;
            case MOUNTAINS:
                if (y > 92) return Blocks.SNOW;
                return y >= h ? Blocks.STONE : Blocks.GRASS;
            case SAVANNA:
                return Blocks.GRASS_SAVANNA;
            case JUNGLE:
                return Blocks.GRASS_JUNGLE;
            case OCEAN:
                return h < SEA - 12 ? Blocks.GRAVEL : Blocks.SAND;
            case SWAMP:
                return h <= SEA + 2 ? Blocks.DIRT : Blocks.GRASS;
            default:
                return Blocks.GRASS;
        }
    }

    private Chunk generate(int cx, int cz) {
        Chunk c = new Chunk(cx, cz);
        Random rnd = new Random(seed * 31 + cx * 341873128712L + cz * 132897987541L);
        int baseX = cx * CHUNK, baseZ = cz * CHUNK;
        int[] heights = new int[CHUNK * CHUNK];
        int[] biomes = new int[CHUNK * CHUNK];

        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int wx = baseX + lx, wz = baseZ + lz;
                int i = lz * CHUNK + lx;
                double t = tempAt(wx, wz), m = moistAt(wx, wz);
                double cont = contAt(wx, wz), mt = mountainAt(wx, wz);
                int h = heightAtCalc(wx, wz, t, m, cont, mt);
                int biome = biomeAtCalc(wx, wz, h, t, m, cont, mt);
                heights[i] = h;
                biomes[i] = biome;
                int soil = 3 + (int) (hash(wx, wz, seed + 3) * 2);
                for (int y = 0; y <= h; y++) {
                    int id;
                    if (y == 0) {
                        id = Blocks.BEDROCK;
                    } else if (y < 3 && hash3(wx, y, wz, seed + 5) < 0.75) {
                        id = Blocks.BEDROCK;
                    } else if (y >= h) {
                        id = surfaceFor(biome, h, y);
                        if (id == Blocks.SAND && biome == DESERT
                                && hash(wx, wz, seed + 9) > 0.62) id = Blocks.RED_SAND;
                    } else if (y >= h - soil) {
                        int s = surfaceFor(biome, h, y);
                        id = s == Blocks.SAND || s == Blocks.SNOW || s == Blocks.RED_SAND ? s : Blocks.DIRT;
                        if (biome == SWAMP && hash3(wx, y, wz, seed + 13) < 0.35) id = Blocks.CLAY;
                    } else {
                        id = Blocks.STONE;
                    }
                    c.put(lx, y, lz, id);
                }
                for (int y = h + 1; y <= SEA; y++) c.put(lx, y, lz, Blocks.WATER);
                // Cold biomes freeze the top of the water.
                if (biome == SNOWY && h < SEA) c.put(lx, SEA, lz, Blocks.ICE);
                c.top[i] = Math.max(h, SEA);
            }
        }

        caves(c, baseX, baseZ, heights);
        ores(c, rnd, baseX, baseZ);
        stoneVariants(c, biomes, baseX, baseZ);
        decorate(c, heights, biomes, baseX, baseZ);
        computeTop(c);
        return c;
    }

    private void caves(Chunk c, int baseX, int baseZ, int[] heights) {
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int wx = baseX + lx, wz = baseZ + lz;
                int h = heights[lz * CHUNK + lx];
                // Keep 6 blocks of rock under the sea floor: caves never leak water.
                int top = Math.min(h - 6, SEA - 5);
                // Two noise fields of a worm cave are enough; sampling every
                // second block halves the cost and keeps caves connected.
                for (int y = 4; y < top; y += 2) {
                    if (c.at(lx, y, lz) != Blocks.STONE) continue;
                    double n1 = noise3(wx / 42.0, y / 28.0, wz / 42.0, seed + 83);
                    double n2 = noise3(wx / 36.0, y / 24.0, wz / 36.0, seed + 97);
                    double worm = Math.abs(n1 - 0.5) + Math.abs(n2 - 0.5);
                    boolean carve = worm < 0.055;
                    if (!carve && y < 28) {
                        // Deep, wide caverns.
                        carve = noise3(wx / 64.0, y / 34.0, wz / 64.0, seed + 113) > 0.745;
                    }
                    if (carve) {
                        c.put(lx, y, lz, Blocks.AIR);
                        if (y + 1 < top) c.put(lx, y + 1, lz, Blocks.AIR);
                    }
                }
            }
        }
    }

    private void ores(Chunk c, Random rnd, int baseX, int baseZ) {
        // Deeper ores are rarer and their bands do not overlap much.
        vein(c, rnd, Blocks.COAL, 16, 8, 8, 62);
        vein(c, rnd, Blocks.COPPER, 10, 6, 6, 50);
        vein(c, rnd, Blocks.IRON, 12, 5, 5, 44);
        vein(c, rnd, Blocks.GOLD, 5, 4, 3, 28);
        vein(c, rnd, Blocks.DIAMOND, 3, 3, 2, 15);
        vein(c, rnd, Blocks.EMERALD, 3, 2, 6, 34);
        vein(c, rnd, Blocks.REDSTONE, 7, 5, 4, 22);
        vein(c, rnd, Blocks.LAPIS, 4, 4, 5, 28);
        vein(c, rnd, Blocks.GRAVEL, 7, 7, 6, 56);
    }

    /**
     * Stony ground is not one grey rock: granite, diorite, andesite and chalk
     * sit in the upper layers, basalt and limestone deep down and under the sea.
     */
    private void stoneVariants(Chunk c, int[] biomes, int baseX, int baseZ) {
        for (int cz = 0; cz < CHUNK; cz += 4) {
            for (int cx = 0; cx < CHUNK; cx += 4) {
                int wx = baseX + cx, wz = baseZ + cz;
                int biome = biomes[cz * CHUNK + cx];
                // Two smooth noise fields: a rock kind covers a wide patch of
                // land, not single blocks, so the stone never looks checked.
                double rock = noise(wx / 90.0, wz / 72.0, seed + 211);
                for (int y = 0; y < H; y += 4) {
                    double deep = hash3(wx >> 2, y >> 2, wz >> 2, seed + 213);
                    int v = Blocks.STONE;
                    if (rock < 0.15) v = Blocks.GRANITE;
                    else if (rock < 0.27) v = Blocks.DIORITE;
                    else if (rock < 0.40) v = Blocks.ANDESITE;
                    if (y < 24) {
                        v = deep < 0.30 ? Blocks.BASALT : deep < 0.48 ? Blocks.LIMESTONE : Blocks.STONE;
                    } else if (y < 54 && deep > 0.86) {
                        v = Blocks.LIMESTONE;
                    } else if (y < 44 && deep > 0.94) {
                        v = Blocks.CHALK;
                    }
                    if (biome == OCEAN && y < SEA - 8 && deep < 0.34) v = Blocks.LIMESTONE;
                    if (v == Blocks.STONE) continue;
                    for (int yy = y; yy < y + 4 && yy < H; yy++) {
                        for (int zz = cz; zz < cz + 4; zz++) {
                            for (int xx = cx; xx < cx + 4; xx++) {
                                if (c.at(xx, yy, zz) == Blocks.STONE) c.put(xx, yy, zz, v);
                            }
                        }
                    }
                }
            }
        }
    }

    private void vein(Chunk c, Random rnd, int block, int count, int size, int minY, int maxY) {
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

    private void decorate(Chunk c, int[] heights, int[] biomes, int baseX, int baseZ) {
        for (int lz = 0; lz < CHUNK; lz++) {
            for (int lx = 0; lx < CHUNK; lx++) {
                int i = lz * CHUNK + lx;
                int h = heights[i];
                int biome = biomes[i];
                if (h <= SEA || h >= H - 30) continue;
                int wx = baseX + lx, wz = baseZ + lz;
                int ground = c.at(lx, h, lz);
                double r = hash(wx, wz, seed + 331);
                switch (biome) {
                    case FOREST:
                        if (r < 0.030 && isGrass(ground)) oak(c, wx, h + 1, wz, 4, 6, false);
                        break;
                    case BIRCH:
                        if (r < 0.022 && isGrass(ground)) birch(c, wx, h + 1, wz);
                        break;
                    case DARK_FOREST:
                        if (r < 0.026 && isGrass(ground)) oak(c, wx, h + 1, wz, 5, 7, true);
                        break;
                    case JUNGLE:
                        if (r < 0.035 && isGrass(ground)) jungle(c, wx, h + 1, wz);
                        break;
                    case TAIGA:
                        if (r < 0.030 && isGrass(ground)) spruce(c, wx, h + 1, wz);
                        break;
                    case SNOWY:
                        if (r < 0.009) spruce(c, wx, h + 1, wz);
                        break;
                    case SWAMP:
                        if (r < 0.014) swampTree(c, wx, h + 1, wz);
                        break;
                    case SAVANNA:
                        if (r < 0.014 && isGrass(ground)) acacia(c, wx, h + 1, wz);
                        break;
                    case DESERT:
                        if (r < 0.006 && ground == Blocks.SAND) cactus(c, lx, h + 1, lz, wx, wz);
                        break;
                    case PLAINS:
                        if (r < 0.004 && isGrass(ground)) oak(c, wx, h + 1, wz, 4, 5, false);
                        break;
                    case MOUNTAINS:
                        if (r < 0.004 && ground == Blocks.GRASS) oak(c, wx, h + 1, wz, 4, 5, false);
                        break;
                    default:
                        break;
                }
                // Short grass: a low plant, not a block you bump into.
                if (isGrass(ground) && hash(wx, wz, seed + 907) < 0.06) {
                    put(c, wx, h + 1, wz, Blocks.GRASS_TUFT);
                }
            }
        }
    }

    private static boolean isGrass(int id) {
        return id == Blocks.GRASS || id == Blocks.GRASS_JUNGLE || id == Blocks.GRASS_SAVANNA;
    }

    /** Round oak or dark oak crown. */
    private void oak(Chunk c, int wx, int wy, int wz, int minH, int maxH, boolean dark) {
        int th = minH + (int) (hash(wx, wz, seed + 401) * (maxH - minH + 1));
        int log = Blocks.LOG;
        int leaf = Blocks.LEAVES;
        for (int i = 0; i < th; i++) put(c, wx, wy + i, wz, log);
        int top = wy + th - 1;
        int wide = dark ? 3 : 2;
        for (int dy = -wide; dy <= 1; dy++) {
            int rad = dy <= -wide + 1 ? wide : 1;
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx == 0 && dz == 0 && dy <= 0) continue;
                    if (dy >= 0 && Math.abs(dx) == rad && Math.abs(dz) == rad) continue;
                    if (dark && dy == 1 && Math.abs(dx) + Math.abs(dz) > 1) continue;
                    put(c, wx + dx, top + dy, wz + dz, leaf);
                }
            }
        }
    }

    private void birch(Chunk c, int wx, int wy, int wz) {
        int th = 5 + (int) (hash(wx, wz, seed + 409) * 3);
        for (int i = 0; i < th; i++) put(c, wx, wy + i, wz, Blocks.BIRCH_LOG);
        int top = wy + th - 1;
        for (int dy = -2; dy <= 1; dy++) {
            int rad = dy <= -1 ? 2 : 1;
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx == 0 && dz == 0 && dy <= 0) continue;
                    put(c, wx + dx, top + dy, wz + dz, Blocks.BIRCH_LEAVES);
                }
            }
        }
    }

    /** Tall cone-shaped spruce, the taiga and snowy tree. */
    private void spruce(Chunk c, int wx, int wy, int wz) {
        int th = 7 + (int) (hash(wx, wz, seed + 419) * 4);
        for (int i = 0; i < th; i++) put(c, wx, wy + i, wz, Blocks.SPRUCE_LOG);
        for (int i = 2; i < th; i++) {
            int rad = i % 3 == 0 ? 2 : 1;
            if (i > th - 3) rad = 0;
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx == 0 && dz == 0) continue;
                    put(c, wx + dx, wy + i, wz + dz, Blocks.SPRUCE_LEAVES);
                }
            }
        }
        put(c, wx, wy + th, wz, Blocks.SPRUCE_LEAVES);
    }

    /** Very tall jungle tree with a wide crown. */
    private void jungle(Chunk c, int wx, int wy, int wz) {
        int th = 9 + (int) (hash(wx, wz, seed + 431) * 4);
        for (int i = 0; i < th; i++) put(c, wx, wy + i, wz, Blocks.JUNGLE_LOG);
        int top = wy + th - 1;
        for (int dy = -2; dy <= 1; dy++) {
            int rad = dy <= -1 ? 3 : 2;
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (dx * dx + dz * dz > rad * rad + 1) continue;
                    if (dx == 0 && dz == 0 && dy <= 0) continue;
                    put(c, wx + dx, top + dy, wz + dz, Blocks.JUNGLE_LEAVES);
                }
            }
        }
        put(c, wx + 1, top + 2, wz, Blocks.JUNGLE_LEAVES);
        put(c, wx, top + 2, wz + 1, Blocks.JUNGLE_LEAVES);
        // Liana hangs from the crown edge.
        liana(c, wx + 4, top - 1, wz);
        liana(c, wx - 3, top - 1, wz + 4);
    }

    /** A hanging liana strand under a jungle crown. */
    private void liana(Chunk c, int wx, int top, int wz) {
        int len = 2 + (int) (hash(wx, wz, seed + 463) * 4);
        for (int i = 1; i <= len; i++) put(c, wx, top - i, wz, Blocks.LIANA);
    }

    /** Acacia: short trunk, flat wide crown. */
    private void acacia(Chunk c, int wx, int wy, int wz) {
        int th = 3 + (int) (hash(wx, wz, seed + 443) * 2);
        put(c, wx, wy, wz, Blocks.ACACIA_LOG);
        put(c, wx + 1, wy + 1, wz, Blocks.ACACIA_LOG);
        put(c, wx + 1, wy + 2, wz, Blocks.ACACIA_LOG);
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -1; dx <= 3; dx++) {
                if (Math.abs(dx - 1) + Math.abs(dz) > 2) continue;
                put(c, wx + dx, wy + th, wz + dz, Blocks.ACACIA_LEAVES);
                if (Math.abs(dx - 1) + Math.abs(dz) < 2) put(c, wx + dx, wy + th + 1, wz + dz, Blocks.ACACIA_LEAVES);
            }
        }
    }

    /** Low swamp tree with a wide flat crown. */
    private void swampTree(Chunk c, int wx, int wy, int wz) {
        int th = 3 + (int) (hash(wx, wz, seed + 457) * 2);
        for (int i = 0; i < th; i++) put(c, wx, wy + i, wz, Blocks.LOG);
        int top = wy + th - 1;
        for (int dz = -3; dz <= 3; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                if (dx * dx + dz * dz > 10) continue;
                put(c, wx + dx, top, wz + dz, Blocks.LEAVES);
                if (Math.abs(dx) + Math.abs(dz) < 3) put(c, wx + dx, top + 1, wz + dz, Blocks.LEAVES);
            }
        }
    }

    private void cactus(Chunk c, int lx, int baseY, int lz, int wx, int wz) {
        int th = 2 + (int) (hash(wx, wz, seed + 419) * 3);
        for (int i = 0; i < th; i++) c.put(lx, baseY + i, lz, Blocks.CACTUS);
    }

    /**
     * Writes a block. A block that belongs to another chunk goes into that
     * chunk when it is loaded, or waits in {@code pending} for it.
     */
    private void put(Chunk c, int wx, int wy, int wz, int id) {
        if (wy < 0 || wy >= H) return;
        int cx = wx >> 4, cz = wz >> 4;
        if (cx == c.cx && cz == c.cz) {
            if (c.at(wx & 15, wy, wz & 15) == Blocks.AIR) c.put(wx & 15, wy, wz & 15, id);
            return;
        }
        long k = key(cx, cz);
        Chunk other = chunks.get(k);
                if (other != null) {
            // The neighbour is loaded: apply on the main thread (see buildVis).
            latePuts.add(new int[]{wx, wy, wz, id});
            return;
        }
        synchronized (pending) {
            List<int[]> list = pending.get(k);
            if (list == null) {
                list = new ArrayList<>();
                pending.put(k, list);
            }
            if (list.size() < 6000) list.add(new int[]{wx, wy, wz, id});
        }
    }

    // ---------------------------------------------------------------- noise

    static double hash(int x, int z, long s) {
        long h = x * 374761393L + z * 668265263L + s * 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777215.0;
    }

    static double hash3(int x, int y, int z, long s) {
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
