package dk.mattidk.amd;

import static java.lang.Math.*;
import static dk.mattidk.amd.CampLayout.*;

/** Short grass beside the seat and low ground cover on the surrounding terraces. */
final class CampGrass {
    // Texel boundaries in the supplied 64px atlas. Keep the two blank rows between cards out.
    record Patch(int left,int top,int right,int bottom,float width,float height){}
    static final Patch SHORT_01=new Patch(26,34,43,40,1.025f,.30f);
    static final Patch SHORT_02=new Patch(25,42,44,47,1.09f,.2125f);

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
        float half=patch.width*scale*.5f;
        float dx=(float)cos(angle)*half,dz=(float)sin(angle)*half;
        float h=patch.height*scale;
        float wind=h*.065f*(float)sin(time*2.0+z*.5+x*.43);
        int root=bySeat?0x95618422:0x86426821;
        int tip=bySeat?0xdda6ce3b:0xab709b34;
        float u=patch.left/64f,U=patch.right/64f,v=patch.top/64f,V=patch.bottom/64f;
        m.vertex(x-dx,y,z-dz,u,V,root);
        m.vertex(x+dx,y,z+dz,U,V,root);
        m.vertex(x+dx,y+h,z+dz+wind,U,v,tip);
        m.vertex(x-dx,y+h,z-dz+wind,u,v,tip);
    }
}
