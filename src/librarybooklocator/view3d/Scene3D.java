package librarybooklocator.view3d;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class Scene3D {

    public static final int FLOOR = 0;
    public static final int WALLS = 1;
    public static final int CEILING = 2;
    public static final int OBJECTS = 3;

    private static final double FIELD_OF_VIEW = 54;
    private static final double NEAR = 0.08;
    private static final double DETAIL_DISTANCE = 14;

    private final List<Face> faces = new ArrayList<>();
    private final List<Light> lights = new ArrayList<>();
    private final List<Halo> halos = new ArrayList<>();
    private double[] groupX = new double[256];
    private double[] groupY = new double[256];
    private double[] groupZ = new double[256];
    private double[] groupNudge = new double[256];
    private double[] groupDepth = new double[256];
    private int groups;

    private Color skyTop = new Color(0x10162A);
    private Color skyBottom = new Color(0x3B2C2A);
    private int fogRgb = 0x231C1F;
    private double fogNear = 8;
    private double fogFar = 46;
    private double ambient = 0.33;
    private Color ambientTint = new Color(0xFFF2E8);

    private Drawn[] drawn = new Drawn[0];
    private final double[] vx = new double[8];
    private final double[] vy = new double[8];
    private final double[] vd = new double[8];
    private final double[] clipX = new double[8];
    private final double[] clipY = new double[8];
    private final double[] clipD = new double[8];
    private final Map<Integer, BufferedImage> haloSprites = new HashMap<>();

    private static final class Drawn {
        final int[] xs = new int[8];
        final int[] ys = new int[8];
        int n;
        int layer;
        int group;
        int priority;
        double groupDepth;
        double depth;
        int rgb;
        boolean large;
    }

    private static final Comparator<Drawn> ORDER = (a, b) -> {
        if (a.layer != b.layer) {
            return a.layer - b.layer;
        }
        if (a.layer == OBJECTS) {
            if (a.groupDepth != b.groupDepth) {
                return Double.compare(b.groupDepth, a.groupDepth);
            }
            if (a.group != b.group) {
                return a.group - b.group;
            }
            if (a.priority != b.priority) {
                return a.priority - b.priority;
            }
        }
        return Double.compare(b.depth, a.depth);
    };

    public void setAtmosphere(Color skyTop, Color skyBottom, Color fog, double fogNear, double fogFar,
                              double ambient, Color ambientTint) {
        this.skyTop = skyTop;
        this.skyBottom = skyBottom;
        this.fogRgb = fog.getRGB() & 0xFFFFFF;
        this.fogNear = fogNear;
        this.fogFar = fogFar;
        this.ambient = ambient;
        this.ambientTint = ambientTint;
    }

    public void add(Shape3D shape) {
        add(shape, OBJECTS);
    }

    public void add(Shape3D shape, int layer) {
        List<Face> list = shape.faces();
        if (list.isEmpty()) {
            return;
        }
        if (groups == groupX.length) {
            int size = groups * 2;
            groupX = Arrays.copyOf(groupX, size);
            groupY = Arrays.copyOf(groupY, size);
            groupZ = Arrays.copyOf(groupZ, size);
            groupNudge = Arrays.copyOf(groupNudge, size);
            groupDepth = Arrays.copyOf(groupDepth, size);
        }
        int group = groups++;
        double sx = 0;
        double sy = 0;
        double sz = 0;
        for (Face face : list) {
            face.layer = layer;
            face.group = group;
            sx += face.cx;
            sy += face.cy;
            sz += face.cz;
            faces.add(face);
        }
        groupX[group] = sx / list.size();
        groupY[group] = sy / list.size();
        groupZ[group] = sz / list.size();
        groupNudge[group] = shape.nudge();
        Light light = shape.light();
        if (light != null) {
            lights.add(light);
        }
        Halo halo = shape.halo();
        if (halo != null) {
            halos.add(halo);
        }
    }

    public void addLight(Light light) {
        lights.add(light);
    }

    public int faceCount() {
        return faces.size();
    }

    public void finish() {
        Random noise = new Random(7);
        double ar = ambient * ambientTint.getRed() / 255.0;
        double ag = ambient * ambientTint.getGreen() / 255.0;
        double ab = ambient * ambientTint.getBlue() / 255.0;
        for (Face face : faces) {
            if (face.glows) {
                face.rgb = face.color.getRGB() & 0xFFFFFF;
                continue;
            }
            double sky = 0.07 * face.ny;
            double r = ar + sky;
            double g = ag + sky;
            double b = ab + sky;
            for (Light light : lights) {
                Vec3 at = light.position();
                double lx = at.x() - face.cx;
                double ly = at.y() - face.cy;
                double lz = at.z() - face.cz;
                double d2 = lx * lx + ly * ly + lz * lz;
                double facing = (face.nx * lx + face.ny * ly + face.nz * lz) / Math.sqrt(d2);
                if (facing <= 0) {
                    continue;
                }
                double k = light.strength() * facing / (1 + d2 / (light.range() * light.range()));
                r += k * light.tint().getRed() / 255.0;
                g += k * light.tint().getGreen() / 255.0;
                b += k * light.tint().getBlue() / 255.0;
            }
            double vary = 0.95 + noise.nextDouble() * 0.1;
            face.rgb = rgb(face.color.getRed() * soften(r) * vary, face.color.getGreen() * soften(g) * vary,
                    face.color.getBlue() * soften(b) * vary);
        }
        if (drawn.length < faces.size()) {
            drawn = new Drawn[faces.size()];
            for (int i = 0; i < drawn.length; i++) {
                drawn[i] = new Drawn();
            }
        }
    }

    public void render(Graphics2D g, int w, int h, CameraPose camera) {
        if (w <= 0 || h <= 0) {
            return;
        }
        g.setPaint(new GradientPaint(0, 0, skyTop, 0, h, skyBottom));
        g.fillRect(0, 0, w, h);

        double px = camera.x();
        double py = camera.y();
        double pz = camera.z();
        double cosY = Math.cos(camera.yaw());
        double sinY = Math.sin(camera.yaw());
        double cosP = Math.cos(camera.pitch());
        double sinP = Math.sin(camera.pitch());
        double focal = h * 0.5 / Math.tan(Math.toRadians(FIELD_OF_VIEW) / 2);
        double midX = w * 0.5;
        double midY = h * 0.5;

        for (int i = 0; i < groups; i++) {
            double dx = groupX[i] - px;
            double dy = groupY[i] - py;
            double dz = groupZ[i] - pz;
            double z1 = dx * sinY + dz * cosY;
            groupDepth[i] = -(-dy * sinP + z1 * cosP) + groupNudge[i];
        }

        int count = 0;
        for (Face face : faces) {
            if ((px - face.cx) * face.nx + (py - face.cy) * face.ny + (pz - face.cz) * face.nz <= 0) {
                continue;
            }
            int n = face.x.length;
            int behind = 0;
            double sum = 0;
            for (int k = 0; k < n; k++) {
                double dx = face.x[k] - px;
                double dy = face.y[k] - py;
                double dz = face.z[k] - pz;
                double x1 = dx * cosY - dz * sinY;
                double z1 = dx * sinY + dz * cosY;
                vx[k] = x1;
                vy[k] = dy * cosP + z1 * sinP;
                vd[k] = -(-dy * sinP + z1 * cosP);
                sum += vd[k];
                if (vd[k] < NEAR) {
                    behind++;
                }
            }
            if (behind == n) {
                continue;
            }
            double depth = face.anchor == face ? sum / n : depthOf(face.anchor, px, py, pz, cosY, sinY, cosP, sinP) - 0.001;
            if (face.detail && depth > DETAIL_DISTANCE) {
                continue;
            }
            double[] xs = vx;
            double[] ys = vy;
            double[] ds = vd;
            if (behind > 0) {
                n = clip(n);
                xs = clipX;
                ys = clipY;
                ds = clipD;
                if (n < 3) {
                    continue;
                }
            }
            Drawn d = drawn[count];
            int minX = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int minY = Integer.MAX_VALUE;
            int maxY = Integer.MIN_VALUE;
            for (int k = 0; k < n; k++) {
                int sx = screen(midX + focal * xs[k] / ds[k]);
                int sy = screen(midY - focal * ys[k] / ds[k]);
                d.xs[k] = sx;
                d.ys[k] = sy;
                minX = Math.min(minX, sx);
                maxX = Math.max(maxX, sx);
                minY = Math.min(minY, sy);
                maxY = Math.max(maxY, sy);
            }
            if (maxX < 0 || minX > w || maxY < 0 || minY > h) {
                continue;
            }
            d.n = n;
            d.layer = face.layer;
            d.group = face.group;
            d.priority = face.priority;
            d.groupDepth = groupDepth[face.group];
            d.depth = depth;
            d.rgb = fogged(face.rgb, depth, face.glows);
            d.large = (long) (maxX - minX) * (maxY - minY) > 250;
            count++;
        }

        Arrays.sort(drawn, 0, count, ORDER);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int lastRgb = -1;
        for (int i = 0; i < count; i++) {
            Drawn d = drawn[i];
            if (d.rgb != lastRgb) {
                g.setColor(new Color(d.rgb));
                lastRgb = d.rgb;
            }
            g.fillPolygon(d.xs, d.ys, d.n);
            if (d.large) {
                g.drawPolygon(d.xs, d.ys, d.n);
            }
        }
        paintHalos(g, w, h, px, py, pz, cosY, sinY, cosP, sinP, focal, midX, midY);
    }

    private void paintHalos(Graphics2D g, int w, int h, double px, double py, double pz, double cosY, double sinY,
                            double cosP, double sinP, double focal, double midX, double midY) {
        Composite before = g.getComposite();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        for (Halo halo : halos) {
            Vec3 at = halo.position();
            double dx = at.x() - px;
            double dy = at.y() - py;
            double dz = at.z() - pz;
            double x1 = dx * cosY - dz * sinY;
            double z1 = dx * sinY + dz * cosY;
            double y2 = dy * cosP + z1 * sinP;
            double d = -(-dy * sinP + z1 * cosP);
            if (d < 0.4) {
                continue;
            }
            int r = (int) (halo.radius() * focal / d);
            if (r < 3) {
                continue;
            }
            int sx = screen(midX + focal * x1 / d);
            int sy = screen(midY - focal * y2 / d);
            if (sx + r < 0 || sx - r > w || sy + r < 0 || sy - r > h) {
                continue;
            }
            float alpha = (float) (halo.strength() * (1 - 0.75 * fog(d)));
            if (alpha <= 0.01f) {
                continue;
            }
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, alpha)));
            g.drawImage(sprite(halo.color()), sx - r, sy - r, 2 * r, 2 * r, null);
        }
        g.setComposite(before);
    }

    private BufferedImage sprite(Color color) {
        return haloSprites.computeIfAbsent(color.getRGB(), key -> {
            int size = 128;
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            Color clear = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
            Color soft = new Color(color.getRed(), color.getGreen(), color.getBlue(), 80);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(size / 2.0, size / 2.0), size / 2f,
                    new float[] {0f, 0.22f, 1f}, new Color[] {color, soft, clear},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g.fillRect(0, 0, size, size);
            g.dispose();
            return image;
        });
    }

    private double depthOf(Face face, double px, double py, double pz, double cosY, double sinY, double cosP,
                           double sinP) {
        double sum = 0;
        for (int k = 0; k < face.x.length; k++) {
            double dx = face.x[k] - px;
            double dy = face.y[k] - py;
            double dz = face.z[k] - pz;
            double z1 = dx * sinY + dz * cosY;
            sum += -(-dy * sinP + z1 * cosP);
        }
        return sum / face.x.length;
    }

    private int clip(int n) {
        int m = 0;
        for (int k = 0; k < n; k++) {
            int next = (k + 1) % n;
            boolean inside = vd[k] >= NEAR;
            boolean nextInside = vd[next] >= NEAR;
            if (inside) {
                clipX[m] = vx[k];
                clipY[m] = vy[k];
                clipD[m] = vd[k];
                m++;
            }
            if (inside != nextInside) {
                double t = (NEAR - vd[k]) / (vd[next] - vd[k]);
                clipX[m] = vx[k] + t * (vx[next] - vx[k]);
                clipY[m] = vy[k] + t * (vy[next] - vy[k]);
                clipD[m] = NEAR;
                m++;
            }
        }
        return m;
    }

    private static double soften(double light) {
        return 1.5 * light / (1 + 0.5 * light);
    }

    private double fog(double depth) {
        return Math.max(0, Math.min(1, (depth - fogNear) / (fogFar - fogNear)));
    }

    private int fogged(int rgb, double depth, boolean glows) {
        double f = fog(depth);
        if (glows) {
            f *= 0.35;
        }
        if (f <= 0) {
            return rgb;
        }
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        int fr = (fogRgb >> 16) & 255;
        int fg = (fogRgb >> 8) & 255;
        int fb = fogRgb & 255;
        return rgb(r + (fr - r) * f, g + (fg - g) * f, b + (fb - b) * f);
    }

    private static int screen(double v) {
        return (int) Math.floor(Math.max(-30000, Math.min(30000, v)) + 0.5);
    }

    private static int rgb(double r, double g, double b) {
        int ri = (int) Math.max(0, Math.min(255, r));
        int gi = (int) Math.max(0, Math.min(255, g));
        int bi = (int) Math.max(0, Math.min(255, b));
        return (ri << 16) | (gi << 8) | bi;
    }
}
