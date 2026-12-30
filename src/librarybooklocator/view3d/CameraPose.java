package librarybooklocator.view3d;

public final class CameraPose {

    private final double x;
    private final double y;
    private final double z;
    private final double yaw;
    private final double pitch;

    public CameraPose(double x, double y, double z, double yawDegrees, double pitchDegrees) {
        this(x, y, z, Math.toRadians(yawDegrees), Math.toRadians(pitchDegrees), true);
    }

    private CameraPose(double x, double y, double z, double yaw, double pitch, boolean radians) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public double yaw() {
        return yaw;
    }

    public double pitch() {
        return pitch;
    }

    public CameraPose toward(CameraPose target, double t) {
        double turn = Math.atan2(Math.sin(target.yaw - yaw), Math.cos(target.yaw - yaw));
        return new CameraPose(x + (target.x - x) * t, y + (target.y - y) * t, z + (target.z - z) * t,
                yaw + turn * t, pitch + (target.pitch - pitch) * t, true);
    }

    public CameraPose shifted(double dx, double dy, double dz, double dyaw, double dpitch) {
        return new CameraPose(x + dx, y + dy, z + dz, yaw + dyaw, pitch + dpitch, true);
    }
}
