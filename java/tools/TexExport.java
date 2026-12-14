package websuscraft;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Exports the textures that the game draws in code to PNG files, so the
 * Android APK ships real texture files (block icons for the hotbar and the
 * full 256x256 atlas). Our own textures, 16x16 pixel style.
 *
 * Run: java -cp java/build/classes websuscraft.TexExport android/res/drawable-nodpi
 */
public final class TexExport {
    private TexExport() {}

    public static void main(String[] args) throws Exception {
        File out = new File(args.length > 0 ? args[0] : "android/res/drawable-nodpi");
        if (!out.isDirectory() && !out.mkdirs()) {
            System.err.println("Cannot create " + out);
            return;
        }

        // Full atlas for checking the packing. The game builds its own atlas in
        // code, so this file is only a reference: one pixel per atlas pixel.
        TexAtlas at = new TexAtlas();
        BufferedImage atlas = new BufferedImage(TexAtlas.W, TexAtlas.H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < TexAtlas.H; y++) {
            for (int x = 0; x < TexAtlas.W; x++) {
                atlas.setRGB(x, y, at.px[y * TexAtlas.W + x]);
            }
        }
        ImageIO.write(atlas, "png", new File(out, "atlas.png"));

        // One icon per block: 32x32 source texture shown at 96x96 (3x, nearest).
        int iconSize = 96;
        for (int id = 1; id < Blocks.COUNT; id++) {
            int[] tex = Blocks.SIDE[id] != null ? Blocks.SIDE[id] : Blocks.TOP[id];
            if (tex == null) tex = Blocks.SIDE[Blocks.STONE];
            BufferedImage img = new BufferedImage(iconSize, iconSize, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < iconSize; y++) {
                for (int x = 0; x < iconSize; x++) {
                    int sx = x * Blocks.TEX_SIZE / iconSize;
                    int sy = y * Blocks.TEX_SIZE / iconSize;
                    img.setRGB(x, y, tex[sy * Blocks.TEX_SIZE + sx]);
                }
            }
            ImageIO.write(img, "png", new File(out, "block_" + id + ".png"));
        }
        System.out.println("textures exported to " + out.getPath() + " (" + (Blocks.COUNT - 1) + " icons + atlas)");
    }
}
