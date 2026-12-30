package librarybooklocator.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.util.function.Supplier;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import librarybooklocator.view3d.CameraPose;
import librarybooklocator.view3d.Easing;
import librarybooklocator.view3d.LibraryScene;
import librarybooklocator.view3d.Motion;
import librarybooklocator.view3d.Scene3D;
import librarybooklocator.view3d.SceneView;

final class TransitionLayer extends JComponent {

    private static final long serialVersionUID = 1L;

    private final transient Supplier<Component> page;
    private final transient Scene3D scene = LibraryScene.get();
    private transient BufferedImage oldPage;
    private transient BufferedImage newPage;
    private transient Component arriving;
    private transient CameraPose from;
    private transient CameraPose to;
    private transient Runnable done;
    private transient BufferedImage frame;
    private long start;
    private int millis;
    private final Timer timer = new Timer(15, e -> step());

    TransitionLayer(Supplier<Component> page) {
        this.page = page;
        setOpaque(false);
        MouseAdapter ignore = new MouseAdapter() {
        };
        addMouseListener(ignore);
        addMouseMotionListener(ignore);
        addMouseWheelListener(ignore);
    }

    void play(BufferedImage oldImage, Component arrivingPage, CameraPose fromPose, CameraPose toPose,
              int durationMillis, Runnable whenDone) {
        finish();
        oldPage = oldImage;
        arriving = arrivingPage;
        newPage = null;
        from = fromPose;
        to = toPose;
        millis = durationMillis;
        done = whenDone;
        start = Motion.now();
        setVisible(true);
        timer.start();
        repaint();
    }

    void finish() {
        if (timer.isRunning()) {
            timer.stop();
            end();
        }
    }

    private void step() {
        if (Motion.progress(start, millis) >= 1) {
            timer.stop();
            end();
        } else {
            repaint();
        }
    }

    private void end() {
        setVisible(false);
        oldPage = null;
        newPage = null;
        arriving = null;
        Runnable finished = done;
        done = null;
        if (finished != null) {
            finished.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Component target = page.get();
        if (target == null || target.getParent() == null || from == null) {
            return;
        }
        Rectangle area = SwingUtilities.convertRectangle(target.getParent(), target.getBounds(), this);
        if (area.width <= 0 || area.height <= 0) {
            return;
        }
        double t = Motion.progress(start, millis);

        CameraPose pose = from.toward(to, Easing.SMOOTH.apply(Motion.phase(t, 0.04, 0.94)));
        if (frame == null || frame.getWidth() != area.width || frame.getHeight() != area.height) {
            frame = new BufferedImage(area.width, area.height, BufferedImage.TYPE_INT_RGB);
        }
        Graphics2D image = frame.createGraphics();
        scene.render(image, area.width, area.height, pose);
        image.dispose();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.clipRect(area.x, area.y, area.width, area.height);
        g2.drawImage(frame, area.x, area.y, null);
        SceneView.paintVignette(g2, area.x, area.y, area.width, area.height);

        if (oldPage != null) {
            double k = Easing.SPEED_UP.apply(Motion.phase(t, 0, 0.36));
            if (k < 1) {
                drawPage(g2, oldPage, area, 1 + 0.24 * k, 1 - k, false);
            }
        }
        if (arriving != null) {
            double k = Easing.SLOW_DOWN.apply(Motion.phase(t, oldPage != null ? 0.5 : 0.42, 1));
            if (k > 0) {
                if (newPage == null) {
                    newPage = MovingTabs.picture(arriving);
                }
                drawPage(g2, newPage, area, 0.82 + 0.18 * k, k, k < 1);
            }
        }
        g2.dispose();
    }

    private static void drawPage(Graphics2D g, BufferedImage picture, Rectangle area, double scale, double alpha,
                                 boolean shadow) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = (int) Math.round(area.width * scale);
        int h = (int) Math.round(area.height * scale);
        int x = (int) Math.round(area.getCenterX() - w / 2.0);
        int y = (int) Math.round(area.getCenterY() - h / 2.0);
        float a = (float) Math.max(0, Math.min(1, alpha));
        if (shadow) {
            for (int i = 6; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, (int) (16 * a)));
                g2.fillRoundRect(x - i * 3, y - i * 3 + 10, w + i * 6, h + i * 6, 20 + i * 6, 20 + i * 6);
            }
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
        g2.drawImage(picture, x, y, w, h, null);
        g2.dispose();
    }
}
