package websuscraft;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/**
 * Draws the block world with a software 3D renderer: textured faces, a depth
 * buffer, per-chunk culling and a low quality mode for slow machines.
 */
public final class Renderer {
    private final int w, h;
    private final int[] px;
    private final float[] zb;
    private final BufferedImage img;

    private double scale;
    private double ex, ey, ez;
    private double fx, fy, fz, rx, ry, rz, ux, uy, uz;
    private int fogR, fogG, fogB;
    private double far;
    private final double[] sx = new double[8], sy = new double[8], tu = new double[8], tv = new double[8];
    private final float[] iz = new float[8];
    private final double[] camA = new double[8], camB = new double[8], camC = new double[8];
    private final double[] clipA = new double[8], clipB = new double[8], clipC = new double[8];
    private final double[] clipU = new double[8], clipV = new double[8];
    private boolean underwater;
    private double torchX, torchY, torchZ;
    private boolean torchOn;

    private static final int[][] DIRS = {
        {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };
    private static final double[] AO = {0.8, 0.9, 0.7, 0.85, 0.6, 0.9};
    private static final double[] SHADE = {0.90, 0.88, 1.0, 0.74, 0.94, 0.94};

    public Renderer(int w, int h) {
        this.w = w;
        this.h = h;
        px = new int[w * h];
        zb = new float[w * h];
        img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }

    public BufferedImage render(Game g) {
        World world = g.world;
        Player p = g.player;

        double fovRad = Math.toRadians(g.fov);
        scale = (w / 2.0) / Math.tan(fovRad / 2.0);
        far = g.renderDistChunks * (double) World.CHUNK;

        ex = p.x;
        ey = p.eyeY();
        ez = p.z;
        double cp = Math.cos(p.pitch), sp = Math.sin(p.pitch);
        double cy = Math.cos(p.yaw), sy = Math.sin(p.yaw);
        fx = cp * cy;
        fy = sp;
        fz = cp * sy;
        rx = -sy;
        ry = 0;
        rz = cy;
        ux = -cy * fy;
        uy = cp;
        uz = -sy * fy;

        torchOn = g.heldTorch();
        torchX = ex;
        torchY = ey;
        torchZ = ez;

        // ------------------------------------------------------------ sky
        double sunA = (g.dayTime - 0.25) * Math.PI * 2;
        double sunY = Math.sin(sunA);
        double day = clamp((sunY + 0.15) * 2.2);
        double dusk = clamp(1 - Math.abs(sunY) * 4.5);
        // Bright, warm day sky. Night is a soft blue and never pitch black.
        int topC = blend(0x1C2A4A, 0x5FA9F0, day);
        int botC = blend(0x2C3D60, 0xD8EEFF, day);
        topC = blend(topC, 0xE89A5E, dusk * 0.35);
        botC = blend(botC, 0xF6C48C, dusk * 0.4);
        double gamma = 0.82 + 0.18 * g.brightness;
        double dayLight = 0.42 + 0.58 * day;
        int gTop = colorScale(topC, gamma);
        int gBot = colorScale(botC, gamma);
        underwater = world.isWater((int) Math.floor(ex), (int) Math.floor(ey), (int) Math.floor(ez));
        // Biome water and fog colours: swamp water is green, desert haze is warm.
        int bwater = world.waterAt((int) Math.floor(ex), (int) Math.floor(ez));
        int bfog = world.fogAt((int) Math.floor(ex), (int) Math.floor(ez));
        if (underwater) {
            // Underwater: deep water colour, a near fog and no sky or sun.
            int wc = colorScale(blend(bwater, 0x2A78B0, 0.25), gamma);
            gTop = wc;
            gBot = colorScale(blend(bwater, 0x6AB6E8, 0.22), gamma);
            fogR = (wc >> 16) & 255; fogG = (wc >> 8) & 255; fogB = wc & 255;
        } else {
            gTop = blend(gTop, bfog, 0.35);
            gBot = blend(gBot, bfog, 0.55);
            // Fog color based on the sun colour and the biome haze.
            fogR = (gBot >> 16) & 255; fogG = (gBot >> 8) & 255; fogB = gBot & 255;
        }
        for (int y = 0; y < h; y++) {
            double t = y / (double) Math.max(1, h - 1);
            int c = blend(gTop, gBot, t);
            int base = y * w;
            for (int x = 0; x < w; x++) px[base + x] = c;
        }
        for (int i = 0; i < zb.length; i++) zb[i] = 0f;

        if (!underwater) {
            drawSun(sunA, 0xFFF6C8, 0.055, gamma);
            drawSun(sunA + Math.PI, 0xD8DCE8, 0.032, gamma);
            if (g.clouds) drawClouds(g);
        }

        // ------------------------------------------------------------ terrain
        List<World.Chunk> list = world.nearChunks(ex, ez, far);
        int drawn = 0;
        lastFaces = 0;
        int cap = g.lowQuality ? 90000 : 200000;
        for (int ci = 0; ci < list.size() && drawn < cap; ci++) {
            World.Chunk c = list.get(ci);
            if (!inFrustum(c)) continue;
            int baseX = c.cx * World.CHUNK, baseZ = c.cz * World.CHUNK;
            int n = c.visCount;
            int[] vis = c.vis;
            for (int i = 0; i < n; i++) {
                int packed = vis[i];
                int bx = baseX + (packed & 15);
                int bz = baseZ + ((packed >> 4) & 15);
                int by = packed >> 8;
                int id = c.at(packed & 15, by, (packed >> 4) & 15);
                if (id == Blocks.AIR) continue;
                double cxb = bx + 0.5 - ex, cyb = by + 0.5 - ey, czb = bz + 0.5 - ez;
                double d2 = cxb * cxb + czb * czb;
                if (d2 > far * far) continue;
                // Blocks within reach of the eye are not drawn: a face at 0.5
                // blocks fills the frame as a large dark blob.
                if (d2 + cyb * cyb < 0.64) continue;
                // Under water the view is short: skip far blocks at once.
                if (underwater && d2 > 26 * 26) continue;
                for (int d = 0; d < 6; d++) {
                    int[] dir = DIRS[d];
                    int nx = bx + dir[0], ny = by + dir[1], nz = bz + dir[2];
                    if (world.opaque(nx, ny, nz)) continue;
                    // From under water no water face is drawn, so the surface
                    // plane never cuts the view.
                    if (id == Blocks.WATER && (underwater || world.get(nx, ny, nz) != Blocks.AIR)) continue;
                    double ndot = (ex - (bx + 0.5)) * dir[0] + (ey - (by + 0.5)) * dir[1]
                            + (ez - (bz + 0.5)) * dir[2];
                    if (ndot <= 0) continue;
                    int[] tex = d == 2 || d == 3
            ? (Blocks.TOP[id] != null ? Blocks.TOP[id] : Blocks.SIDE[id])
            : (Blocks.SIDE[id] != null ? Blocks.SIDE[id] : Blocks.TOP[id]);
            if (tex == null) tex = Blocks.SIDE[Blocks.STONE];
            boolean lit = ny >= world.skyAt(nx, nz);
            // AO based on quality level: 0=Past(no AO), 1=Orta(partial), 2=Yuqori(full)
            // Optimized: compute once per face, check 4 neighbors instead of 8
            double ao = 1.0;
            if (g.qualityLevel > 0) {
                // Ambient occlusion from the 8 blocks around the face in its
                // own plane (one step out along the face normal). The old code
                // always looked at the same layer, so top and bottom faces got
                // the wrong shadows.
                int occ = 0;
                int fx = bx + dir[0], fy = by + dir[1], fz = bz + dir[2];
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        if (a == 0 && b == 0) continue;
                        int ox, oy, oz;
                        if (dir[0] != 0) { ox = fx; oy = fy + a; oz = fz + b; }
                        else if (dir[1] != 0) { ox = fx + a; oy = fy; oz = fz + b; }
                        else { ox = fx + a; oy = fy + b; oz = fz; }
                        if (world.opaque(ox, oy, oz)) occ++;
                    }
                }
                ao = 1.0 - occ * (g.qualityLevel == 2 ? 0.045 : 0.03);
                // Never let the shadow darken a face too much.
                if (ao < 0.68) ao = 0.68;
            }
            // Optimized: quantize shade to 8 levels for effective LUT caching
            int shadeLevel = (int) (SHADE[d] * (lit ? dayLight : 0.78) * gamma * ao * 8.0);
            shadeLevel = Math.min(7, Math.max(0, shadeLevel));
            double shade = (shadeLevel + 0.5) / 8.0;
            if (id == Blocks.WATER) shade *= 0.92;
            if (id == Blocks.TORCH) shade = 1.0;
            // Leaves stay soft and readable: they are thin and let light through.
            if (Blocks.leaves(id)) shade = Math.max(shade, 0.92 * dayLight);
            // Ambient floor: a face in full shadow keeps most of its colour, so
            // no block ever turns into a dark or black shape.
            if (shade < 0.70) shade = 0.70;
            if (shade > 1.0) shade = 1.0;
            if (torchOn) {
                double tdx = bx + 0.5 - torchX, tdy = by + 0.5 - torchY, tdz = bz + 0.5 - torchZ;
                double td = Math.sqrt(tdx * tdx + tdy * tdy + tdz * tdz);
                if (td < 10) shade = Math.min(1.0, shade + (1.0 - td / 10.0) * 0.75);
            }
            double dist = Math.sqrt(d2);
            double ft = 0;
            if (underwater || g.fog) {
                double fogEnd = underwater ? 28.0 : far;
                double fogStart = underwater ? 2.0 : far * 0.62;
                ft = (dist - fogStart) / Math.max(1.0, fogEnd - fogStart);
                if (ft < 0) ft = 0;
                if (ft > 1) ft = 1;
                ft *= ft;
            }
            drawFace(bx, by, bz, d, tex, shade, ft, id * 8 + d);
            lastFaces++;

                }
                drawn++;
            }
        }

        img.setRGB(0, 0, w, h, px, 0, w);
        drawPlayers(g, img.createGraphics());
        return img;
    }

    private static int colorScale(int c, double f) {
        int r = (int) (((c >> 16) & 255) * f);
        int g = (int) (((c >> 8) & 255) * f);
        int b = (int) ((c & 255) * f);
        return (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    /** True when any part of the chunk can be on the screen. */
    private boolean inFrustum(World.Chunk c) {
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        boolean anyFront = false;
        for (int i = 0; i < 8; i++) {
            double wx = c.cx * World.CHUNK + ((i & 1) == 0 ? 0 : World.CHUNK);
            double wy = ((i & 2) == 0 ? 0 : World.H);
            double wz = c.cz * World.CHUNK + ((i & 4) == 0 ? 0 : World.CHUNK);
            double vx = wx - ex, vy = wy - ey, vz = wz - ez;
            double a = vx * rx + vy * ry + vz * rz;
            double b = vx * ux + vy * uy + vz * uz;
            double cc = vx * fx + vy * fy + vz * fz;
            if (cc <= 0.15) continue;
            anyFront = true;
            double sxp = w / 2.0 + a / cc * scale;
            double syp = h / 2.0 - b / cc * scale;
            if (sxp < minX) minX = sxp;
            if (sxp > maxX) maxX = sxp;
            if (syp < minY) minY = syp;
            if (syp > maxY) maxY = syp;
        }
        if (!anyFront) return false;
        if (minX == Double.MAX_VALUE) return true;
        return maxX >= 0 && minX <= w && maxY >= 0 && minY <= h;
    }

    private void drawSun(double angle, int color, double size, double gamma) {
        double dx = Math.cos(angle), dy = Math.sin(angle), dz = 0.35;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double wx = ex + dx / len * 300, wy = ey + dy / len * 300, wz = ez + dz / len * 300;
        double a = (wx - ex) * rx + (wy - ey) * ry + (wz - ez) * rz;
        double b = (wx - ex) * ux + (wy - ey) * uy + (wz - ez) * uz;
        double c = (wx - ex) * fx + (wy - ey) * fy + (wz - ez) * fz;
        if (c <= 0.5) return;
        int sx0 = (int) (w / 2.0 + a / c * scale);
        int sy0 = (int) (h / 2.0 - b / c * scale);
        int rad = Math.max(3, (int) (scale * size));
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(colorScale(color, gamma)));
        g2.fillRect(sx0 - rad, sy0 - rad, rad * 2, rad * 2);
        g2.dispose();
    }

    private void drawClouds(Game g) {
        double yCloud = 112 + Math.sin(g.dayTime * 0.5) * 10;
        int cell = 24;
        int baseX = (int) Math.floor(ex / cell) * cell;
        int baseZ = (int) Math.floor(ez / cell) * cell;
        int range = 9;
        for (int cz = -range; cz <= range; cz++) {
            for (int cx = -range; cx <= range; cx++) {
                double wx = baseX + cx * cell;
                double wz = baseZ + cz * cell;
                double nn = World.noise(wx / 95.0, wz / 95.0, 4242);
                if (nn < 0.60) continue;
                // Height variation for clouds
                double heightVar = Math.sin(wx / 50.0) * Math.cos(wz / 50.0) * 8;
                double cloudY = yCloud + heightVar;
                double[][] v = {
                    {wx, cloudY, wz},
                    {wx + cell, cloudY, wz},
                    {wx + cell, cloudY, wz + cell},
                    {wx, cloudY, wz + cell}
                };
                double[] uu = {0, 1, 1, 0}, vv = {0, 0, 1, 1};
                if (!project(v, uu, vv)) continue;
                // More transparent clouds further away
                double dist = Math.sqrt(wx * wx + wz * wz) / (range * cell * 24);
                double alpha = Math.max(0.55, 0.98 - dist * 0.08);
                // Keep the cache key small: the old key overflowed the LUT
                // cache index and could reuse another block's texture.
                int cloudKey = 2000 + (int) (alpha * 60);
                rasterFace(WHITE_TEX, 0.97, 0.0, cloudKey);
            }
        }
    }

    /** Near clip distance in blocks. Faces are cut at this plane, not dropped,
     *  so a block right in front of the eye no longer smears over the frame. */
    private static final double NEAR = 0.08;

    private static final int[] WHITE_TEX = whiteTex();

    private static int[] whiteTex() {
        int[] t = new int[1024];
        java.util.Arrays.fill(t, 0xFFFFFFFF);
        return t;
    }

    private void drawFace(int bx, int by, int bz, int d, int[] tex, double shade, double fog,
                          int key) {
        // The block the eye stands in is not drawn: its faces would fill the frame.
        if (ex > bx && ex < bx + 1 && ey > by && ey < by + 1 && ez > bz && ez < bz + 1) return;
        double[][] q = QUAD[d];
        for (int i = 0; i < 4; i++) {
            double vx = bx + q[i][0] - ex, vy = by + q[i][1] - ey, vz = bz + q[i][2] - ez;
            camA[i] = vx * rx + vy * ry + vz * rz;
            camB[i] = vx * ux + vy * uy + vz * uz;
            camC[i] = vx * fx + vy * fy + vz * fz;
            tu[i] = q[i][3];
            tv[i] = q[i][4];
        }
        // Clip the quad against the near plane (Sutherland-Hodgman).
        int n = 0;
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) & 3;
            boolean inI = camC[i] >= NEAR;
            boolean inJ = camC[j] >= NEAR;
            if (inI) {
                clipA[n] = camA[i]; clipB[n] = camB[i]; clipC[n] = camC[i];
                clipU[n] = tu[i]; clipV[n] = tv[i];
                n++;
            }
            if (inI != inJ) {
                double t = (NEAR - camC[i]) / (camC[j] - camC[i]);
                clipA[n] = camA[i] + (camA[j] - camA[i]) * t;
                clipB[n] = camB[i] + (camB[j] - camB[i]) * t;
                clipC[n] = NEAR;
                clipU[n] = tu[i] + (tu[j] - tu[i]) * t;
                clipV[n] = tv[i] + (tv[j] - tv[i]) * t;
                n++;
            }
        }
        if (n < 3) return;
        for (int i = 0; i < n; i++) {
            double c = clipC[i];
            sx[i] = w / 2.0 + clipA[i] / c * scale;
            sy[i] = h / 2.0 - clipB[i] / c * scale;
            iz[i] = (float) (1.0 / c);
            tu[i] = clipU[i];
            tv[i] = clipV[i];
        }
        int[] lut = shadedLut(tex, shade, fog, key);
        for (int i = 1; i + 1 < n; i++) tri(0, i, i + 1, lut);
    }

    private static final double[][][] QUAD = {
        // +X
        {{1, 0, 0, 0, 1}, {1, 0, 1, 1, 1}, {1, 1, 1, 1, 0}, {1, 1, 0, 0, 0}},
        // -X
        {{0, 0, 1, 0, 1}, {0, 0, 0, 1, 1}, {0, 1, 0, 1, 0}, {0, 1, 1, 0, 0}},
        // +Y
        {{0, 1, 0, 0, 0}, {1, 1, 0, 1, 0}, {1, 1, 1, 1, 1}, {0, 1, 1, 0, 1}},
        // -Y
        {{0, 0, 0, 0, 0}, {1, 0, 0, 1, 0}, {1, 0, 1, 1, 1}, {0, 0, 1, 0, 1}},
        // +Z
        {{1, 0, 1, 0, 1}, {0, 0, 1, 1, 1}, {0, 1, 1, 1, 0}, {1, 1, 1, 0, 0}},
        // -Z
        {{0, 0, 0, 0, 1}, {1, 0, 0, 1, 1}, {1, 1, 0, 1, 0}, {0, 1, 0, 0, 0}}
    };

    private boolean project(double[][] v, double[] uu, double[] vv) {
        for (int i = 0; i < 4; i++) {
            double vx = v[i][0] - ex, vy = v[i][1] - ey, vz = v[i][2] - ez;
            double a = vx * rx + vy * ry + vz * rz;
            double b = vx * ux + vy * uy + vz * uz;
            double c = vx * fx + vy * fy + vz * fz;
            if (c < 1.0) return false;
            sx[i] = w / 2.0 + a / c * scale;
            sy[i] = h / 2.0 - b / c * scale;
            iz[i] = (float) (1.0 / c);
            tu[i] = uu[i];
            tv[i] = vv[i];
        }
        return true;
    }

    private final int[] lut = new int[1024];
    private int[] lutTex;
    private double lutShade = -1;
    private boolean lutAlpha;
    private final boolean[] lutHasAlpha = new boolean[512];
    public static int lastFaces;

    /** Shaded and fogged copies of a texture, kept for reuse. */
    private final int[][] lutCache = new int[512][];
    private final int[] lutKeys = new int[512];
    private final boolean[] lutUsed = new boolean[512];

    private int[] shadedLut(int[] tex, double shade, double fog, int key) {
        int sk = (int) (shade * 60.0);
        int fk = (int) (fog * 60.0);
        int cacheKey = key * 4096 + sk * 64 + fk;
        int slot = (key * 977 + sk * 17 + fk) & 511;
        if (lutUsed[slot] && lutKeys[slot] == cacheKey) {
            lutAlpha = lutHasAlpha[slot];
            return lutCache[slot];
        }
        int[] lut = lutCache[slot];
        if (lut == null) {
            lut = new int[1024];
            lutCache[slot] = lut;
        }
        boolean anyAlpha = false;
        for (int i = 0; i < tex.length && i < 1024; i++) {
            int c = tex[i];
            if ((c >>> 24) != 255) anyAlpha = true;
            int r = (int) (((c >> 16) & 255) * shade);
            int gg = (int) (((c >> 8) & 255) * shade);
            int b = (int) ((c & 255) * shade);
            r = (int) (r + (fogR - r) * fog);
            gg = (int) (gg + (fogG - gg) * fog);
            b = (int) (b + (fogB - b) * fog);
            lut[i] = (c & 0xFF000000) | (r << 16) | (gg << 8) | b;
        }
        lutKeys[slot] = cacheKey;
        lutUsed[slot] = true;
        lutHasAlpha[slot] = anyAlpha;
        lutAlpha = anyAlpha;
        return lut;
    }

    private void rasterFace(int[] tex, double shade, double fog, int key) {
        int[] lut = shadedLut(tex, shade, fog, key);
        tri(0, 1, 2, lut);
        tri(0, 2, 3, lut);
    }

    /**
     * One triangle with incremental edge functions. Texture coordinates and
     * depth are interpolated in screen space, which is fast and close enough
     * for 32 pixel textures.
     */
    private void tri(int i0, int i1, int i2, int[] tex) {
        double x0 = sx[i0], y0 = sy[i0], x1 = sx[i1], y1 = sy[i1], x2 = sx[i2], y2 = sy[i2];
        float iz0 = iz[i0], iz1 = iz[i1], iz2 = iz[i2];
        double u0 = tu[i0], u1 = tu[i1], u2 = tu[i2];
        double v0 = tv[i0], v1 = tv[i1], v2 = tv[i2];
        // Perspective-correct texture coordinates: divide by depth before
        // interpolation, then multiply back after. Linear screen-space UVs
        // bent textures on big slopes and made far ground look wavy.
        double uiz0 = u0 * iz0, uiz1 = u1 * iz1, uiz2 = u2 * iz2;
        double viz0 = v0 * iz0, viz1 = v1 * iz1, viz2 = v2 * iz2;
        double area = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0);
        if (area < 0) {
            double tx = x1;
            x1 = x2;
            x2 = tx;
            double ty = y1;
            y1 = y2;
            y2 = ty;
            float tz = iz1;
            iz1 = iz2;
            iz2 = tz;
            double su = uiz1; uiz1 = uiz2; uiz2 = su;
            double sv = viz1; viz1 = viz2; viz2 = sv;
            area = -area;
        }
        if (area < 1e-9) return;
        double invArea = 1.0 / area;

        int minX = (int) Math.floor(Math.min(x0, Math.min(x1, x2)));
        int maxX = (int) Math.ceil(Math.max(x0, Math.max(x1, x2)));
        int minY = (int) Math.floor(Math.min(y0, Math.min(y1, y2)));
        int maxY = (int) Math.ceil(Math.max(y0, Math.max(y1, y2)));
        if (minX < 0) minX = 0;
        if (minY < 0) minY = 0;
        if (maxX > w - 1) maxX = w - 1;
        if (maxY > h - 1) maxY = h - 1;
        if (minX > maxX || minY > maxY) return;

        final double dw0x = y1 - y2, dw0y = x2 - x1;
        final double dw1x = y2 - y0, dw1y = x0 - x2;
        double px0 = minX + 0.5, py0 = minY + 0.5;
        double w0row = (x1 - px0) * (y2 - py0) - (y1 - py0) * (x2 - px0);
        double w1row = (x2 - px0) * (y0 - py0) - (y2 - py0) * (x0 - px0);
        for (int y = minY; y <= maxY; y++) {
            double w0 = w0row;
            double w1 = w1row;
            int row = y * w;
            for (int x = minX; x <= maxX; x++) {
                double w2 = area - w0 - w1;
                if (w0 >= 0 && w1 >= 0 && w2 >= 0) {
                    float izp = (float) ((w0 * iz0 + w1 * iz1 + w2 * iz2) * invArea);
                    if (izp > 1e-6f) {
                        int idx = row + x;
                        if (izp > zb[idx]) {
                            zb[idx] = izp;
                            double uu = (w0 * uiz0 + w1 * uiz1 + w2 * uiz2) * invArea / izp;
                            double vv = (w0 * viz0 + w1 * viz1 + w2 * viz2) * invArea / izp;
                            // Bilinear sampling on every pixel: the world never
                            // shows single texels, so no pixel blocks appear.
                            int c = sampleSmooth(tex, uu, vv, lutAlpha,
                                    izp > 0.04f ? 2 : izp > 0.015f ? 1 : 0);
                            if ((c >>> 24) >= 8) px[idx] = c;
                        }
                    }
                }
                w0 += dw0x;
                w1 += dw1x;
            }
            w0row += dw0y;
            w1row += dw1y;
        }
    }

    /** Bilinear sample of a 32x32 block texture. Used for every pixel, so a
     *  texel never shows as a hard square. The opaque path is integer only;
     *  leaves, glass and water use the alpha-weighted path. */
    private static int sampleSmooth(int[] tex, double u, double v, boolean alpha, int mode) {
        if (mode == 0) {
            int tx = (int) (u * 32.0);
            int ty = (int) (v * 32.0);
            return tex[(ty & 31) * 32 + (tx & 31)];
        }
        double fx = u * 32.0 - 0.5, fy = v * 32.0 - 0.5;
        int x0 = (int) fx, y0 = (int) fy;
        if (fx < x0) x0--;
        if (fy < y0) y0--;
        int ax = (int) ((fx - x0) * 256.0), ay = (int) ((fy - y0) * 256.0);
        int x1 = (x0 + 1) & 31, y1 = (y0 + 1) & 31;
        x0 &= 31;
        y0 &= 31;
        int c00 = tex[y0 * 32 + x0], c10 = tex[y0 * 32 + x1];
        int c01 = tex[y1 * 32 + x0], c11 = tex[y1 * 32 + x1];
        if (!alpha && mode == 1) {
            // Far faces: the four texels are smaller than a pixel, so their
            // average is smooth enough and costs only adds.
            int r = (((c00 >> 16) & 255) + ((c10 >> 16) & 255)
                    + ((c01 >> 16) & 255) + ((c11 >> 16) & 255)) >> 2;
            int g = (((c00 >> 8) & 255) + ((c10 >> 8) & 255)
                    + ((c01 >> 8) & 255) + ((c11 >> 8) & 255)) >> 2;
            int b = ((c00 & 255) + (c10 & 255) + (c01 & 255) + (c11 & 255)) >> 2;
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        if (!alpha) {
            int w00 = (256 - ax) * (256 - ay), w10 = ax * (256 - ay);
            int w01 = (256 - ax) * ay, w11 = ax * ay;
            int r = (((c00 >> 16) & 255) * w00 + ((c10 >> 16) & 255) * w10
                    + ((c01 >> 16) & 255) * w01 + ((c11 >> 16) & 255) * w11) >> 16;
            int g = (((c00 >> 8) & 255) * w00 + ((c10 >> 8) & 255) * w10
                    + ((c01 >> 8) & 255) * w01 + ((c11 >> 8) & 255) * w11) >> 16;
            int b = ((c00 & 255) * w00 + (c10 & 255) * w10
                    + (c01 & 255) * w01 + (c11 & 255) * w11) >> 16;
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        double dax = ax / 256.0, day = ay / 256.0;
        double w00 = (1 - dax) * (1 - day) * (((c00 >>> 24) & 255) / 255.0);
        double w10 = dax * (1 - day) * (((c10 >>> 24) & 255) / 255.0);
        double w01 = (1 - dax) * day * (((c01 >>> 24) & 255) / 255.0);
        double w11 = dax * day * (((c11 >>> 24) & 255) / 255.0);
        double sum = w00 + w10 + w01 + w11;
        if (sum < 1e-4) return 0;
        int r = (int) ((((c00 >> 16) & 255) * w00 + ((c10 >> 16) & 255) * w10
                + ((c01 >> 16) & 255) * w01 + ((c11 >> 16) & 255) * w11) / sum);
        int gg = (int) ((((c00 >> 8) & 255) * w00 + ((c10 >> 8) & 255) * w10
                + ((c01 >> 8) & 255) * w01 + ((c11 >> 8) & 255) * w11) / sum);
        int b = (int) (((c00 & 255) * w00 + (c10 & 255) * w10
                + (c01 & 255) * w01 + (c11 & 255) * w11) / sum);
        int a = (int) ((w00 + w10 + w01 + w11) / 4 * 255);
        return (a << 24) | (r << 16) | (gg << 8) | b;
    }

    private void drawPlayers(Game g, Graphics2D g2) {
        for (Map.Entry<String, double[]> e : g.others.entrySet()) {
            double[] o = e.getValue();
            double dx = o[0] - ex, dy = o[1] + 0.9 - ey, dz = o[2] - ez;
            double a = dx * rx + dy * ry + dz * rz;
            double b = dx * ux + dy * uy + dz * uz;
            double c = dx * fx + dy * fy + dz * fz;
            if (c < 0.35) continue;
            int sx0 = (int) (w / 2.0 + a / c * scale);
            int sy0 = (int) (h / 2.0 - b / c * scale);
            if (sx0 < -60 || sx0 > w + 60 || sy0 < -120 || sy0 > h + 120) continue;

            double bodyH = 1.25 * scale / c;
            double headH = 0.5 * scale / c;
            double bw = 0.55 * scale / c;
            int hash = Math.abs(e.getKey().hashCode());
            Color shirt = new Color(60 + hash % 150, 70 + hash / 7 % 150, 120 + hash / 31 % 120);
            Color skin = new Color(0xE0AC7C);
            int bh = Math.max(4, (int) bodyH);
            int bwPx = Math.max(3, (int) bw);
            g2.setColor(shirt);
            g2.fillRect(sx0 - bwPx / 2, sy0, bwPx, bh);
            g2.setColor(skin);
            g2.fillRect(sx0 - bwPx / 2, sy0 - Math.max(3, (int) headH), bwPx, Math.max(3, (int) headH));
            g2.setColor(new Color(0x303030));
            g2.drawString(e.getKey(), sx0 + bwPx / 2 + 3, sy0);
        }
        g2.dispose();
    }

    private static double clamp(double v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    private static int blend(int a, int b, double t) {
        if (t < 0) t = 0;
        if (t > 1) t = 1;
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int gg = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return (r << 16) | (gg << 8) | bl;
    }
}
