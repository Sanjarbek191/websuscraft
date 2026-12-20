import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Random;

/**
 * Makes our own textures-free sound set: ambient music tracks and effects.
 * Everything is synthesised here, nothing is copied from another game.
 */
public final class AssetGen {
    private static final int RATE = 22050;
    private static final double[] SINE = new double[4096];

    static {
        for (int i = 0; i < SINE.length; i++) SINE[i] = Math.sin(i * Math.PI * 2 / SINE.length);
    }

    private static double sin(double phase) {
        int i = (int) (phase * 4096) & 4095;
        return SINE[i];
    }

    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "java/resources/sounds");
        dir.mkdirs();
        long t0 = System.currentTimeMillis();

        effects(dir);
        ambient(dir, "ambient", 60, 0);
        for (int i = 1; i <= 48; i++) {
            ambient(dir, "music" + i, 62, i);
            if (i % 10 == 0) System.out.println("tayyor: " + i + "/48");
        }
        long size = 0;
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) size += f.length();
        System.out.printf("jami %.1f MB, %.1f s%n", size / 1048576.0,
                (System.currentTimeMillis() - t0) / 1000.0);
    }

    private static void ambient(File dir, String name, int seconds, int variant) throws Exception {
        int total = RATE * seconds;
        short[] out = new short[total];
        Random rnd = new Random(9000L + variant);
        int[] roots = {0, 2, 4, -3, 5, 7, 2, -5};
        double base = 110.0 * Math.pow(2, (variant % 12) / 12.0);
        double chordLen = 6.0 + (variant % 5) * 1.5;
        int samplesPerChord = (int) (RATE * chordLen);
        double[] ratios = {1.0, 1.25, 1.5, 2.0, 2.5};
        double[] phases = new double[5];
        double[] amps = new double[5];

        for (int i = 0; i < total; i++) {
            int chord = (i / samplesPerChord) % roots.length;
            int posInChord = i % samplesPerChord;
            double envelope = 0.55 + 0.45 * Math.sin(Math.PI * posInChord / samplesPerChord);
            double freq = base * Math.pow(2, roots[chord] / 12.0);
            double v = 0;
            for (int k = 0; k < ratios.length; k++) {
                phases[k] += freq * ratios[k] / RATE;
                double a = 0.22 / (k + 1);
                v += sin(phases[k]) * a;
                if (k == 4) v += sin(phases[k] * 1.003) * a * 0.5;
            }
            // slow wind layer
            double wind = sin(i / (double) RATE * 0.07 + variant) * 0.012;
            v = v * envelope + wind;
            // soft pad: gentle tremolo
            v *= 0.92 + 0.08 * sin(i / (double) RATE * 0.35);
            int s = (int) (v * 12000);
            if (s > 32767) s = 32767;
            if (s < -32768) s = -32768;
            out[i] = (short) s;
        }
        write(dir, name, out);
    }

    private static void effects(File dir) throws Exception {
        step(dir, "step", 0.16, 160);
        step(dir, "break", 0.22, 90);
        step(dir, "place", 0.14, 220);
        toneEffect(dir, "click", 0.06, 880, 0.25);
        toneEffect(dir, "hurt", 0.28, 220, 0.5);
        toneEffect(dir, "splash", 0.3, 420, 0.4);
        toneEffect(dir, "open", 0.16, 520, 0.32);
    }

    private static void step(File dir, String name, double seconds, double freq) throws Exception {
        int n = (int) (RATE * seconds);
        short[] out = new short[n];
        Random rnd = new Random(name.hashCode());
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            ph += (freq * (1 - t * 0.6)) / RATE;
            double noise = rnd.nextDouble() * 2 - 1;
            double v = (sin(ph) * 0.5 + noise * 0.5) * Math.pow(1 - t, 3);
            out[i] = (short) (v * 9000);
        }
        write(dir, name, out);
    }

    private static void toneEffect(File dir, String name, double seconds, double freq, double amp)
            throws Exception {
        int n = (int) (RATE * seconds);
        short[] out = new short[n];
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            ph += (freq * (1 + t * 0.5)) / RATE;
            double v = sin(ph) * Math.pow(1 - t, 2) * amp;
            out[i] = (short) (v * 16000);
        }
        write(dir, name, out);
    }

    private static void write(File dir, String name, short[] data) throws Exception {
        int bytes = data.length * 2;
        byte[] head = new byte[44];
        head[0] = 'R';
        head[1] = 'I';
        head[2] = 'F';
        head[3] = 'F';
        putInt(head, 4, bytes + 36);
        head[8] = 'W';
        head[9] = 'A';
        head[10] = 'V';
        head[11] = 'E';
        head[12] = 'f';
        head[13] = 'm';
        head[14] = 't';
        head[15] = ' ';
        putInt(head, 16, 16);
        head[20] = 1;
        head[22] = 1;
        putInt(head, 24, RATE);
        putInt(head, 28, RATE * 2);
        head[32] = 2;
        head[34] = 16;
        head[36] = 'd';
        head[37] = 'a';
        head[38] = 't';
        head[39] = 'a';
        putInt(head, 40, bytes);
        try (OutputStream o = new FileOutputStream(new File(dir, name + ".wav"))) {
            o.write(head);
            byte[] buf = new byte[bytes];
            for (int i = 0; i < data.length; i++) {
                buf[i * 2] = (byte) (data[i] & 0xFF);
                buf[i * 2 + 1] = (byte) ((data[i] >> 8) & 0xFF);
            }
            o.write(buf);
        }
    }

    private static void putInt(byte[] b, int at, int v) {
        b[at] = (byte) (v & 0xFF);
        b[at + 1] = (byte) ((v >> 8) & 0xFF);
        b[at + 2] = (byte) ((v >> 16) & 0xFF);
        b[at + 3] = (byte) ((v >> 24) & 0xFF);
    }
}
