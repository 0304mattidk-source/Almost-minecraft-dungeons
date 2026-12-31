package dk.mattidk.amd;

import static java.lang.Math.*;
import static dk.mattidk.amd.CampLayout.*;

/** CampSW grass cards in blocks, with the tall card split at the original bend. */
final class CampGrass {
    private record Profile(float left,float right,float height,float tip,float falloff,
                           int base,int edge,int ripple){}
    private static final Profile MEDIUM=new Profile(-.6703f,.6263f,.6709f,.38293f,15.4125f,
        0x5c8547,0x5b9346,0x75af54);
    private static final Profile HIGH=new Profile(-.6846f,.7495f,1.8047f,.73067f,5.27594f,
        0x456534,0x618634,0x6a853a);

    private static int mix(int a,int b,float f){
        int rgb=0;
        for(int shift=0;shift<=16;shift+=8){
            int lo=(a>>shift)&255,hi=(b>>shift)&255;
            rgb|=round(lo+(hi-lo)*f)<<shift;
        }
        return rgb;
    }
    static void draw(CampMaterial material,float time){
        tuft(material,4.45f,0,-6.8f,.77f,0,false,time);
        tuft(material,1.5f,0,-6.8f,.62f,0,false,time);
        for(var p:PLANTS){
            if(p.kind()!=SHORT && p.kind()!=TALL)continue;
            boolean tall=p.kind()==TALL;
            // Keep the taller profile below the seated player's shoulders.
            float scale=p.scale()*(tall?.45f:.72f);
            tuft(material,p.x(),p.y(),p.z(),scale,p.yaw(),tall,time);
        }
    }
    private static void tuft(CampMaterial m,float x,float y,float z,float scale,float yaw,boolean tall,float time){
        var profile=tall?HIGH:MEDIUM;
        double phase=time*2.0+z*2*PI/12.5;
        float ripple=(float)(.5+.5*sin(phase+x*.43));
        float bend=(float)(.045*sin(phase)+.013*sin(phase*2.4+x));
        // Face the camera with a little of the map instance's local rotation.
        float angle=YAW+.32f*(float)sin(yaw);
        float dx=(float)cos(angle)*scale,dz=(float)sin(angle)*scale;
        float middle=tall?1/profile.height:profile.tip;
        for(int segment=0;segment<2;segment++){
            for(int i=0;i<4;i++){
                boolean right=i==1 || i==2;
                float f=segment==0?(i<2?0:middle):(i<2?middle:1);
                float width=right?profile.right:profile.left;
                // UV0 from the two CampSW meshes, in the supplied 64px atlas.
                float u=tall?(right?24:1)/64f:(right?21:0)/64f;
                float v=tall?(f<=middle?.5f-.25f*f/middle:
                    .25f+(.04629517f-.25f)*(f-middle)/(1-middle)):(44-11*f)/64f;
                float tip=clamp(.5f+(f-profile.tip)*profile.falloff,0f,1f);
                int color=mix(mix(profile.base,profile.edge,tip),profile.ripple,ripple*f*.55f);
                int tint=mix(color,0xeaff9b,.15f+.26f*f);
                m.vertex(x+dx*width,y+profile.height*f*scale,z+dz*width+bend*f*f,
                    u,v,(round(195+60*f)<<24)|tint);
            }
        }
    }
}
