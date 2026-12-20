package websuscraft;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/** Plays our own generated sound files from the jar. */
public final class Sounds {
    private static final Map<String, Clip> CACHE = new HashMap<>();
    private static Clip music;
    private static boolean on = true;
    private static boolean musicWanted = true;
    private static String musicName = "";
    /** Master * effects, kept for simple callers. */
    public static double volume = 0.7;
    public static double masterVolume = 0.7;
    public static double musicVolume = 0.7;
    public static double soundVolume = 0.7;
    public static double blockVolume = 0.7;

    private Sounds() {}

    /** Sets every volume from the settings. A zero music volume turns the music off. */
    public static void configure(double master, double musicV, double sfx, double block,
                                 boolean musicEnabled) {
        masterVolume = clamp(master);
        musicVolume = clamp(musicV);
        soundVolume = clamp(sfx);
        blockVolume = clamp(block);
        musicWanted = musicEnabled && musicVolume > 0.01 && masterVolume > 0.01;
        on = soundVolume > 0.01 || blockVolume > 0.01;
        volume = masterVolume * soundVolume;
        if (music != null) {
            if (!musicWanted) {
                if (music.isRunning()) music.stop();
            } else {
                setGain(music, masterVolume * musicVolume * 0.55);
                if (!music.isRunning()) {
                    try {
                        music.setFramePosition(0);
                        music.loop(Clip.LOOP_CONTINUOUSLY);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    private static double clamp(double v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    public static void setEnabled(boolean value) {
        on = value;
        if (!on && music != null && music.isRunning()) music.stop();
    }

    public static boolean enabled() {
        return on;
    }

    private static Clip load(String name) {
        Clip c = CACHE.get(name);
        if (c != null) return c;
        try (InputStream in = Sounds.class.getResourceAsStream("/sounds/" + name + ".wav")) {
            if (in == null) return null;
            AudioInputStream a = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
            c = AudioSystem.getClip();
            c.open(a);
            CACHE.put(name, c);
        } catch (Exception ex) {
            return null;
        }
        return c;
    }

    /** Effect sound scaled by master * effects volume. */
    public static void play(String name) {
        double gain = masterVolume * soundVolume;
        if (gain <= 0.01) return;
        playClip(name, gain);
    }

    /** Block sound (step, break, place) scaled by master * blocks volume. */
    public static void playBlock(String name) {
        double gain = masterVolume * blockVolume;
        if (gain <= 0.01) return;
        playClip(name, gain);
    }

    private static void playClip(String name, double gain) {
        try {
            Clip c = load(name);
            if (c == null) return;
            synchronized (c) {
                if (c.isRunning()) c.stop();
                c.setFramePosition(0);
                setGain(c, gain);
                c.start();
            }
        } catch (Exception ignored) {
        }
    }

    /** Starts the calm background music loop. */
    public static void loop(String name) {
        try {
            Clip c = load(name);
            if (c == null) return;
            if (musicWanted && music == c && music.isRunning()) return;
            if (music != null && music != c && music.isRunning()) music.stop();
            music = c;
            musicName = name;
            if (!musicWanted) return;
            synchronized (music) {
                music.setFramePosition(0);
                setGain(music, masterVolume * musicVolume * 0.55);
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception ignored) {
        }
    }

    private static void setGain(Clip c, double v) {
        try {
            if (!c.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
            FloatControl gain = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
            if (v < 0.0001) v = 0.0001;
            float db = (float) (Math.log10(v) * 20.0);
            if (db < gain.getMinimum()) db = gain.getMinimum();
            if (db > gain.getMaximum()) db = gain.getMaximum();
            gain.setValue(db);
        } catch (Exception ignored) {
        }
    }
}
