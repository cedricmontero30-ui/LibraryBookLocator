package librarybooklocator.view3d;

import java.awt.Color;

public class ReadingTable extends Shape3D {

    static final Color OAK = new Color(0x9C6B42);

    private final double x;
    private final double z;

    public ReadingTable(double x, double z) {
        this.x = x;
        this.z = z;
    }

    @Override
    protected void build() {
        box(x - 1.1, 0.74, z - 0.55, x + 1.1, 0.80, z + 0.55, OAK, ALL, 2, false);
        for (int i = -1; i <= 1; i += 2) {
            for (int k = -1; k <= 1; k += 2) {
                double lx = x + i * 0.98;
                double lz = z + k * 0.43;
                box(lx - 0.04, 0, lz - 0.04, lx + 0.04, 0.74, lz + 0.04, Bookcase.WOOD_DARK,
                        ALL - TOP - BOTTOM, 2, true);
            }
        }
    }
}
