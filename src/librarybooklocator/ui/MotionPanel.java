package librarybooklocator.ui;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.Timer;

import librarybooklocator.view3d.Easing;
import librarybooklocator.view3d.Motion;

final class MotionPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private float alpha = 1f;
    private double scale = 1;
    private float fromAlpha;
    private float toAlpha;
    private double fromScale;
    private double toScale;
    private long start;
    private int delay;
    private int millis;
    private transient Easing easing = Easing.SMOOTH;
    private transient Runnable done;
    private transient BufferedImage picture;
    private boolean moving;
    private boolean capturing;
    private final Timer timer = new Timer(15, e -> step());

    MotionPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    void hideNow() {
        alpha = 0;
        repaint();
    }

    void animate(float endAlpha, double startScale, double endScale, int delayMillis, int durationMillis,
                 Easing curve, Runnable whenDone) {
        if (!Motion.on()) {
            alpha = endAlpha;
            scale = 1;
            repaint();
            if (whenDone != null) {
                whenDone.run();
            }
            return;
        }
        fromAlpha = alpha;
        toAlpha = endAlpha;
        fromScale = startScale;
        toScale = endScale;
        delay = delayMillis;
        millis = durationMillis;
        easing = curve;
        done = whenDone;
        start = Motion.now();
        picture = takePicture();
        moving = true;
        scale = startScale;
        timer.start();
        repaint();
    }

    private void step() {
        double t = Motion.progress(start + delay * 1_000_000L, millis);
        double k = easing.apply(t);
        alpha = (float) (fromAlpha + (toAlpha - fromAlpha) * k);
        scale = fromScale + (toScale - fromScale) * k;
        if (t >= 1) {
            timer.stop();
            moving = false;
            picture = null;
            scale = 1;
            alpha = toAlpha;
            Runnable finished = done;
            done = null;
            if (finished != null) {
                finished.run();
            }
        }
        repaint();
    }

    private BufferedImage takePicture() {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        capturing = true;
        try {
            paint(g);
        } finally {
            capturing = false;
            g.dispose();
        }
        return image;
    }

    @Override
    protected boolean isPaintingOrigin() {
        return moving || alpha < 1f;
    }

    @Override
    public void paint(Graphics g) {
        if (capturing || (!moving && alpha >= 1f)) {
            super.paint(g);
            return;
        }
        if (alpha <= 0.002f || picture == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double cx = getWidth() / 2.0;
        double cy = getHeight() / 2.0;
        g2.translate(cx, cy);
        g2.scale(scale, scale);
        g2.translate(-cx, -cy);
        g2.drawImage(picture, 0, 0, null);
        g2.dispose();
    }
}
