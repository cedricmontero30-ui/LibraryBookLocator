package librarybooklocator.view3d;

import java.awt.Color;

public class Desk extends Shape3D {

    private static final Color SCREEN = new Color(0xBFD8F2);
    private static final Color DARK = new Color(0x22252B);

    private final double x;
    private final double z;

    public Desk(double x, double z) {
        this.x = x;
        this.z = z;
    }

    @Override
    protected void build() {
        Color oak = ReadingTable.OAK;
        Color body = Bookcase.WOOD_DARK;
        box(x - 2.6, 0, z - 0.4, x + 2.6, 1.02, z + 0.4, body, ALL - TOP - BOTTOM, 2, false);
        box(x - 2.7, 1.02, z - 0.5, x + 2.7, 1.08, z + 0.5, oak, ALL, 2, false);
        for (int side = -1; side <= 1; side += 2) {
            double inner = x + side * 2.6;
            double outer = x + side * 3.3;
            box(inner, 0, z + 0.4, outer, 1.02, z + 1.4, body, ALL - TOP - BOTTOM, 2, false);
            box(inner - side * 0.1, 1.02, z + 0.4, outer + side * 0.1, 1.08, z + 1.5, oak, ALL, 2, false);
        }
        box(x + 0.78, 1.08, z - 0.12, x + 0.88, 1.2, z - 0.04, DARK, ALL - BOTTOM, 2, true);
        box(x + 0.45, 1.18, z - 0.10, x + 1.21, 1.62, z - 0.05, DARK, ALL, 2, false);
        quad(p(x + 0.48, 1.21, z - 0.048), p(x + 1.18, 1.21, z - 0.048), p(x + 1.18, 1.59, z - 0.048),
                p(x + 0.48, 1.59, z - 0.048), p(0, 0, 1), SCREEN, true, 3, false);
        box(x + 0.5, 1.08, z + 0.08, x + 1.12, 1.1, z + 0.26, DARK, ALL - BOTTOM, 2, true);
        Color[] covers = {new Color(0x7B1E22), new Color(0x1E3A5F), new Color(0xB8862C)};
        for (int i = 0; i < covers.length; i++) {
            double y = 1.08 + i * 0.06;
            double shift = i * 0.03;
            box(x - 1.0 + shift, y, z - 0.2 + shift, x - 0.62 + shift, y + 0.055, z + 0.08 + shift, covers[i],
                    ALL - BOTTOM, 2, true);
        }
    }
}
