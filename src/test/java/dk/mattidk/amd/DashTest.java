package dk.mattidk.amd;

public class DashTest {
    public static void main(String[] args) {
        for (int yaw = -360; yaw <= 360; yaw += 15) {
            for (int f = -1; f <= 1; f++) {
                for (int l = -1; l <= 1; l++) {
                    var dir = Dash.direction(yaw, f, l);
                    check(Math.hypot(dir.x(), dir.z()), 1);
                }
            }
        }
        check(Dash.direction(0, 0, 0).z(), 1);
        check(Dash.direction(90, 1, 0).x(), -1);
        check(Dash.direction(0, 0, 1).x(), 1);
        check(Dash.direction(180, -1, 0).z(), 1);
    }

    private static void check(double actual, double expected) {
        if (!(Math.abs(actual - expected) < 1e-6)) throw new AssertionError(actual);
    }
}
