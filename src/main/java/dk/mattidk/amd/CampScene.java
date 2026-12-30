package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.SkinTextures;
import org.joml.Matrix4f;
import static java.lang.Math.*;
import static dk.mattidk.amd.CampLayout.*;

/** Local menu stage, independent of any loaded level. Y is up, the seat runs along X. */
final class CampScene {
    private final Random rng=new Random();
    private BufferBuilder buf;
    private Matrix4f matrix;
    private float t,flame;
    private PlayerEntityModel<?> actor;
    private boolean slim;

    private void begin(Matrix4f transform){
        matrix=transform;
        buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
    }
    private void end(){
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
    private void v(float x,float y,float z,int color){buf.vertex(matrix,x,y,z).color(color);}
    private void rect(float x,float y,float w,float h,int c){
        v(x,y,0,c);v(x+w,y,0,c);v(x+w,y+h,0,c);v(x,y+h,0,c);
    }
    private void sky(int w,int h){
        rng.setSeed(533);
        float width=w*450f/h;
        begin(new Matrix4f().scale(h/450f,h/450f,1));
        v(0,0,0,0xff060823);v(width,0,0,0xff080b2a);
        v(width,208,0,0xff354bb0);v(0,208,0,0xff354bb0);
        rect(0,208,width,242,0xff203870);
        for(int i=0;i<330;i++){
            int x=rng.nextInt((int)width),y=rng.nextInt(143);
            int a=(int)(125+85*sin(t*.9+i));
            rect(x,y,i%6==0?2:1,2,(a<<24)|0xd5eaff);
        }
        float moon=width*.776f;
        for(int i=30;i>0;i--){
            float r=13+i*2;
            rect(moon-r,68-r,r*2,r*2,0x074e94ff);
        }
        rect(moon-13,55,26,26,0xffdef2ff);
        rect(moon-11,59,7,5,0xffb3d3f0);
        rect(moon+3,72,6,7,0xffbddbfa);
        for(int i=0;i<24;i++){
            float x=(rng.nextFloat()*(width+160)+t*(.9f+i%3))%(width+160)-120;
            int y=24+rng.nextInt(99);
            rect(x,y,64,7,0x662a407d);rect(x+15,y-4,83,6,0x55233c78);
        }
        // Three ridgelines descending into a lake.
        for(int j=0;j<3;j++){
            int c=new int[]{0xff243584,0xff122061,0xff101c42}[j];
            for(int x=0;x<width;x+=4){
                float k=x/width;
                int y=(int)(126+19*j+14*sin(x*.023+j*5)+6*sin(x*.061+j)-abs(k-.5)*95+rng.nextInt(6));
                rect(x,y,4,197-y,c);
                if(j>0 && rng.nextInt(4)==0) fir(x,y+3,3+rng.nextInt(j*5),c);
            }
        }
        for(int i=0;i<27;i++){
            int y=196+i*4;
            rect(0,y,width,4,0xff263e86-i*0x010103);
        }
        for(int i=0;i<450;i++){
            int z=rng.nextInt(115);
            float x=rng.nextFloat()*width;
            rect(x+(float)sin(t+i)*2,197+z,2+rng.nextInt(23),1,
                    abs(x-moon)<36?0x777ebaff:0x443d63ac);
        }
        // A shared contour anchors foundations, roofs and reflected lights.
        for(int i=0;i<2;i++){
            int center=(int)(width*(.32f+i*.24f));
            int water=202+i*5;
            for(int j=-12;j<=12;j++){
                int edge=terrace(j,i);
                int x=center+j*5;
                rect(x,edge,5,water-edge,0xff101b3c);
                rect(x,edge,5,3,0xff213054);
                rect(x,water-2,5,2,0xff142449);
                if(abs(j)>=8 && j%2==0)fir(x,edge+2,4+i,0xff101934);
            }
            for(int j=-7;j<=7;j+=2){
                int x=center+j*5,base=terrace(j,i),high=6+Math.floorMod(j*5+i,7);
                int y=base-high;
                rect(x,y,9,max(base,terrace(j+1,i))-y+3,0xff301e32);
                rect(x-1,y-2,11,3,0xff100f29);
                rect(x+1,y-4,7,2,0xff17132f);
                rect(x+2,y+2,2,2,0xffffbd53);
                rect(x+5,y+2,2,2,0xffde6528);
                for(int r=2;r<10;r+=2)rect(x+4-r/2,y+3-r/2,r,r,0x24ff7519);
                for(int k=0;k<4;k++)rect(x+2+(float)sin(k*4+t),water+k*3,4,1,0x42ff9b40);
            }
        }
        for(int i=0;i<150;i++){
            float x=rng.nextFloat()*width;
            int y=(int)(328-abs(x/width-.52)*198+18*sin(x*.025));
            int c=i%2==0?0xff0a1532:0xff0b1936;
            rect(x,y,19,450-y,c);
            fir(x,y+6,5+rng.nextInt(13),c);
        }
        for(int i=0;i<22;i++){
            float x=(i*67+t*(i%3+1)*1.6f)%(width+220)-180;
            int y=166+(i*19)%104;
            rect(x,y,145,8,0x087099fc);
            rect(x+32,y-4,120,14,0x06598aff);
        }
        end();
    }
    private static int terrace(int j,int island){
        return 164+island*5+abs(j)/3*7;
    }
    private void fir(float x,float y,int size,int c){
        rect(x-1,y-size*3,3,size*3+4,c);
        for(int k=0;k<6;k++){
            float r=size*(.88f-.14f*k);
            rect(x-r,y-size*(.8f+.46f*k),r*2,size*.55f,c);
        }
    }
    private static int tint(int c,float light,float heat){
        int r=min(255,(int)((c>>16&255)*(light*.55f+heat*1.66f)+heat*38));
        int g=min(255,(int)((c>>8&255)*(light*.79f+heat*.85f)+heat*13));
        int b=min(255,(int)((c&255)*(light*1.54f+heat*.28f)+light*12));
        return 0xff000000|r<<16|g<<8|b;
    }
    private float warmth(float x,float y,float z){
        float dx=x-FIRE_X,dz=z-FIRE_Z;
        return flame*max(0,1.52f/(1+.166f*(dx*dx+dz*dz+y*y))-.073f);
    }
    private void box(float x,float y,float z,float w,float h,float d,int rgb){
        float glow=warmth(x+w*.5f,y+h,z+d*.5f);
        int a=tint(rgb,.64f,glow),b=tint(rgb,.39f,glow*.84f),c=tint(rgb,.28f,glow*.52f);
        if(rgb<0)a=b=c=rgb;
        float X=x+w,Y=y+h,Z=z+d;
        v(x,Y,z,a);v(X,Y,z,a);v(X,Y,Z,a);v(x,Y,Z,a);
        v(x,y,Z,b);v(X,y,Z,b);v(X,Y,Z,b);v(x,Y,Z,b);
        v(x,y,z,c);v(x,y,Z,c);v(x,Y,Z,c);v(x,Y,z,c);
    }
    private void ground(){
        rng.setSeed(421);
        for(int i=0;i<HEIGHT.length;i++)for(int j=0;j<HEIGHT[i].length();j++){
            int x=LEFT+j,z=BACK+i;
            float y=height(x,z);
            if(y<0)continue;
            char tile=SURFACE[i].charAt(j);
            boolean timber=tile=='L';
            if(timber)y=0;
            if(height(x-1,z)<y || height(x,z+1)<y){
                box(x,y-1.42f,z,1,1.21f,1,0x795335);
                box(x,y-.22f,z,1,.215f,1,0x53782e);
            }
            float dirt=switch(tile){case '1'->.20f;case '2'->.56f;case '3'->.90f;case 'D'->1;default->0;};
            int n=(dirt>0 && dirt<1)?8:4;
            for(int u=0;u<n;u++)for(int v=0;v<n;v++){
                float a=x+(float)u/n,b=z+(float)v/n,s=1f/n;
                int color=rng.nextFloat()<dirt ? (rng.nextBoolean()?0x897152:0x927354)
                    : (rng.nextBoolean()?0x608546:0x528246);
                top(a,y,b,color);top(a+s,y,b,color);top(a+s,y,b+s,color);top(a,y,b+s,color);
            }
        }
    }
    private void top(float x,float y,float z,int color){
        float light=warmth(x,y,z);
        float sky=.26f+.17f*max(0,1-abs(x-3)*.10f);
        v(x,y,z,tint(color,sky,light));
    }
    // Outer leaf clusters snap to eighths of a block on the same axes as the steps.
    private void shrub(int x,int z,int levels){
        float base=height(x,z);
        if(base<0)return;
        var leaves=new Random(731L*x+2137L*z);
        for(int layer=0;layer<levels;layer++){
            float y=base+layer;
            box(x+.0625f,y,z+.0625f,.875f,.90f,.875f,0x1e3926);
            for(int i=0;i<8;i++)for(int j=0;j<8;j++){
                float a=i*.125f,b=j*.125f;
                int green=switch(leaves.nextInt(5)){
                    case 0->0x344c29;
                    case 1->0x639246;
                    case 2->0x4d772c;
                    default->0x3e6330;
                };
                float d=leaves.nextInt(5)==0?.1875f:.125f;
                if(layer==levels-1 && leaves.nextInt(7)!=0)
                    box(x+a,y+.875f,z+b,.125f,d,.125f,green);
                if(leaves.nextInt(6)!=0)box(x+a,y+b,z+.875f,.125f,.125f,d,green);
                if(leaves.nextInt(6)!=0)box(x+.125f-d,y+b,z+a,d,.125f,.125f,green);
            }
        }
    }

    private void plants(){
        shrub(1,4,1);shrub(2,4,1);shrub(3,4,2);shrub(4,4,1);
        shrub(2,5,1);shrub(3,5,1);shrub(4,5,2);shrub(5,5,2);
        shrub(-3,-8,1);shrub(-2,-9,1);shrub(-3,-9,2);
        flower(-1.36f,.61f,.76f,0xd59eff);
        flower(-.94f,1.04f,1.08f,0xac8dff);
        flower(-.48f,1.18f,.82f,0xd2c1ff);
        flower(-.33f,.78f,.60f,0xffdca5);
        flower(5.89f,-7.85f,.95f,0x9b85ff);
        flower(5.56f,-7.65f,.69f,0xc0adff);
        flower(6.16f,-7.99f,.61f,0x9775de);
    }

    // Stepped petals cup a raised pollen centre. Two opposing leaves climb the stem.
    private void flower(float x,float z,float size,int color){
        float y=height((int)floor(x),(int)floor(z));
        float u=size/25;
        box(x-u,y,z-u,2*u,11*u,2*u,0x56833c);
        for(int side:new int[]{-1,1}){
            float a=side<0?-5:0;
            box(x+a*u,y+(3+side)*u,z-1.6f*u,5*u,u,3*u,0x538535);
            box(x+(side<0?-7:4)*u,y+(4+side)*u,z-u,3*u,u,2*u,0x7d9d3c);
            float offset=side<0?-6:1;
            box(x+offset*u,y+10*u,z-2*u,5*u,2*u,4*u,color);
            box(x-2*u,y+10*u,z+offset*u,4*u,2*u,5*u,color);
            float rim=side<0?-7:5;
            box(x+rim*u,y+12*u,z-1.5f*u,2*u,1.5f*u,3*u,color);
            box(x-1.5f*u,y+12*u,z+rim*u,3*u,1.5f*u,2*u,color);
        }
        box(x-1.5f*u,y+11*u,z-1.5f*u,3*u,2.5f*u,3*u,0xffd457);
    }
    private void log(){
        // All three faces share the same 1/16-block grid, without an applied end cap.
        for(int i=0;i<64;i++){
            float x=1+i/16f;
            for(int j=0;j<16;j++){
                int c=(j*31+i/7)%5==0?0x865030:j%3==0?0x56352a:0x70412a;
                float z=-8+j/16f;
                int a=tint(c,.6f,warmth(x,.5f,z));
                v(x,.5f,z,a);v(x+.0625f,.5f,z,a);v(x+.0625f,.5f,z+.0625f,a);v(x,.5f,z+.0625f,a);
                if(j>=8)continue;
                float y=j/16f;
                a=tint(c,.34f,warmth(x,y,-7)*.8f);
                v(x,y,-7,a);v(x+.0625f,y,-7,a);v(x+.0625f,y+.0625f,-7,a);v(x,y+.0625f,-7,a);
            }
        }
        for(int i=0;i<16;i++)for(int j=0;j<8;j++){
            float y=j/16f,z=-8+i/16f;
            int edge=min(min(i,15-i),min(j,7-j));
            int ring=(int)hypot((i-7.5)*.51,j-3.5);
            int c=edge==0?0x583028:ring%2==0?0xc5854a:0x976135;
            int a=tint(c,.48f,warmth(1,y,z)*.74f);
            v(1,y,z,a);v(1,y,z+.0625f,a);v(1,y+.0625f,z+.0625f,a);v(1,y+.0625f,z,a);
        }
    }
    private void fire(){
        // Frame-stepped tongues with nested white, yellow and orange bands.
        int frame=(int)(t*10)%24;
        float pixel=.067f;
        for(int i=-6;i<=6;i++){
            int h=(int)(12-abs(i)*1.5+2*sin(i*1.7+frame*PI/3)+2*cos(i*.8-frame*PI/4));
            for(int j=0;j<h;j++){
                int edge=min(h-j,7-abs(i));
                int c=edge<=1?0xffff6914:edge<=3?0xffffac16:j>4?0xffffe34b:0xffffffe4;
                float u=pixel*(i-.5f+round(j*.14*sin(frame*PI/4+j*.21)));
                float x=FIRE_X+u*.858f,z=FIRE_Z+u*.514f,y=.28f+j*pixel;
                v(x,y,z,c);v(x+.858f*pixel,y,z+.514f*pixel,c);
                v(x+.858f*pixel,y+pixel,z+.514f*pixel,c);v(x,y+pixel,z,c);
            }
        }
    }
    private void camp(){
        log();
        box(FIRE_X-.62f,.008f,FIRE_Z-.62f,1.24f,.025f,1.24f,0xff190f16);
        for(int j=-1;j<=1;j+=2){
            box(FIRE_X-.55f,.03f,FIRE_Z-.09f+j*.39f,1.10f,.19f,.18f,0xff26131a);
            box(FIRE_X-.09f+j*.39f,.21f,FIRE_Z-.55f,.18f,.18f,1.10f,0xff371711);
        }
        fire();
        for(int i=0;i<16;i++){
            float f=(t*.51f+i*.273f)%1;
            box(FIRE_X+(float)sin(i+f*5)*f*.48f,.65f+f*1.42f,FIRE_Z+(float)cos(i)*.27f,.045f,.06f,.045f,f>.7?0xffde5211:0xffffc43b);
        }
    }
    private static void bend(net.minecraft.client.model.ModelPart part,float a){
        ((Pose.Joint)(Object)part).amd$set(a);
    }
    private void player(DrawContext g,Matrix4f world){
        var client=MinecraftClient.getInstance();
        SkinTextures skin=client.getSkinProvider().getSkinTextures(client.getGameProfile());
        boolean thin=skin.model()==SkinTextures.Model.SLIM;
        if(actor==null||thin!=slim){
            slim=thin;
            var layer=thin?EntityModelLayers.PLAYER_SLIM:EntityModelLayers.PLAYER;
            actor=new PlayerEntityModel<>(client.getEntityModelLoader().getModelPart(layer),thin);
        }
        var p=actor;
        p.child=false;
        float turn=Locomotion.ease((t-3.23f)/.66f);
        float sit=Locomotion.ease((t-3.88f)/.75f);
        float walk=1-Locomotion.ease((t-3.18f)/.55f);
        float path=min(1,t/3.73f);
        float x=entranceX(path);
        float z=entranceZ(path)-.64f*sit;
        float stride=(float)sin(path*PI*17)*walk;
        float lean=(float)sin(sit*PI);
        float bob=.065f*abs(stride);
        float breath=(float)sin(t*2.35);
        p.head.pitch=.15f+.13f*sit+.026f*breath+.23f*lean;
        p.head.yaw=-.14f+sit*(.27f+.15f*(float)sin(t*.72));
        p.body.pitch=0;
        p.leftLeg.pitch=-stride*.69f-1.14f*sit;
        p.rightLeg.pitch=stride*.69f-1.17f*sit;
        p.leftLeg.yaw=-.15f*sit;p.rightLeg.yaw=.15f*sit;
        bend(p.leftLeg,max(0,stride)*.56f+.97f*sit);
        bend(p.rightLeg,max(0,-stride)*.56f+.95f*sit);
        p.leftArm.pitch=.53f*stride-.16f*sit-.62f*lean;
        p.rightArm.pitch=-.53f*stride-.14f*sit-.62f*lean;
        p.leftArm.roll=-.09f-.09f*sit;p.rightArm.roll=.09f+.09f*sit;
        bend(p.leftArm,-.22f-.50f*sit);
        bend(p.rightArm,-.22f-.50f*sit);
        p.jacket.copyTransform(p.body);p.hat.copyTransform(p.head);
        p.leftSleeve.copyTransform(p.leftArm);p.rightSleeve.copyTransform(p.rightArm);
        p.leftPants.copyTransform(p.leftLeg);p.rightPants.copyTransform(p.rightLeg);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        begin(world);
        for(int i=0;i<4;i++){
            float r=.25f+.075f*i;
            box(x-r,.007f+.001f*i,z+sit*.41f-r*.57f,2*r,.001f,r*1.14f,0x830f0b13);
        }
        end();
        var m=g.getMatrices();
        m.push();
        m.multiplyPositionMatrix(world);
        m.translate(x,.75f+bob-.175f*sit,z);
        float heading=(float)atan2(entranceX(path+.005f)-entranceX(path-.005f),-.10f);
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation(heading*(1-turn)+turn*.08f));
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotation(.32f*lean+-.036f*sit+.017f*breath));
        m.scale(-1,-1,-1);
        m.translate(0,-.75f,0);
        var vertex=g.getVertexConsumers().getBuffer(RenderLayer.getEntityCutoutNoCull(skin.texture()));
        p.render(m,vertex,LightmapTextureManager.MAX_LIGHT_COORDINATE,OverlayTexture.DEFAULT_UV,0xffffdab7);
        g.draw();
        m.pop();
    }
    void render(DrawContext g,int w,int h,float seconds){
        t=seconds;
        flame=1+.043f*(float)sin(t*9)+.025f*(float)sin(t*15);
        float s=min(w/15.5f,h/8.5f);
        var world=new Matrix4f().translation(w*.52f,h*.75f,-350).scale(s,-s,14)
                .rotateX(.235f).rotateY(.54f).translate(-FIRE_X,0,-FIRE_Z);
        g.draw();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try{
            sky(w,h);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            begin(world);
            ground();
            camp();
            plants();
            end();
            player(g,world);
            // A soft halo around the fire in screen space, behind the labels.
            var fire=world.transformPosition(FIRE_X,.65f,FIRE_Z,new org.joml.Vector3f());
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            begin(new Matrix4f());
            for(int i=1;i<=26;i++){
                float r=s*.052f*i*flame;
                for(int j=-7;j<=7;j++){
                    float a=r*(float)sqrt(1-j*j/64f);
                    rect(fire.x-a,fire.y+(j-.5f)*r/8,2*a,r/8,i<9?0x0affdf65:0x03ff8010);
                }
            }
            end();
        }finally{
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
}
