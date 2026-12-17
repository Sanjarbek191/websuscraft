package websuscraft;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Starts WebsusCraft, the Java edition. */
public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[0].equals("--shot")) {
            int ql = args.length >= 3 ? Integer.parseInt(args[2]) : 1;
            Shot.write(args[1], ql);
            return;
        }
        if (args.length >= 1 && args[0].equals("--bench")) {
            Bench.run(args.length >= 2 ? args[1] : "bench");
            return;
        }
        System.setProperty("sun.java2d.opengl", "false");
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("WebsusCraft - Java nashri " + Game.VERSION);
            Game game = new Game();
            game.fullscreenAction = () -> toggleFullscreen(frame);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    game.saveOnExit();
                }
            });
            frame.setContentPane(game);
            frame.setMinimumSize(new Dimension(Game.RW, Game.RH));
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            int w = Math.min(1600, (int) (screen.width * 0.85));
            int h = Math.min(900, (int) (screen.height * 0.85));
            frame.setPreferredSize(new Dimension(w, h));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
            game.start();
            game.requestFocusInWindow();
        });
    }

    /** F11 and the settings button both use this. */
    private static void toggleFullscreen(JFrame frame) {
        if (GraphicsEnvironment.isHeadless()) return;
        if (!frame.isUndecorated()) {
            frame.dispose();
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        } else {
            frame.dispose();
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            int w = Math.min(1600, (int) (screen.width * 0.85));
            int h = Math.min(900, (int) (screen.height * 0.85));
            frame.setSize(w, h);
            Rectangle r = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            frame.setLocation(r.x + (r.width - w) / 2, r.y + (r.height - h) / 2);
            frame.setVisible(true);
        }
        frame.requestFocus();
    }
}
