package librarybooklocator.view3d;

import java.awt.Color;

public final class Light {

    private final Vec3 position;
    private final double strength;
    private final double range;
    private final Color tint;

    public Light(Vec3 position, double strength, double range, Color tint) {
        this.position = position;
        this.strength = strength;
        this.range = range;
        this.tint = tint;
    }

    Vec3 position() {
        return position;
    }

    double strength() {
        return strength;
    }

    double range() {
        return range;
    }

    Color tint() {
        return tint;
    }
}
