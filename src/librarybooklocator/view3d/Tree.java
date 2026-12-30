package librarybooklocator.view3d;

import java.awt.Color;

public class Tree extends Shape3D {

    private static final Color PLANTER = new Color(0x9C907C);
    private static final Color SOIL = new Color(0x3A2C22);
    private static final Color TRUNK = new Color(0x5A3E2B);
    private static final Color LEAVES = new Color(0x3F6B3A);
    private static final Color LEAVES_LIGHT = new Color(0x55834A);

    private final double x;
    private final double z;

    public Tree(double x, double z) {
        this.x = x;
        this.z = z;
    }

    @Override
    protected void build() {
        box(x - 0.7, 0, z - 0.7, x + 0.7, 0.6, z + 0.7, PLANTER, ALL - TOP - BOTTOM, 2, false);
        box(x - 0.62, 0.55, z - 0.62, x + 0.62, 0.58, z + 0.62, SOIL, TOP, 1, false);
        box(x - 0.09, 0.58, z - 0.09, x + 0.09, 2.0, z + 0.09, TRUNK, ALL - TOP - BOTTOM, 2, false);
        box(x - 0.85, 1.8, z - 0.85, x + 0.85, 2.9, z + 0.85, LEAVES, ALL, 2, false);
        box(x - 0.6, 2.9, z - 0.6, x + 0.6, 3.7, z + 0.6, LEAVES_LIGHT, ALL - BOTTOM, 2, false);
        box(x - 0.32, 3.7, z - 0.32, x + 0.32, 4.15, z + 0.32, LEAVES, ALL - BOTTOM, 2, false);
    }
}
