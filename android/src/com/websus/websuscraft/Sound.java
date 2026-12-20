package com.websus.websuscraft;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;

/** Android sound: our own generated music and effects from res/raw. */
public final class Sound {
    private static SoundPool pool;
    private static MediaPlayer music;
    private static int step = 0, brk = 0, place = 0, splash = 0, click = 0, hurt = 0, open = 0;
    private static float musicVol = 0.7f, fxVol = 0.7f, blockVol = 0.7f;
    private static boolean musicOn = true;
    private static boolean ready = false;
    private static int track = 1;

    private Sound() {}

    public static synchronized void init(Context ctx) {
        if (ready) return;
        try {
            pool = new SoundPool(8, AudioManager.STREAM_MUSIC, 0);
            step = pool.load(ctx, R.raw.step, 1);
            brk = pool.load(ctx, R.raw.blockbreak, 1);
            place = pool.load(ctx, R.raw.blockplace, 1);
            splash = pool.load(ctx, R.raw.splash, 1);
            click = pool.load(ctx, R.raw.click, 1);
            hurt = pool.load(ctx, R.raw.hurt, 1);
            open = pool.load(ctx, R.raw.open, 1);
            ready = true;
        } catch (Exception ignored) {
            ready = false;
        }
    }

    /** Sets music and effect volumes (0..1). Music stops when off or volume is 0. */
    public static synchronized void configure(Context ctx, float musicValue, float fxValue,
                                             float blockValue, boolean enabled) {
        musicVol = clamp(musicValue);
        fxVol = clamp(fxValue);
        blockVol = clamp(blockValue);
        musicOn = enabled && musicVol > 0.01f;
        if (!ready) init(ctx);
        if (!ready) return;
        try {
            if (music == null) {
                track = (int) (Math.abs(System.nanoTime() / 1000000L) % 4) + 1;
                int rid = track == 1 ? R.raw.music1 : track == 2 ? R.raw.music2
                        : track == 3 ? R.raw.music3 : R.raw.music4;
                music = MediaPlayer.create(ctx, rid);
                if (music != null) music.setLooping(true);
            }
            if (music == null) return;
            music.setVolume(musicVol, musicVol);
            if (musicOn) {
                if (!music.isPlaying()) music.start();
            } else if (music.isPlaying()) {
                music.pause();
            }
        } catch (Exception ignored) {
        }
    }

    private static float clamp(float v) {
        return v < 0f ? 0f : v > 1f ? 1f : v;
    }

    /** Effect sound (click, open, splash, hurt). */
    public static void play(String name) {
        if (!ready || fxVol <= 0.01f) return;
        int id = "click".equals(name) ? click : "open".equals(name) ? open
                : "splash".equals(name) ? splash : "hurt".equals(name) ? hurt : 0;
        if (id != 0) pool.play(id, fxVol, fxVol, 1, 0, 1f);
    }

    /** Block sound (step, break, place). */
    public static void playBlock(String name) {
        if (!ready || blockVol <= 0.01f) return;
        int id = "step".equals(name) ? step : "break".equals(name) ? brk
                : "place".equals(name) ? place : 0;
        if (id != 0) pool.play(id, blockVol, blockVol, 1, 0, 1f);
    }

    public static synchronized void release() {
        if (music != null) {
            try {
                if (music.isPlaying()) music.pause();
            } catch (Exception ignored) {
            }
        }
    }
}
