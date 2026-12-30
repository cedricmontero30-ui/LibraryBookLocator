package librarybooklocator.view3d;

import java.awt.Color;

public class Tile extends Shape3D {

    private final Vec3[] corners;
    private final Vec3 normal;
    private final Color color;

    protected Tile(Vec3[] corners, Vec3 normal, Color color) {
        this.corners = corners.clone();
        this.normal = normal;
        this.color = color;
    }

    public static Tile floor(double x0, double z0, double x1, double z1, double y, Color color) {
        return new Tile(horizontal(x0, z0, x1, z1, y), p(0, 1, 0), color);
    }

    public static Tile ceiling(double x0, double z0, double x1, double z1, double y, Color color) {
        return new Tile(horizontal(x0, z0, x1, z1, y), p(0, -1, 0), color);
    }

    public static Tile wallX(double x, double z0, double z1, double y0, double y1, boolean facingPlusX, Color color) {
        return new Tile(alongX(x, z0, z1, y0, y1), p(facingPlusX ? 1 : -1, 0, 0), color);
    }

    public static Tile wallZ(double z, double x0, double x1, double y0, double y1, boolean facingPlusZ, Color color) {
        return new Tile(alongZ(z, x0, x1, y0, y1), p(0, 0, facingPlusZ ? 1 : -1), color);
    }

    protected static Vec3[] horizontal(double x0, double z0, double x1, double z1, double y) {
        return new Vec3[] {p(x0, y, z0), p(x1, y, z0), p(x1, y, z1), p(x0, y, z1)};
    }

    protected static Vec3[] alongX(double x, double z0, double z1, double y0, double y1) {
        return new Vec3[] {p(x, y0, z0), p(x, y0, z1), p(x, y1, z1), p(x, y1, z0)};
    }

    protected static Vec3[] alongZ(double z, double x0, double x1, double y0, double y1) {
        return new Vec3[] {p(x0, y0, z), p(x1, y0, z), p(x1, y1, z), p(x0, y1, z)};
    }

    protected boolean glowing() {
        return false;
    }

    protected final Vec3 centre() {
        double x = 0;
        double y = 0;
        double z = 0;
        for (Vec3 c : corners) {
            x += c.x();
            y += c.y();
            z += c.z();
        }
        return p(x / corners.length, y / corners.length, z / corners.length);
    }

    protected final Vec3 normal() {
        return normal;
    }

    @Override
    protected void build() {
        quad(corners[0], corners[1], corners[2], corners[3], normal, color, glowing(), 1, false);
    }
}
