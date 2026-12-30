package librarybooklocator.view3d;

@FunctionalInterface
public interface Easing {

    double apply(double t);

    Easing SMOOTH = t -> t * t * t * (t * (t * 6 - 15) + 10);

    Easing SPEED_UP = t -> t * t * t;

    Easing SLOW_DOWN = t -> 1 - Math.pow(1 - t, 3);

    Easing GLIDE = t -> t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
}
