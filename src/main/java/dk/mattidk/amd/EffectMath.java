package dk.mattidk.amd;

final class EffectMath {
    private EffectMath() {}

    static float seam(float z,float sine,float cosine){
        return -z*sine/(1+cosine);
    }

    static float shock(float power,double distance) {
        return Math.clamp(power*.25f,0f,1f)*(float)Math.pow(Math.clamp(1-distance/18,0,1),2);
    }

    static float follow(double dt,int smooth) {
        return smooth==0 || dt>.35 ? 1 : (float)-Math.expm1(-dt/(smooth*.0012));
    }

    static int nextCut(int previous,int gap,boolean afterJump) {
        return gap>22 || afterJump ? 0 : (previous+1)%3;
    }

    // -1 outside the band, 0 for foam, 1 for the blue edge, 2 for spray.
    static int ring(int x,int z,int radius) {
        int d2=x*x+z*z;
        if(d2>radius*radius+radius || (radius>2 && d2<=(radius-2)*(radius-3))) return -1;
        return radius-(int)Math.round(Math.sqrt(d2));
    }

    static boolean wake(int x,int z,int radius,double forwardX,double forwardZ) {
        if(radius<2) return false;
        double dot=(x*forwardX+z*forwardZ)/radius;
        return dot>=-.28 && dot<=.71;
    }
}
