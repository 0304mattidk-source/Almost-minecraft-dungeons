package dk.mattidk.amd;

import java.util.Arrays;

/** The vanilla sun travels in the XY plane. Project each block onto the perpendicular
 * axis u and keep one row per world Z. Solid and leaf depths occupy separate channels. */
public final class SunMap {
    public static final int SIZE=32, RES=16, WIDTH=SIZE*RES;
    public final float[] depths=new float[WIDTH*SIZE*2];
    public float x,y;

    public void start(float angle) {
        x=-(float)Math.sin(angle);
        y=(float)Math.cos(angle);
        Arrays.fill(depths,-100f);
    }

    public void caster(int bx,int by,int bz,boolean leaves) {
        float cx=bx+.5f, cy=by+.5f;
        float u=cx*y-cy*x;
        float d=cx*x+cy*y;
        float r=.5f*(y+Math.abs(x));
        int lo=Math.max(0,(int)Math.ceil((u-r+16)*RES-.5));
        int hi=Math.min(WIDTH-1,(int)Math.floor((u+r+16)*RES-.5));
        int row=(bz+16)*WIDTH;
        // Intersect the ray with both slabs and store the exit towards the receiver.
        // Using the back of the caster prevents the top face casting onto itself.
        for(int i=lo;i<=hi;i++) {
            float du=(i+.5f)/RES-16-u;
            float a=Math.abs(x)<.00001f?-100f:(-.5f*Math.signum(x)-du*y)/x;
            float b=(-.5f+du*x)/y;
            float exit=d+Math.max(a,b);
            int k=(row+i)*2+(leaves?1:0);
            depths[k]=Math.max(depths[k],exit);
        }
    }
}
