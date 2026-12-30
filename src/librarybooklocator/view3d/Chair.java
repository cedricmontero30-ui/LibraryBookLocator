package librarybooklocator.view3d;

public class Chair extends Shape3D {

    private final double x;
    private final double z;
    private final int facing;

    public Chair(double x, double z, int facing) {
        this.x = x;
        this.z = z;
        this.facing = facing > 0 ? 1 : -1;
    }

    @Override
    protected void build() {
        box(x - 0.23, 0.44, z - 0.22, x + 0.23, 0.50, z + 0.22, Bookcase.WOOD, ALL, 2, false);
        double backZ = z - facing * 0.2;
        box(x - 0.23, 0.50, backZ - 0.03, x + 0.23, 0.98, backZ + 0.03, Bookcase.WOOD, ALL - BOTTOM, 2, false);
        for (int i = -1; i <= 1; i += 2) {
            for (int k = -1; k <= 1; k += 2) {
                double lx = x + i * 0.19;
                double lz = z + k * 0.18;
                box(lx - 0.025, 0, lz - 0.025, lx + 0.025, 0.44, lz + 0.025, Bookcase.WOOD_DARK,
                        ALL - TOP - BOTTOM, 2, true);
            }
        }
    }
}
