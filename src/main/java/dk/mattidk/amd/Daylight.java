package dk.mattidk.amd;

final class Daylight {
    private static final int[] SUN={0xffd6af,0xffe6d1,0xffddbe,0xfff3e9};
    private static final int[] SKY={0xecb585,0xffe5ce,0xffb9e2,0xe9f3ff};
    // Centre the four palettes on Minecraft sunrise, noon, sunset and midnight.
    static float channel(long ticks,boolean sky,int shift){
        int[] colors=sky?SKY:SUN;
        int time=Math.floorMod(ticks,24000);
        int i=time/6000;
        float a=(colors[i]>>shift)&255,b=(colors[(i+1)%4]>>shift)&255;
        float t=Locomotion.ease((time%6000-900)/4200f);
        return (a+(b-a)*t)/255f;
    }
}
