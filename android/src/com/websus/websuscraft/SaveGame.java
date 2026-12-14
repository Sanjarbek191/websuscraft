package com.websus.websuscraft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Saves one world to disk: {@code saves/<name>/level.json} holds the small
 * numbers (seed, mode, player, inventory, time) and {@code chunks/<cx>_<cz>.dat}
 * holds only the blocks the player changed, gzipped as "x y z id" lines.
 *
 * Every file is written to a ".tmp" file first and then moved over the old
 * one, so a crash in the middle of a save never leaves a half-written world.
 * The class uses only java.io and java.util.zip, so Android can use it too.
 */
public final class SaveGame {
    /** Format number of level.json. */
    public static final int FORMAT = 1;

    /** Android sets this to its own private folder. Desktop uses APPDATA. */
    public static File root;

    private SaveGame() {}

    /** %APPDATA%\WebsusCraft on Windows, ~/.websuscraft on other systems. */
    public static File root() {
        if (root != null) return root;
        String appData = System.getenv("APPDATA");
        File base = appData != null && !appData.trim().isEmpty()
                ? new File(appData, "WebsusCraft")
                : new File(System.getProperty("user.home"), ".websuscraft");
        return base;
    }

    public static File savesDir() {
        return new File(root(), "saves");
    }

    public static File worldDir(String name) {
        return new File(savesDir(), name);
    }

    public static boolean exists(String name) {
        return new File(worldDir(name), "level.json").isFile();
    }

    /** Everything a save keeps about the player and the world state. */
    public static final class Data {
        public long seed = 20251210L;
        public int mode = 0;
        public double dayTime = 0.35;
        public double x, y, z, yaw, pitch;
        public boolean flying;
        public int health = 20, hunger = 20;
        public double air = 20;
        public int slot;
        public int[] hotbar = new int[9];
        public int[] counts = new int[9];
        public double playTime;
    }

    // ------------------------------------------------------------- writing

    public static boolean save(String name, Data d, World w) {
        File dir = worldDir(name);
        File chunks = new File(dir, "chunks");
        if (!dir.isDirectory() && !dir.mkdirs()) return false;
        if (!chunks.isDirectory() && !chunks.mkdirs()) return false;
        try {
            saveChunks(chunks, w);
            writeLevel(dir, d);
            return true;
        } catch (IOException e) {
            System.err.println("Dunyo saqlanmadi: " + e.getMessage());
            return false;
        }
    }

    private static void saveChunks(File chunks, World w) throws IOException {
        for (Map.Entry<Long, Map<Integer, Integer>> e : w.edits.entrySet()) {
            long key = e.getKey();
            int cx = (int) (key >> 32);
            int cz = (int) key;
            Map<Integer, Integer> blocks = e.getValue();
            File file = new File(chunks, cx + "_" + cz + ".dat");
            if (blocks.isEmpty()) {
                if (file.isFile()) file.delete();
                continue;
            }
            File tmp = new File(chunks, cx + "_" + cz + ".dat.tmp");
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                    new GZIPOutputStream(new FileOutputStream(tmp)), StandardCharsets.UTF_8));
            try {
                for (Map.Entry<Integer, Integer> b : blocks.entrySet()) {
                    int idx = b.getKey();
                    int x = cx * World.CHUNK + (idx & 15);
                    int z = cz * World.CHUNK + ((idx >> 4) & 15);
                    int y = idx >> 8;
                    out.write(x + " " + y + " " + z + " " + b.getValue());
                    out.write('\n');
                }
            } finally {
                out.close();
            }
            replace(tmp, file);
        }
    }

    private static void writeLevel(File dir, Data d) throws IOException {
        StringBuilder sb = new StringBuilder(320);
        sb.append("{\n");
        sb.append("  \"format\": ").append(FORMAT).append(",\n");
        sb.append("  \"seed\": ").append(d.seed).append(",\n");
        sb.append("  \"mode\": ").append(d.mode).append(",\n");
        sb.append("  \"dayTime\": ").append(d.dayTime).append(",\n");
        sb.append("  \"x\": ").append(d.x).append(",\n");
        sb.append("  \"y\": ").append(d.y).append(",\n");
        sb.append("  \"z\": ").append(d.z).append(",\n");
        sb.append("  \"yaw\": ").append(d.yaw).append(",\n");
        sb.append("  \"pitch\": ").append(d.pitch).append(",\n");
        sb.append("  \"flying\": ").append(d.flying).append(",\n");
        sb.append("  \"health\": ").append(d.health).append(",\n");
        sb.append("  \"hunger\": ").append(d.hunger).append(",\n");
        sb.append("  \"air\": ").append(d.air).append(",\n");
        sb.append("  \"slot\": ").append(d.slot).append(",\n");
        sb.append("  \"hotbar\": ").append(array(d.hotbar)).append(",\n");
        sb.append("  \"counts\": ").append(array(d.counts)).append(",\n");
        sb.append("  \"playTime\": ").append(d.playTime).append("\n");
        sb.append("}\n");
        File file = new File(dir, "level.json");
        File tmp = new File(dir, "level.json.tmp");
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(tmp), StandardCharsets.UTF_8));
        try {
            out.write(sb.toString());
        } finally {
            out.close();
        }
        replace(tmp, file);
    }

    private static String array(int[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(a[i]);
        }
        return sb.append(']').toString();
    }

    /** Moves a finished file over the old one. */
    private static void replace(File tmp, File target) throws IOException {
        if (tmp.renameTo(target)) return;
        if (target.exists()) target.delete();
        if (tmp.renameTo(target)) return;
        // Last way: copy the new bytes over the old file.
        FileInputStream in = new FileInputStream(tmp);
        FileOutputStream out = new FileOutputStream(target);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            in.close();
            out.close();
        }
        tmp.delete();
    }

    // ------------------------------------------------------------- reading

    /** Reads level.json. Throws when the file is broken. */
    public static Data readLevel(String name) throws IOException {
        File file = new File(worldDir(name), "level.json");
        StringBuilder sb = new StringBuilder();
        BufferedReader in = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = in.readLine()) != null) sb.append(line).append('\n');
        } finally {
            in.close();
        }
        String json = sb.toString();
        if (json.indexOf('{') < 0) throw new IOException("level.json bo'sh");
        Data d = new Data();
        d.seed = (long) num(json, "seed", d.seed);
        d.mode = (int) num(json, "mode", 0);
        d.dayTime = num(json, "dayTime", 0.35);
        d.x = num(json, "x", 0);
        d.y = num(json, "y", 70);
        d.z = num(json, "z", 0);
        d.yaw = num(json, "yaw", 0);
        d.pitch = num(json, "pitch", 0);
        d.flying = bool(json, "flying");
        d.health = (int) num(json, "health", 20);
        d.hunger = (int) num(json, "hunger", 20);
        d.air = num(json, "air", 20);
        d.slot = (int) num(json, "slot", 0);
        d.hotbar = ints(json, "hotbar", d.hotbar);
        d.counts = ints(json, "counts", d.counts);
        d.playTime = num(json, "playTime", 0);
        return d;
    }

    /** Reads the changed blocks of a world into its edit map. */
    public static void readEdits(String name, World w) throws IOException {
        File chunks = new File(worldDir(name), "chunks");
        File[] files = chunks.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (!f.isFile() || !f.getName().endsWith(".dat")) continue;
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    new GZIPInputStream(new FileInputStream(f)), StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] p = line.trim().split(" ");
                    if (p.length < 4) continue;
                    try {
                        w.addEdit(Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                                Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            } finally {
                in.close();
            }
        }
    }

    private static double num(String json, String key, double fallback) {
        int at = keyAt(json, key);
        if (at < 0) return fallback;
        int i = at;
        while (i < json.length() && " \t\n\r:".indexOf(json.charAt(i)) >= 0) i++;
        int start = i;
        while (i < json.length() && "-+.eE0123456789".indexOf(json.charAt(i)) >= 0) i++;
        if (i == start) return fallback;
        try {
            return Double.parseDouble(json.substring(start, i));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static boolean bool(String json, String key) {
        int at = keyAt(json, key);
        return at >= 0 && json.startsWith("true", at);
    }

    private static int[] ints(String json, String key, int[] fallback) {
        int at = keyAt(json, key);
        if (at < 0) return fallback;
        int open = json.indexOf('[', at);
        int close = json.indexOf(']', open + 1);
        if (open < 0 || close < 0) return fallback;
        String[] parts = json.substring(open + 1, close).split(",");
        int[] out = new int[fallback.length];
        for (int i = 0; i < out.length; i++) {
            try {
                out[i] = i < parts.length ? Integer.parseInt(parts[i].trim()) : 0;
            } catch (NumberFormatException e) {
                out[i] = fallback[i];
            }
        }
        return out;
    }

    /** Index just after the colon of "key":, or -1. */
    private static int keyAt(String json, String key) {
        int at = json.indexOf("\"" + key + "\"");
        if (at < 0) return -1;
        at = json.indexOf(':', at);
        return at < 0 ? -1 : at + 1;
    }
}
