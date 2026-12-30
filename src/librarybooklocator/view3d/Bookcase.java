package librarybooklocator.view3d;

import java.awt.Color;
import java.util.Random;

public class Bookcase extends Shape3D {

    static final Color WOOD = new Color(0x6E4428);
    static final Color WOOD_DARK = new Color(0x4A2D1A);
    private static final Color BACK_PANEL = new Color(0x2B1A10);
    private static final Color PAGES = new Color(0xE4D9C0);
    private static final Color[] COVERS = {
        new Color(0x7B1E22), new Color(0x1E3A5F), new Color(0x2F5D3A), new Color(0xB8862C),
        new Color(0xD9CCAF), new Color(0x5B3A29), new Color(0x2E6B73), new Color(0x8A3B5C),
        new Color(0x3A3A40), new Color(0xA0522D), new Color(0x4B5D8C), new Color(0x6B7F3A)};
    private static final Color[] LABELS = {new Color(0xD4B46A), new Color(0xEDE3CC), new Color(0x1C1C1C)};

    private static final double DEPTH = 0.6;
    private static final double HEIGHT = 2.5;
    private static final double SHELF = 0.48;
    private static final double BOARD = 0.035;

    private final double frontX;
    private final int facing;
    private final double zFar;
    private final double zNear;
    private final long seed;

    public Bookcase(double frontX, int facing, double zFar, double zNear, long seed) {
        this.frontX = frontX;
        this.facing = facing > 0 ? 1 : -1;
        this.zFar = Math.min(zFar, zNear);
        this.zNear = Math.max(zFar, zNear);
        this.seed = seed;
    }

    private double at(double depth) {
        return frontX - facing * depth;
    }

    @Override
    protected void build() {
        int front = facing > 0 ? RIGHT : LEFT;
        double z0 = zFar;
        double z1 = zNear;
        double middle = (z0 + z1) / 2;

        double back = at(DEPTH - 0.03);
        quad(p(back, 0.1, z0), p(back, 0.1, z1), p(back, HEIGHT, z1), p(back, HEIGHT, z0), p(facing, 0, 0),
                BACK_PANEL, false, 0, false);

        box(at(0), 0, z0, at(DEPTH), 0.10, z1, WOOD_DARK, front, 3, false);
        box(at(0), 0, z0, at(DEPTH), 0.10, z1, WOOD_DARK, TOP, 1, false);
        box(at(-0.03), HEIGHT, z0 - 0.03, at(DEPTH), HEIGHT + 0.12, z1 + 0.03, WOOD,
                front | FRONT | BACK, 3, false);
        box(at(-0.03), HEIGHT, z0 - 0.03, at(DEPTH), HEIGHT + 0.12, z1 + 0.03, WOOD, TOP | BOTTOM, 1, false);
        for (int level = 1; level <= 4; level++) {
            double top = 0.10 + level * SHELF;
            box(at(0), top - BOARD, z0, at(DEPTH - 0.03), top, z1, WOOD, front, 3, false);
            box(at(0), top - BOARD, z0, at(DEPTH - 0.03), top, z1, WOOD, TOP | BOTTOM, 1, false);
        }
        box(at(0), 0, z0, at(DEPTH), HEIGHT, z0 + 0.05, WOOD, front, 3, false);
        box(at(0), 0, z0, at(DEPTH), HEIGHT, z0 + 0.05, WOOD, FRONT | BACK, 2, false);
        box(at(0), 0, z1 - 0.05, at(DEPTH), HEIGHT, z1, WOOD, front, 3, false);
        box(at(0), 0, z1 - 0.05, at(DEPTH), HEIGHT, z1, WOOD, FRONT | BACK, 2, false);
        box(at(0), 0.1, middle - 0.02, at(DEPTH - 0.03), HEIGHT, middle + 0.02, WOOD, front, 3, false);
        box(at(0), 0.1, middle - 0.02, at(DEPTH - 0.03), HEIGHT, middle + 0.02, WOOD, FRONT | BACK, 2, false);

        Random random = new Random(seed);
        for (int level = 0; level < 5; level++) {
            double base = 0.10 + level * SHELF;
            fill(random, base, z0 + 0.05, middle - 0.02);
            fill(random, base, middle + 0.02, z1 - 0.05);
        }
    }

    private void fill(Random random, double base, double start, double end) {
        double room = SHELF - BOARD - 0.03;
        double z = start + random.nextDouble() * 0.02;
        while (true) {
            double width = 0.06 + random.nextDouble() * 0.07;
            if (z + width > end - 0.004) {
                return;
            }
            if (random.nextDouble() < 0.05) {
                z += 0.08 + random.nextDouble() * 0.16;
                continue;
            }
            double height = Math.min(0.25 + random.nextDouble() * 0.16, room);
            double spine = 0.025 + random.nextDouble() * 0.03;
            Color cover = shade(COVERS[random.nextInt(COVERS.length)], 0.86 + random.nextDouble() * 0.24);
            double xs = at(spine);
            double xb = at(0.5);
            double top = base + height;

            Face face = quad(p(xs, base, z), p(xs, base, z + width), p(xs, top, z + width), p(xs, top, z),
                    p(facing, 0, 0), cover, false, 2, false);
            Color side = shade(cover, 0.8);
            quad(p(xs, base, z), p(xb, base, z), p(xb, top, z), p(xs, top, z), p(0, 0, -1), side, false, 2, true);
            quad(p(xs, base, z + width), p(xs, top, z + width), p(xb, top, z + width), p(xb, base, z + width),
                    p(0, 0, 1), side, false, 2, true);
            if (top < 1.6) {
                quad(p(xs, top, z), p(xb, top, z), p(xb, top, z + width), p(xs, top, z + width), p(0, 1, 0),
                        PAGES, false, 2, true);
            }
            if (random.nextDouble() < 0.35) {
                double xl = at(spine - 0.003);
                double y0 = base + height * 0.68;
                double y1 = base + height * 0.80;
                Face label = quad(p(xl, y0, z), p(xl, y0, z + width), p(xl, y1, z + width), p(xl, y1, z),
                        p(facing, 0, 0), LABELS[random.nextInt(LABELS.length)], false, 2, true);
                label.anchor = face;
            }
            z += width + 0.002;
        }
    }

    static Color shade(Color c, double k) {
        return new Color((int) Math.min(255, c.getRed() * k), (int) Math.min(255, c.getGreen() * k),
                (int) Math.min(255, c.getBlue() * k));
    }
}
