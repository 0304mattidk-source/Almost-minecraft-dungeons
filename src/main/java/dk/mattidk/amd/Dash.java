package dk.mattidk.amd;

public final class Dash {
    public static final int COOLDOWN = 40;
    public static final int DURATION = 9;

    public record Direction(double x, double z) {}

    public static Direction direction(float yaw, float forward, float left) {
        double length = Math.hypot(forward, left);
        if (length < 0.001) {
            forward = 1;
            left = 0;
            length = 1;
        }
        double angle = Math.toRadians(yaw);
        double sin = Math.sin(angle), cos = Math.cos(angle);
        return new Direction((left * cos - forward * sin) / length,
                             (forward * cos + left * sin) / length);
    }
}
