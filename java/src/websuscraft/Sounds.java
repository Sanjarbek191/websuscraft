package websuscraft;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/** Plays our own recorded-in-code sound files from the jar. */
public final class Sounds {
    private static final Map<String, Clip> CACHE = new HashMap<>();
    private static Clip music;
    private static boolean on = true;
    public static double volume = 0.7;

    private Sounds() {}

    public static void setEnabled(boolean value) {
        on = value;
        if (!on && music != null) music.stop();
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

    public static void play(String name) {
        if (!on || volume <= 0.01) return;
        try {
            Clip c = load(name);
            if (c == null) return;
            synchronized (c) {
                if (c.isRunning()) c.stop();
                c.setFramePosition(0);
                setGain(c, volume);
                c.start();
            }
        } catch (Exception ignored) {
        }
    }

    public static void loop(String name) {
        if (!on) return;
        try {
            Clip c = load(name);
            if (c == null) return;
            if (music == c && c.isRunning()) return;
            if (music != null) music.stop();
            music = c;
            music.setFramePosition(0);
            setGain(music, volume * 0.35);
            music.loop(Clip.LOOP_CONTINUOUSLY);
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
