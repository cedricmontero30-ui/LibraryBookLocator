package librarybooklocator.view3d;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class LibraryScene {

    private static final Color MARBLE_A = new Color(0xC6B79C);
    private static final Color MARBLE_B = new Color(0xA48F74);
    private static final Color RUNNER_A = new Color(0x6E1E29);
    private static final Color RUNNER_B = new Color(0x641A24);
    private static final Color DARK_FLOOR = new Color(0x4E3828);
    private static final Color PLAZA_A = new Color(0x8B8378);
    private static final Color PLAZA_B = new Color(0x978E82);
    private static final Color PLASTER = new Color(0xD6C4A4);
    private static final Color PLASTER_HIGH = new Color(0xC9B697);
    private static final Color CEILING = new Color(0x4A3628);
    private static final Color BEAM = new Color(0x5C3D27);
    private static final Color STONE = new Color(0xCDBFA5);
    private static final Color STONE_DARK = new Color(0xA89A80);
    private static final Color BRONZE = new Color(0x3B2F25);
    private static final Color LAMP_LIGHT = new Color(0xFFE2A8);
    private static final Color GREEN_LAMP = new Color(0xC8F0B0);
    private static final Color SKY_TOP = new Color(0xF2A66E);
    private static final Color SKY_MIDDLE = new Color(0xF6C08A);
    private static final Color SKY_LOW = new Color(0xF9D9AC);
    private static final Color LIT_WINDOW = new Color(0xF2C688);
    private static final Color DARK_WINDOW = new Color(0x4A4048);

    private static final Map<String, CameraPose> STATIONS = new HashMap<>();
    private static Scene3D scene;

    static {
        station("Outside", 6.5, 3.4, 30, 0, -2);
        station("Student", 3.4, 2.2, 19, 0, 2);
        station("Faculty", 2.6, 2.0, 16.5, 4, 3);
        station("Librarian", 2.0, 1.9, 13, 8, 5);
        station("Deep aisle", 0, 1.65, -6, 0, 0);
        station("Lobby", 0.6, 1.7, 3.5, 0, 0);
        station("Dashboard", 0, 3.4, 6.6, 0, -12);
        station("Search books", 0.5, 1.6, -5, 38, -4);
        station("Catalog A\u2013Z", -0.4, 1.6, -12, -40, -2);
        station("My borrowed books", 0, 1.7, -23, 0, -4);
        station("Manage books", 1.0, 1.3, -17, 62, 3);
        station("Borrow & return", 1.6, 1.65, -26, 18, -6);
        station("Borrowers", 0.5, 2.3, 7.0, -47, -15);
        station("Loan history", 0, 1.8, -20, 160, -2);
        station("Settings", -1.2, 1.9, -27.5, -8, 10);
    }

    private LibraryScene() {
    }

    private static void station(String name, double x, double y, double z, double yaw, double pitch) {
        STATIONS.put(name, new CameraPose(x, y, z, yaw, pitch));
    }

    public static CameraPose station(String name) {
        CameraPose pose = name == null ? null : STATIONS.get(name);
        return pose != null ? pose : STATIONS.get("Dashboard");
    }

    public static synchronized Scene3D get() {
        if (scene == null) {
            scene = build();
        }
        return scene;
    }

    private static Scene3D build() {
        Scene3D s = new Scene3D();
        s.setAtmosphere(new Color(0x10162A), new Color(0x3A2B2A), new Color(0x231C1F), 8, 46, 0.2,
                new Color(0xFFF0E2));
        Random random = new Random(2026);
        floors(s);
        walls(s);
        outside(s, random);
        readingArea(s);
        stacks(s);
        deskArea(s);
        s.finish();
        return s;
    }

    private static void floors(Scene3D s) {
        for (int x = -14; x < 14; x += 2) {
            for (int z = 8; z < 32; z += 2) {
                s.add(Tile.floor(x, z, x + 2, z + 2, 0, Math.floorMod((x + z) / 2, 2) == 0 ? PLAZA_A : PLAZA_B),
                        Scene3D.FLOOR);
            }
        }
        for (int z = 0; z < 32; z += 4) {
            for (int side = -1; side <= 1; side += 2) {
                double x0 = side < 0 ? -34 : 14;
                for (double x = x0; x < x0 + 20; x += 4) {
                    s.add(Tile.floor(x, z, x + 4, z + 4, 0, PLAZA_A.darker()), Scene3D.FLOOR);
                }
            }
        }
        for (int z = -1; z < 8; z++) {
            for (int x = -7; x < 7; x++) {
                s.add(Tile.floor(x, z, x + 1, z + 1, 0, floorColor(x, z)), Scene3D.FLOOR);
            }
        }
        double[] aisle = {-2.2, -1, 0, 1, 2.2};
        for (int z = -27; z < -1; z++) {
            for (int i = 0; i < aisle.length - 1; i++) {
                s.add(Tile.floor(aisle[i], z, aisle[i + 1], z + 1, 0, floorColor((int) Math.floor(aisle[i]), z)),
                        Scene3D.FLOOR);
            }
        }
        for (int z = -27; z < -1; z += 2) {
            s.add(Tile.floor(2.2, z, 7, z + 2, 0, DARK_FLOOR), Scene3D.FLOOR);
            s.add(Tile.floor(-7, z, -2.2, z + 2, 0, DARK_FLOOR), Scene3D.FLOOR);
        }
        for (int z = -36; z < -27; z++) {
            for (int x = -7; x < 7; x++) {
                s.add(Tile.floor(x, z, x + 1, z + 1, 0, z >= -30 ? floorColor(x, z) : marble(x, z)), Scene3D.FLOOR);
            }
        }
    }

    private static Color floorColor(int x, int z) {
        if (x >= -1 && x < 1) {
            return Math.floorMod(z, 2) == 0 ? RUNNER_A : RUNNER_B;
        }
        return marble(x, z);
    }

    private static Color marble(int x, int z) {
        return Math.floorMod(x + z, 2) == 0 ? MARBLE_A : MARBLE_B;
    }

    private static void walls(Scene3D s) {
        for (int z = -36; z < 8; z += 2) {
            for (int side = -1; side <= 1; side += 2) {
                double x = side * 7;
                boolean facingPlus = side < 0;
                s.add(Tile.wallX(x, z, z + 2, 0, 1.2, facingPlus, Bookcase.WOOD_DARK), Scene3D.WALLS);
                s.add(Tile.wallX(x, z, z + 2, 1.2, 3.6, facingPlus, PLASTER), Scene3D.WALLS);
                s.add(Tile.wallX(x, z, z + 2, 3.6, 6, facingPlus, PLASTER_HIGH), Scene3D.WALLS);
            }
        }
        for (int x = -7; x < 7; x += 2) {
            s.add(Tile.wallZ(-36, x, x + 2, 0, 1.2, true, Bookcase.WOOD_DARK), Scene3D.WALLS);
            s.add(Tile.wallZ(-36, x, x + 2, 1.2, 3.6, true, PLASTER), Scene3D.WALLS);
            s.add(Tile.wallZ(-36, x, x + 2, 3.6, 6, true, PLASTER_HIGH), Scene3D.WALLS);
        }
        for (int x = -7; x < 7; x += 2) {
            for (int z = -36; z < 8; z += 2) {
                s.add(Tile.ceiling(x, z, x + 2, z + 2, 6, CEILING), Scene3D.CEILING);
            }
        }
        double[] xs = {-7, -4.6, -2.2, 2.2, 4.6, 7};
        for (int i = 0; i < xs.length - 1; i++) {
            boolean door = xs[i] == -2.2;
            if (!door) {
                s.add(Tile.wallZ(8, xs[i], xs[i + 1], 0, 1.2, false, Bookcase.WOOD_DARK).nudge(0.3));
                s.add(Tile.wallZ(8, xs[i], xs[i + 1], 1.2, 4.2, false, PLASTER).nudge(0.3));
            }
            s.add(Tile.wallZ(8, xs[i], xs[i + 1], 4.2, 6, false, PLASTER_HIGH).nudge(0.3));
        }
        for (int z = 7; z >= -35; z -= 4) {
            s.add(new Block(-7, 5.55, z - 0.15, 7, 6, z + 0.15, BEAM, Shape3D.BOTTOM | Shape3D.FRONT | Shape3D.BACK));
        }
    }

    private static void outside(Scene3D s, Random random) {
        double[] xs = {-14, -11.6, -9.2, -6.8, -4.5, -2.2, 2.2, 4.5, 6.8, 9.2, 11.6, 14};
        double[] ys = {0, 2.1, 4.2, 6.2, 8.2, 10.2};
        for (int i = 0; i < xs.length - 1; i++) {
            boolean door = xs[i] == -2.2;
            for (int k = 0; k < ys.length - 1; k++) {
                if (door && ys[k] < 4.2) {
                    continue;
                }
                Color stone = k == 0 ? STONE_DARK : Bookcase.shade(STONE, 0.94 + 0.03 * k);
                s.add(Tile.wallZ(8, xs[i], xs[i + 1], ys[k], ys[k + 1], true, stone).nudge(0.5));
            }
            if (!door) {
                double middle = (xs[i] + xs[i + 1]) / 2;
                for (double y : new double[] {6.6, 8.6}) {
                    Color glass = random.nextDouble() < 0.75 ? LIT_WINDOW : DARK_WINDOW;
                    s.add(WindowPane.onWallZ(8.02, middle - 0.65, middle + 0.65, y, y + 1.2, true, glass, 0)
                            .nudge(0.2));
                }
            }
        }
        s.add(new Block(-14.2, 10.2, 8, 14.2, 10.6, 8.45, STONE_DARK));
        s.add(new Block(-2.55, 0, 7.85, -2.2, 4.45, 8.35, STONE_DARK));
        s.add(new Block(2.2, 0, 7.85, 2.55, 4.45, 8.35, STONE_DARK));
        s.add(new Block(-2.55, 4.2, 7.85, 2.55, 4.5, 8.35, STONE_DARK));
        s.add(new Block(-3.6, 0, 8, 3.6, 0.12, 9.3, STONE_DARK, Shape3D.ALL - Shape3D.BOTTOM));
        s.add(new Block(-3.6, 4.55, 8, 3.6, 4.75, 11.4, BRONZE));
        s.add(new Block(-3.3, 0, 10.85, -2.95, 4.55, 11.2, STONE));
        s.add(new Block(2.95, 0, 10.85, 3.3, 4.55, 11.2, STONE));
        for (int x = -2; x <= 2; x += 2) {
            s.add(new Lamp(x, 4.47, 9.8, 0.55, 0.08, BRONZE, LAMP_LIGHT, 0.75, 3.8));
        }
        for (int side = -1; side <= 1; side += 2) {
            s.add(new Tree(side * 6.4, 12.5));
            s.add(new Tree(side * 11, 12.5));
            double x = side * 5.4;
            s.add(new Block(x - 0.07, 0, 15 - 0.07, x + 0.07, 3.3, 15 + 0.07, BRONZE));
            s.add(new Lamp(x, 3.3, 15, 0.42, 0.28, BRONZE, LAMP_LIGHT, 0.7, 4.0));
        }
        for (int side = -1; side <= 1; side += 2) {
            double inner = side * 14.6;
            double outer = side * 30;
            s.add(new Block(inner, 0, -6, outer, 7.5, 5.5, new Color(0x6A5E52),
                    Shape3D.FRONT | Shape3D.TOP | (side < 0 ? Shape3D.RIGHT : Shape3D.LEFT)));
            for (double x = 16.5; x < 29; x += 2.6) {
                for (double y : new double[] {1.4, 4.4}) {
                    Color glass = random.nextDouble() < 0.5 ? LIT_WINDOW : DARK_WINDOW;
                    double cx = side * x;
                    s.add(WindowPane.onWallZ(5.52, cx - 0.6, cx + 0.6, y, y + 1.4, true, glass, 0));
                }
            }
        }
        s.addLight(new Light(new Vec3(0, 3, 6.5), 0.6, 5.5, LAMP_LIGHT));
    }

    private static void readingArea(Scene3D s) {
        for (int side = -1; side <= 1; side += 2) {
            for (double z : new double[] {5.0, 1.6}) {
                double x = side * 4.4;
                s.add(new ReadingTable(x, z));
                s.add(new Chair(x - 0.55, z + 0.85, -1));
                s.add(new Chair(x + 0.55, z + 0.85, -1));
                s.add(new Chair(x - 0.55, z - 0.85, 1));
                s.add(new Chair(x + 0.55, z - 0.85, 1));
                s.add(new Block(x - 0.06, 0.8, z - 0.06, x + 0.06, 1.05, z + 0.06, BRONZE, Shape3D.ALL - Shape3D.BOTTOM));
                s.add(new Lamp(x, 1.05, z, 0.34, 0.12, new Color(0x2F6B3F), GREEN_LAMP, 0.45, 1.6));
                s.add(new Lamp(x, 4.2, z, 0.6, 0.28, BRONZE, LAMP_LIGHT, 0.8, 4.0));
                s.add(cord(x, z, 4.48));
                s.add(WindowPane.onWallX(side * 6.97, z - 0.8, z + 0.8, 2.6, 5.2, side < 0, SKY_MIDDLE));
            }
        }
        s.add(new Block(-2.8, 0, -1.25, -2.3, 6, -0.75, STONE_DARK));
        s.add(new Block(2.3, 0, -1.25, 2.8, 6, -0.75, STONE_DARK));
        s.addLight(new Light(new Vec3(0, 4.6, 4), 0.3, 6, LAMP_LIGHT));
    }

    private static void stacks(Scene3D s) {
        for (int k = 0; k < 8; k++) {
            double near = -2 - 3 * k;
            s.add(new Bookcase(2.2, -1, near - 3, near, 100 + k));
            s.add(new Bookcase(-2.2, 1, near - 3, near, 200 + k));
        }
        for (int z = -3; z >= -27; z -= 4) {
            s.add(new Lamp(0, 4.5, z, 0.6, 0.28, BRONZE, LAMP_LIGHT, 0.85, 3.9));
            s.add(cord(0, z, 4.78));
        }
        for (int z = -4; z >= -22; z -= 6) {
            for (int side = -1; side <= 1; side += 2) {
                double x = side * 6.97;
                s.add(WindowPane.onWallX(x, z - 0.8, z + 0.8, 4.35, 5.4, side < 0, SKY_TOP));
                s.add(WindowPane.onWallX(x, z - 0.8, z + 0.8, 3.2, 4.25, side < 0, SKY_MIDDLE));
            }
        }
    }

    private static void deskArea(Scene3D s) {
        s.add(new Desk(0, -30.9));
        s.add(new Chair(0.6, -31.8, 1));
        s.add(new Block(-1.78, 1.08, -31.0, -1.62, 1.4, -30.84, BRONZE, Shape3D.ALL - Shape3D.BOTTOM));
        s.add(new Lamp(-1.7, 1.38, -30.92, 0.3, 0.12, new Color(0x2F6B3F), GREEN_LAMP, 0.5, 1.8));
        for (int side = -1; side <= 1; side += 2) {
            s.add(new Bookcase(side * 6.4, -side, -35.2, -31.7, 300 + side));
            s.add(new Bookcase(side * 6.4, -side, -31.5, -28.0, 400 + side));
            s.add(new Lamp(side * 2.4, 4.4, -31.5, 0.6, 0.28, BRONZE, LAMP_LIGHT, 0.75, 4.0));
            s.add(cord(side * 2.4, -31.5, 4.68));
        }
        double[][] columns = {{-3.3, -1.15}, {-1.05, 1.05}, {1.15, 3.3}};
        double[][] rows = {{1.0, 2.5}, {2.6, 4.1}, {4.2, 5.6}};
        Color[] sky = {SKY_LOW, SKY_MIDDLE, SKY_TOP};
        for (int c = 0; c < 3; c++) {
            for (int r = 0; r < 3; r++) {
                double halo = c == 1 && r == 1 ? 4.2 : 0;
                s.add(WindowPane.onWallZ(-35.97, columns[c][0], columns[c][1], rows[r][0], rows[r][1], true, sky[r],
                        halo).nudge(0.4));
            }
        }
        Color frame = Bookcase.WOOD_DARK;
        s.add(new Block(-3.45, 5.6, -36, 3.45, 5.75, -35.85, frame));
        s.add(new Block(-3.6, 0.85, -36, 3.6, 1.0, -35.7, frame));
        s.add(new Block(-3.45, 1.0, -36, -3.3, 5.6, -35.85, frame));
        s.add(new Block(3.3, 1.0, -36, 3.45, 5.6, -35.85, frame));
        s.add(new Block(-1.15, 1.0, -36, -1.05, 5.6, -35.9, frame));
        s.add(new Block(1.05, 1.0, -36, 1.15, 5.6, -35.9, frame));
        s.add(new Block(-3.3, 2.5, -36, 3.3, 2.6, -35.9, frame));
        s.add(new Block(-3.3, 4.1, -36, 3.3, 4.2, -35.9, frame));
        s.addLight(new Light(new Vec3(0, 3.3, -35.3), 1.2, 8, new Color(0xFFB07A)));
    }

    private static Block cord(double x, double z, double from) {
        return new Block(x - 0.012, from, z - 0.012, x + 0.012, 6, z + 0.012, BRONZE,
                Shape3D.RIGHT | Shape3D.LEFT | Shape3D.FRONT | Shape3D.BACK);
    }
}
