package librarybooklocator.view3d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Shape3D {

    public static final int RIGHT = 1;
    public static final int LEFT = 2;
    public static final int TOP = 4;
    public static final int BOTTOM = 8;
    public static final int FRONT = 16;
    public static final int BACK = 32;
    public static final int ALL = 63;

    private final List<Face> faces = new ArrayList<>();
    private boolean built;
    private double nudge;

    protected abstract void build();

    public Light light() {
        return null;
    }

    public Halo halo() {
        return null;
    }

    public final Shape3D nudge(double metres) {
        this.nudge = metres;
        return this;
    }

    final double nudge() {
        return nudge;
    }

    final List<Face> faces() {
        if (!built) {
            built = true;
            build();
        }
        return Collections.unmodifiableList(faces);
    }

    protected final Face quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal, Color color,
                              boolean glows, int priority, boolean detail) {
        Face face = new Face(new Vec3[] {a, b, c, d}, normal, color, glows, priority, detail);
        faces.add(face);
        return face;
    }

    protected final void box(double x0, double y0, double z0, double x1, double y1, double z1,
                             Color color, int sides, int priority, boolean detail) {
        double ax = Math.min(x0, x1);
        double bx = Math.max(x0, x1);
        double ay = Math.min(y0, y1);
        double by = Math.max(y0, y1);
        double az = Math.min(z0, z1);
        double bz = Math.max(z0, z1);
        if ((sides & RIGHT) != 0) {
            quad(p(bx, ay, az), p(bx, by, az), p(bx, by, bz), p(bx, ay, bz), p(1, 0, 0), color, false, priority, detail);
        }
        if ((sides & LEFT) != 0) {
            quad(p(ax, ay, az), p(ax, ay, bz), p(ax, by, bz), p(ax, by, az), p(-1, 0, 0), color, false, priority, detail);
        }
        if ((sides & TOP) != 0) {
            quad(p(ax, by, az), p(ax, by, bz), p(bx, by, bz), p(bx, by, az), p(0, 1, 0), color, false, priority, detail);
        }
        if ((sides & BOTTOM) != 0) {
            quad(p(ax, ay, az), p(bx, ay, az), p(bx, ay, bz), p(ax, ay, bz), p(0, -1, 0), color, false, priority, detail);
        }
        if ((sides & FRONT) != 0) {
            quad(p(ax, ay, bz), p(bx, ay, bz), p(bx, by, bz), p(ax, by, bz), p(0, 0, 1), color, false, priority, detail);
        }
        if ((sides & BACK) != 0) {
            quad(p(ax, ay, az), p(ax, by, az), p(bx, by, az), p(bx, ay, az), p(0, 0, -1), color, false, priority, detail);
        }
    }

    protected static Vec3 p(double x, double y, double z) {
        return new Vec3(x, y, z);
    }
}
