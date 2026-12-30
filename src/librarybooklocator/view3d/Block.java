package librarybooklocator.view3d;

import java.awt.Color;

public class Block extends Shape3D {

    protected final double x0;
    protected final double y0;
    protected final double z0;
    protected final double x1;
    protected final double y1;
    protected final double z1;
    protected final Color color;
    private final int sides;

    public Block(double x0, double y0, double z0, double x1, double y1, double z1, Color color) {
        this(x0, y0, z0, x1, y1, z1, color, ALL);
    }

    public Block(double x0, double y0, double z0, double x1, double y1, double z1, Color color, int sides) {
        this.x0 = Math.min(x0, x1);
        this.y0 = Math.min(y0, y1);
        this.z0 = Math.min(z0, z1);
        this.x1 = Math.max(x0, x1);
        this.y1 = Math.max(y0, y1);
        this.z1 = Math.max(z0, z1);
        this.color = color;
        this.sides = sides;
    }

    @Override
    protected void build() {
        box(x0, y0, z0, x1, y1, z1, color, sides, 2, false);
    }
}
