package websuscraft;

/**
 * Measures chunk loading and frame drawing without a window, so the numbers
 * are real and not guessed.
 */
public final class Bench {
    private Bench() {}

    public static void run(String dir) {
        int[] dists = {4, 8, 12, 16};
        for (int qi = 0; qi < 3; qi++) {
        for (int dist : dists) {
            Game g = new Game();
            g.mode = Game.SURVIVAL;
            g.state = Game.PLAY;
            g.qualityLevel = qi;
            g.lowQuality = qi == 0;
            setRenderer(g);
            g.renderDistChunks = dist;
            long t0 = System.currentTimeMillis();
            g.newWorld(20251210L);
            int loaded = 0;
            while (g.world.ensureAround(g.player.x, g.player.z, dist + 1, 64) > 0) loaded++;
            g.world.buildVis(100000);
            long t1 = System.currentTimeMillis();
            // one warm render, then five measured frames
            for (int i = 0; i < 8; i++) {
                g.player.yaw += 0.05;
                g.renderer.render(g);
            }
            long r0 = System.nanoTime();
            int frames = 5;
            for (int i = 0; i < frames; i++) {
                g.player.yaw += 0.1;
                g.renderer.render(g);
            }
            long r1 = System.nanoTime();
            double ms = (r1 - r0) / 1e6 / frames;
            String qn = qi == 0 ? "past" : qi == 1 ? "orta" : "yuqori";
            System.out.printf("sifat=%s dist=%2d chunks=%d load=%dms render=%.1f ms (%.0f fps) faces=%d%n",
                qn, dist, countLoaded(g), (t1 - t0), ms, 1000.0 / ms,
                Renderer.lastFaces);
        }
        }
    }

    private static void setRenderer(Game g) {
        try {
            java.lang.reflect.Method m = Game.class.getDeclaredMethod("makeRenderer");
            m.setAccessible(true);
            m.invoke(g);
        } catch (Exception ignored) {
        }
    }

    private static int countLoaded(Game g) {
        int n = 0;
        int d = g.renderDistChunks + 4;
        for (int dz = -d; dz <= d; dz++) {
            for (int dx = -d; dx <= d; dx++) {
                int cx = (int) Math.floor(g.player.x / 16) + dx;
                int cz = (int) Math.floor(g.player.z / 16) + dz;
                if (g.world.loaded(cx, cz) != null) n++;
            }
        }
        return n;
    }
}
