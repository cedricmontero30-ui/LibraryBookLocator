package librarybooklocator.view3d;

import java.awt.GraphicsEnvironment;
import java.util.function.LongSupplier;

public final class Motion {

    private static final boolean ON = !"off".equalsIgnoreCase(System.getProperty("lbl.motion", "on").trim())
            && !GraphicsEnvironment.isHeadless();

    private static LongSupplier clock = System::nanoTime;

    private Motion() {
    }

    public static boolean on() {
        return ON;
    }

    public static long now() {
        return clock.getAsLong();
    }

    public static void useClock(LongSupplier testClock) {
        clock = testClock;
    }

    public static double progress(long startNanos, int millis) {
        if (millis <= 0) {
            return 1;
        }
        double t = (now() - startNanos) / (millis * 1_000_000.0);
        return Math.max(0, Math.min(1, t));
    }

    public static double phase(double t, double from, double to) {
        return Math.max(0, Math.min(1, (t - from) / (to - from)));
    }
}
