package librarybooklocator.view3d;

import java.awt.Color;

public class Lamp extends Block {

    private final Color glow;
    private final double strength;
    private final double range;

    public Lamp(double x, double bottom, double z, double width, double height, Color shade, Color glow,
                double strength, double range) {
        super(x - width / 2, bottom, z - width / 2, x + width / 2, bottom + height, z + width / 2, shade);
        this.glow = glow;
        this.strength = strength;
        this.range = range;
    }

    @Override
    protected void build() {
        box(x0, y0, z0, x1, y1, z1, color, ALL - BOTTOM, 2, false);
        quad(p(x0, y0, z0), p(x1, y0, z0), p(x1, y0, z1), p(x0, y0, z1), p(0, -1, 0), glow, true, 2, false);
    }

    private Vec3 underside() {
        return p((x0 + x1) / 2, y0, (z0 + z1) / 2);
    }

    @Override
    public Light light() {
        return new Light(underside().plus(p(0, -0.15, 0)), strength, range, glow);
    }

    @Override
    public Halo halo() {
        return new Halo(underside(), Math.max(0.35, (x1 - x0) * 1.9), glow, 0.55f);
    }
}
