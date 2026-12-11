package websuscraft;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Writes a few frames to PNG files, for checking the look without opening a window. */
public final class Shot {
    private Shot() {}

    public static void write(String dir) throws Exception {
        File out = new File(dir);
        if (!out.exists() && !out.mkdirs()) throw new IllegalStateException("papka yaratilmadi: " + dir);

        Lang.current = Lang.LOTIN;

        Game intro = new Game();
        intro.state = Game.INTRO;
        setIntroTime(intro, 1.6);
        save(intro, new File(out, "intro.png"));

        Game lang = new Game();
        lang.state = Game.LANG;
        save(lang, new File(out, "lang.png"));

        Game title = new Game();
        title.state = Game.TITLE;
        save(title, new File(out, "title.png"));

        Game mode = new Game();
        mode.state = Game.MODE;
        mode.mode = Game.SURVIVAL;
        save(mode, new File(out, "mode.png"));

        Game mp = new Game();
        mp.state = Game.MULTIPLAYER;
        mp.status = Lang.t(Lang.SERVER_OPEN) + Game.PORT;
        save(mp, new File(out, "multiplayer.png"));

        Game settings = new Game();
        settings.state = Game.SETTINGS;
        save(settings, new File(out, "settings.png"));

        Game survival = new Game();
        survival.mode = Game.SURVIVAL;
        survival.newWorld(20251210L);
        survival.state = Game.PLAY;
        survival.player.yaw = -1.15;
        survival.player.pitch = -0.06;
        survival.health = 16;
        survival.hunger = 15;
        survival.addShotChat();
        save(survival, new File(out, "survival.png"));

        Game night = new Game();
        night.mode = Game.SURVIVAL;
        night.newWorld(20251210L);
        night.state = Game.PLAY;
        night.dayTime = 0.0;
        night.brightness = 0.2;
        night.player.yaw = -2.0;
        night.player.pitch = -0.15;
        save(night, new File(out, "night.png"));

        Game creative = new Game();
        creative.mode = Game.CREATIVE;
        creative.newWorld(20251210L);
        creative.state = Game.PLAY;
        creative.dayTime = 0.62;
        creative.player.yaw = -2.0;
        creative.player.pitch = -0.15;
        creative.flying = true;
        creative.player.y = creative.player.y + 26;
        save(creative, new File(out, "creative.png"));

        Game russian = new Game();
        russian.state = Game.TITLE;
        Lang.current = Lang.RUS;
        save(russian, new File(out, "title-ru.png"));

        Game english = new Game();
        english.state = Game.SETTINGS;
        Lang.current = Lang.ENG;
        save(english, new File(out, "settings-en.png"));

        Lang.current = Lang.LOTIN;
        System.out.println("rasmlar tayyor: " + out.getAbsolutePath());
    }

    private static void setIntroTime(Game g, double t) {
        try {
            java.lang.reflect.Field f = Game.class.getDeclaredField("introT");
            f.setAccessible(true);
            f.setDouble(g, t);
        } catch (Exception ignored) {
        }
    }

    private static void save(Game game, File file) throws Exception {
        BufferedImage img = new BufferedImage(Game.RW, Game.RH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        game.renderFrame(g);
        g.dispose();
        BufferedImage big = new BufferedImage(Game.RW * 2, Game.RH * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = big.createGraphics();
        g2.drawImage(img, 0, 0, Game.RW * 2, Game.RH * 2, null);
        g2.dispose();
        ImageIO.write(big, "png", file);
    }
}
