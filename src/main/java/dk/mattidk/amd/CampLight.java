package dk.mattidk.amd;

import static java.lang.Math.*;

/** Local interpretation of the three lobby pulse channels. Speeds are cycles/sec. */
final class CampLight {
    static final float RADIUS=7, EXPOSURE=(float)pow(2,6.3-6);
    private static double pulse(double t,double rate,double flicker,double phase){
        double wave=2*PI*t*rate+phase;
        double noise=sin(wave*5.31+sin(2.4*wave))*.65+sin(wave*8.15)*.35;
        return .2*((1-flicker)*sin(wave)+flicker*noise);
    }
    static float intensity(double t){
        double gate=1-.37*smooth(.5+.5*sin(t*2*PI/.54));
        // Let small changes show while keeping the brightest and darkest peaks gentle.
        return (float)(1+.149*tanh(2.9*(pulse(t,.28,.13,0)+pulse(t,.64,.34,2)+gate*pulse(t,1.36,.52,4))));
    }
    private static double smooth(double x){return x*x*(3-2*x);}
    static float falloff(float distanceSquared){
        float edge=max(0,1-distanceSquared/(RADIUS*RADIUS));
        return EXPOSURE*1.35f*edge*edge/(1+.092f*distanceSquared);
    }
}
