package librarybooklocator.view3d;

import java.awt.Color;

public final class Halo {

    private final Vec3 position;
    private final double radius;
    private final Color color;
    private final float strength;

    public Halo(Vec3 position, double radius, Color color, float strength) {
        this.position = position;
        this.radius = radius;
        this.color = color;
        this.strength = strength;
    }

    Vec3 position() {
        return position;
    }

    double radius() {
        return radius;
    }

    Color color() {
        return color;
    }

    float strength() {
        return strength;
    }
}
