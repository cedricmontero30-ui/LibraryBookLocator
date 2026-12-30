package librarybooklocator.view3d;

import java.awt.Color;

public class WindowPane extends Tile {

    private final double haloRadius;
    private final Color color;

    public static WindowPane onWallX(double x, double z0, double z1, double y0, double y1, boolean facingPlusX,
                                     Color color) {
        return new WindowPane(alongX(x, z0, z1, y0, y1), p(facingPlusX ? 1 : -1, 0, 0), color, 0);
    }

    public static WindowPane onWallZ(double z, double x0, double x1, double y0, double y1, boolean facingPlusZ,
                                     Color color, double haloRadius) {
        return new WindowPane(alongZ(z, x0, x1, y0, y1), p(0, 0, facingPlusZ ? 1 : -1), color, haloRadius);
    }

    private WindowPane(Vec3[] corners, Vec3 normal, Color color, double haloRadius) {
        super(corners, normal, color);
        this.color = color;
        this.haloRadius = haloRadius;
    }

    @Override
    protected boolean glowing() {
        return true;
    }

    @Override
    public Halo halo() {
        if (haloRadius <= 0) {
            return null;
        }
        return new Halo(centre().plus(normal().times(0.3)), haloRadius, color, 0.42f);
    }
}
