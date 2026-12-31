package dk.mattidk.amd;

import static java.lang.Math.*;
import static dk.mattidk.amd.CampLayout.*;

/** Short grass beside the seat and low ground cover on the surrounding terraces. */
final class CampGrass {
    // SM_GrassShort UV0 in pixels. The second card includes a transparent top row.
    record Patch(int top,int bottom,float offset){}
    static final Patch SHORT_01=new Patch(34,40,0);
    static final Patch SHORT_02=new Patch(41,47,.000924f);
    // Asymmetric pivot and height in blocks. MI_Grass_Camp colours converted to sRGB.
    static final float LEFT=-.749463f,RIGHT=.68456f,HEIGHT=.375f;
    private static final int BASE=0x56842d,TIP=0x797741;

    static void draw(CampMaterial material,float time){
        // Lobby component yaw 90 degrees places both cards along the local X axis.
        tuft(material,4.45f,0,-6.8f,1,0,SHORT_01,true,time);
        tuft(material,1.5f,0,-6.8f,1,0,SHORT_02,true,time);
        for(var p:PLANTS){
            if(p.kind()!=SHORT && p.kind()!=TALL)continue;
            boolean higher=p.kind()==TALL;
            tuft(material,p.x(),p.y(),p.z(),p.scale()*(higher?.85f:.66f),
                p.yaw()+(float)PI/2,higher?SHORT_01:SHORT_02,false,time);
        }
    }

    private static void tuft(CampMaterial m,float x,float y,float z,float scale,float angle,
                             Patch patch,boolean bySeat,float time){
        float dx=(float)cos(angle)*scale,dz=(float)sin(angle)*scale;
        float h=HEIGHT*scale;
        float wind=h*.065f*(float)sin(time*2.0+z*.5+x*.43);
        int root=(bySeat?0xda000000:0xa5000000)|BASE;
        int tip=(bySeat?0xff000000:0xca000000)|TIP;
        // The 90 degree lobby rotation maps local +Y to -X, reversing U.
        float u=47/64f,U=24/64f,v=patch.top/64f,V=patch.bottom/64f;
        x-=dz*patch.offset;
        z+=dx*patch.offset;
        m.vertex(x+LEFT*dx,y,z+LEFT*dz,u,V,root);
        m.vertex(x+RIGHT*dx,y,z+RIGHT*dz,U,V,root);
        m.vertex(x+RIGHT*dx,y+h,z+RIGHT*dz+wind,U,v,tip);
        m.vertex(x+LEFT*dx,y+h,z+LEFT*dz+wind,u,v,tip);
    }
}
