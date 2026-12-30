package librarybooklocator.view3d;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SceneView extends JComponent {

    private static final long serialVersionUID = 1L;
    private static BufferedImage vignette;

    private final transient Scene3D scene;
    private transient CameraPose pose;
    private transient CameraPose from;
    private transient CameraPose to;
    private transient Easing easing = Easing.SMOOTH;
    private transient Runnable arrive;
    private long start;
    private int millis;
    private boolean drifting;
    private long driftStart;
    private final Timer timer = new Timer(15, e -> tick());
    private transient BufferedImage frame;

    public SceneView(Scene3D scene, CameraPose start) {
        this.scene = scene;
        this.pose = start;
        setOpaque(true);
    }

    public CameraPose getPose() {
        if (to == null) {
            return pose;
        }
        return from.toward(to, easing.apply(Motion.progress(start, millis)));
    }

    public void setPose(CameraPose newPose) {
        pose = newPose;
        to = null;
        arrive = null;
        repaint();
    }

    public void flyTo(CameraPose target, int flightMillis, Easing curve, Runnable whenThere) {
        if (!Motion.on() || flightMillis <= 0) {
            setPose(target);
            if (whenThere != null) {
                SwingUtilities.invokeLater(whenThere);
            }
            return;
        }
        from = getPose();
        to = target;
        millis = flightMillis;
        easing = curve;
        arrive = whenThere;
        start = Motion.now();
        timer.start();
    }

    public void setDrifting(boolean on) {
        boolean wanted = on && Motion.on();
        if (wanted && !drifting) {
            driftStart = Motion.now();
        }
        drifting = wanted;
        if (drifting && isDisplayable()) {
            timer.start();
        }
    }

    private void tick() {
        if (to != null && Motion.progress(start, millis) >= 1) {
            pose = to;
            to = null;
            Runnable done = arrive;
            arrive = null;
            if (done != null) {
                done.run();
            }
        }
        if (to == null && !drifting) {
            timer.stop();
        }
        repaint();
    }

    private CameraPose shownPose() {
        CameraPose shown = getPose();
        if (drifting) {
            double t = (Motion.now() - driftStart) / 1e9;
            double k = Math.min(1, t / 2.5);
            shown = shown.shifted(k * 0.22 * Math.sin(t * 0.45), k * 0.06 * Math.sin(t * 0.7),
                    k * 0.18 * Math.sin(t * 0.31), k * 0.016 * Math.sin(t * 0.37), k * 0.008 * Math.sin(t * 0.53));
        }
        return shown;
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (frame == null || frame.getWidth() != w || frame.getHeight() != h) {
            frame = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        }
        Graphics2D image = frame.createGraphics();
        scene.render(image, w, h, shownPose());
        image.dispose();
        g.drawImage(frame, 0, 0, null);
        Graphics2D overlay = (Graphics2D) g.create();
        paintOverlay(overlay, w, h);
        overlay.dispose();
    }

    protected void paintOverlay(Graphics2D g, int w, int h) {
        paintVignette(g, 0, 0, w, h);
    }

    public static void paintVignette(Graphics2D g, int x, int y, int w, int h) {
        if (vignette == null) {
            int size = 256;
            vignette = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D v = vignette.createGraphics();
            v.setPaint(new RadialGradientPaint(new Point2D.Double(size / 2.0, size / 2.0), size * 0.72f,
                    new float[] {0f, 0.55f, 1f},
                    new Color[] {new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), new Color(8, 6, 10, 150)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            v.fillRect(0, 0, size, size);
            v.dispose();
        }
        g.drawImage(vignette, x, y, w, h, null);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (drifting || to != null) {
            timer.start();
        }
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }
}
