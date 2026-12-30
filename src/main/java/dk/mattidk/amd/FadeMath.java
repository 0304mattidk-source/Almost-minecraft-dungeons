package dk.mattidk.amd;

public final class FadeMath {
    private FadeMath() {}

    static final class Transition {
        float target, value;
        private float phase;
        void advance(float seconds, int durationMs, int opacity) {
            // Moving the camera changes the target every frame. Preserve the
            // progress even when a block changes direction halfway through.
            float step=seconds*1000/durationMs;
            phase+=Math.clamp(target-phase,-step,step);
            value=coverage(phase,opacity);
            target=0;
        }
    }

    static float sphere(double lateral,double ahead,double zoom,int width){
        if(ahead<0 || ahead>zoom)return 0;
        double radius=width+Math.min(1.9,.25+zoom*.20);
        return position(Math.hypot(lateral,ahead),radius);
    }

    static float position(double lateral,double radius) {
        return (float)Math.clamp((radius-lateral)/(radius*.38),0,1);
    }

    static float coverage(float phase,int opacity) {
        return (float)(phase*phase*(3-2*phase)*(1-Math.clamp(opacity,5,45)*.01));
    }
}
