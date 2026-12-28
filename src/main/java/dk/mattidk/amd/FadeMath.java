package dk.mattidk.amd;

public final class FadeMath {
    private FadeMath() {}
    public static float target(double lateral, double radius, int opacity) {
        double t=Math.clamp((radius-lateral)/(radius*.38),0,1);
        return (float)(t*t*(3-2*t)*(1-Math.clamp(opacity,5,45)*.01));
    }
}
