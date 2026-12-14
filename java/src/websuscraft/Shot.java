package websuscraft;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Writes a few frames to PNG files, for checking the look without opening a window. */
public final class Shot {
    private Shot() {}

    public static void write(String dir, int qualityLevel) throws Exception {
        File out = new File(dir);
        if (!out.exists() && !out.mkdirs()) throw new IllegalStateException("papka yaratilmadi: " + dir);

        Lang.current = Lang.LOTIN;
        Game.skipAutoLoad = true;
        // Shots must not touch the player's real save folder.
        SaveGame.root = new File("build/shot-save");

        Game intro = new Game();
        intro.state = Game.INTRO;
        intro.qualityLevel = qualityLevel;
        setIntroTime(intro, 1.6);
        save(intro, new File(out, "intro.png"));

        Game lang = new Game();
        lang.state = Game.LANG;
        lang.qualityLevel = qualityLevel;
        save(lang, new File(out, "lang.png"));

        Game title = new Game();
        title.state = Game.TITLE;
        title.qualityLevel = qualityLevel;
        save(title, new File(out, "title.png"));

        Game titleContinue = new Game();
        titleContinue.state = Game.TITLE;
        titleContinue.forceContinue = true;
        titleContinue.qualityLevel = qualityLevel;
        save(titleContinue, new File(out, "title-continue.png"));

        Game mode = new Game();
        mode.state = Game.MODE;
        mode.mode = Game.SURVIVAL;
        mode.qualityLevel = qualityLevel;
        save(mode, new File(out, "mode.png"));

        Game mp = new Game();
        mp.state = Game.MULTIPLAYER;
        mp.status = Lang.t(Lang.SERVER_OPEN) + Game.PORT;
        mp.qualityLevel = qualityLevel;
        save(mp, new File(out, "multiplayer.png"));

        Game settings = new Game();
        settings.state = Game.SETTINGS;
        settings.qualityLevel = qualityLevel;
        save(settings, new File(out, "settings.png"));

        Game pause = new Game();
        pause.mode = Game.SURVIVAL;
        pause.newWorld(20251210L);
        pause.state = Game.PAUSE;
        pause.qualityLevel = qualityLevel;
        save(pause, new File(out, "pause.png"));

        Game saved = new Game();
        saved.mode = Game.SURVIVAL;
        saved.newWorld(20251210L);
        saved.state = Game.PLAY;
        saved.saveWorld();
        saved.qualityLevel = qualityLevel;
        save(saved, new File(out, "saved.png"));

        Game settingsGraphics = new Game();
        settingsGraphics.state = Game.SETTINGS;
        settingsGraphics.settingsPage = 0;
        settingsGraphics.qualityLevel = qualityLevel;
        save(settingsGraphics, new File(out, "settings-graphics.png"));

        Game inv = new Game();
        inv.mode = Game.SURVIVAL;
        inv.newWorld(20251210L);
        inv.state = Game.INVENTORY;
        inv.qualityLevel = qualityLevel;
        save(inv, new File(out, "inventory.png"));

        Game invCreative = new Game();
        invCreative.mode = Game.CREATIVE;
        invCreative.newWorld(20251210L);
        invCreative.state = Game.INVENTORY;
        invCreative.qualityLevel = qualityLevel;
        save(invCreative, new File(out, "inventory-creative.png"));

        Game invItems = new Game();
        invItems.mode = Game.CREATIVE;
        invItems.newWorld(20251210L);
        invItems.shotInventory(Blocks.CAT_ITEM, 0);
        invItems.state = Game.INVENTORY;
        invItems.qualityLevel = qualityLevel;
        save(invItems, new File(out, "inventory-items.png"));

        Game invBuild = new Game();
        invBuild.mode = Game.CREATIVE;
        invBuild.newWorld(20251210L);
        invBuild.shotInventory(Blocks.CAT_BUILD, 0);
        invBuild.state = Game.INVENTORY;
        invBuild.qualityLevel = qualityLevel;
        save(invBuild, new File(out, "inventory-build.png"));

        Game survival = new Game();
        survival.mode = Game.SURVIVAL;
        survival.newWorld(20251210L);
        loadAround(survival, 10);
        survival.state = Game.PLAY;
        survival.player.yaw = 0.65;
        survival.player.pitch = -0.28;
        survival.health = 16;
        survival.hunger = 15;
        survival.addShotChat();
        survival.qualityLevel = qualityLevel;
        save(survival, new File(out, "survival.png"));

        Game night = new Game();
        night.mode = Game.SURVIVAL;
        night.newWorld(20251210L);
        loadAround(night, 8);
        night.state = Game.PLAY;
        night.dayTime = 0.0;
        night.brightness = 0.2;
        night.player.yaw = -2.0;
        night.player.pitch = -0.15;
        save(night, new File(out, "night.png"));

        Game creative = new Game();
        creative.mode = Game.CREATIVE;
        creative.newWorld(20251210L);
        loadAround(creative, 10);
        creative.state = Game.PLAY;
        creative.dayTime = 0.62;
        creative.player.yaw = -2.0;
        creative.player.pitch = -0.55;
        creative.flying = true;
        creative.player.y = creative.player.y + 22;
        creative.qualityLevel = qualityLevel;
        save(creative, new File(out, "creative.png"));

        Game russian = new Game();
        russian.state = Game.TITLE;
        Lang.current = Lang.RUS;
        russian.qualityLevel = qualityLevel;
        save(russian, new File(out, "title-ru.png"));

        Game english = new Game();
        english.state = Game.SETTINGS;
        Lang.current = Lang.ENG;
        save(english, new File(out, "settings-en.png"));

        Lang.current = Lang.LOTIN;
        System.out.println("rasmlar tayyor: " + out.getAbsolutePath());
    }

    /** Loads the chunks around the player so a still frame shows the land. */
    private static void loadAround(Game g, int radius) {
        while (g.world.ensureAround(g.player.x, g.player.z, radius, 256) > 0) {
            // keep loading until the ring is full
        }
        g.world.buildVis(100000);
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
