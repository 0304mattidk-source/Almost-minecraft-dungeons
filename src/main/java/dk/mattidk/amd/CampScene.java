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

/** Local menu stage, independent of any loaded level. Y is up, the seat runs along X. */
final class CampScene {
    private final Random rng=new Random();
    private BufferBuilder buf;
    private Matrix4f matrix;
    private float t,flame;
    private PlayerEntityModel<?> actor;
    private boolean slim;
    private static final float FIRE_X=1, FIRE_Z=2.5f;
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
        v(width,208,0,0xff425eb7);v(0,208,0,0xff425eb7);
        rect(0,208,width,242,0xff23356b);
        for(int i=0;i<330;i++){
            int x=rng.nextInt((int)width),y=rng.nextInt(143);
            int a=(int)(125+85*sin(t*.9+i));
            rect(x,y,i%6==0?2:1,2,(a<<24)|0xd5eaff);
        }
        float moon=width*.736f;
        for(int i=30;i>0;i--){
            float r=13+i*2;
            rect(moon-r,68-r,r*2,r*2,0x054e94ff);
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
            int c=new int[]{0xff233572,0xff17275b,0xff101c42}[j];
            for(int x=0;x<width;x+=4){
                float k=x/width;
                int y=(int)(146+23*j+14*sin(x*.023+j*5)+6*sin(x*.061+j)-abs(k-.5)*95+rng.nextInt(6));
                rect(x,y,4,235-y,c);
                if(j>0 && rng.nextInt(4)==0) fir(x,y+3,3+rng.nextInt(j*5),c);
            }
        }
        for(int i=0;i<250;i++){
            int z=rng.nextInt(115);
            float x=rng.nextFloat()*width;
            rect(x+(float)sin(t+i)*2,224+z,2+rng.nextInt(23),1,
                    abs(x-moon)<36?0x777ebaff:0x443d63ac);
        }
        for(int i=0;i<2;i++){
            float center=width*(.32f+i*.24f);
            for(int j=-12;j<=12;j++){
                float edge=184+abs(j)*2;
                rect(center+j*5,edge,5,234-edge,0xff111d43);
            }
        }
        for(int i=0;i<33;i++){
            int x=(int)(width*(.32+(i%2)*.24+(rng.nextFloat()-.5)*.11)), y=186+rng.nextInt(28);
            rect(x,y,10,9,0xff262042);rect(x-2,y-2,14,3,0xff10122b);
            rect(x+2,y+2,2,2,0xffffbd53);rect(x-2,y-2,10,10,0x24ff791b);
        }
        for(int i=0;i<150;i++){
            float x=rng.nextFloat()*width;
            int y=(int)(302-abs(x/width-.52)*198+18*sin(x*.025));
            int c=i%2==0?0xff0a1532:0xff0b1936;
            rect(x,y,19,450-y,c);
            fir(x,y+6,5+rng.nextInt(13),c);
        }
        end();
    }
    private void fir(float x,float y,int size,int c){
        rect(x-1,y-size*3,3,size*3+4,c);
        for(int k=0;k<6;k++){
            float r=size*(.88f-.14f*k);
            rect(x-r,y-size*(.8f+.46f*k),r*2,size*.55f,c);
        }
    }
    private static int tint(int c,float light,float heat){
        int r=min(255,(int)((c>>16&255)*(light*.65f+heat*1.52f)+heat*38));
        int g=min(255,(int)((c>>8&255)*(light*.79f+heat*.85f)+heat*13));
        int b=min(255,(int)((c&255)*(light*1.36f+heat*.28f)+light*9));
        return 0xff000000|r<<16|g<<8|b;
    }
    private float warmth(float x,float y,float z){
        float dx=x-FIRE_X,dz=z-FIRE_Z;
        return flame*max(0,1.18f/(1+.38f*(dx*dx+dz*dz+y*y))-.083f);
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
        for(int x=-11;x<=11;x++)for(int z=-7;z<12;z++){
            float depth=-.42f*x+.91f*z;
            if(depth< -3.1f+.6f*sin(x*1.54))continue;
            float y= x>=6 && z<4 ? (x>=6?1.36f:.68f) : z<=-3 && x>0?.68f:0;
            boolean earth=pow(x*.92,2)+pow(z-1,2)<8+rng.nextFloat()*4;
            int green=rng.nextBoolean()?0x527341:0x496b39;
            int soil=rng.nextBoolean()?0xa07453:0x95684c;
            int col=earth?soil:green;
            box(x,y-1.42f,z,1,1.21f,1,0x654130);
            box(x,y-.21f,z,1,.21f,1,col);
            for(int j=0;j<7;j++){
                float s=.125f;
                box(x+rng.nextInt(7)*s,y,z+rng.nextInt(8)*s,s*2,.004f,s,
                    (earth?0xb08053:0x60843e)-(rng.nextBoolean()?0:0x282011));
            }
            if(!earth && rng.nextInt(3)==0){
                for(int j=0;j<6;j++){
                    float a=x+.18f+rng.nextFloat()*.5f,b=z+rng.nextFloat()*.6f;
                    box(a,y,b,.056f,.13f+rng.nextFloat()*.24f,.055f,0x78a43d);
                }
                if(rng.nextBoolean())flower(x+.48f,y,z+.45f);
            }
            float screenX=.91f*x+.42f*z;
            if(abs(screenX)>6.35 && depth<4 && rng.nextInt(5)==0){
                float height=1.5f+rng.nextFloat()*2;
                box(x,y,z,.42f,height,.42f,0x433034);
                for(int j=0;j<4;j++){
                    float r=1.24f-j*.28f;
                    box(x+.21f-r,y+height-1+j*.68f,z+.21f-r,r*2,.87f,r*2,0x183a40+j*0x040704);
                }
            }
        }
        for(int j=0;j<5;j++)flower(-2.2f+j*.36f,0,4+rng.nextFloat());
        for(int j=0;j<15;j++)box(3+rng.nextFloat()*3,0,5+rng.nextFloat()*2,1,.4f+rng.nextFloat()*1.25f,1,0x224633);
    }
    private void flower(float x,float y,float z){
        box(x,y,z,.04f,.32f,.04f,0x54943f);
        box(x-.09f,y+.3f,z-.09f,.21f,.07f,.21f,0xaa86fc);
        box(x-.04f,y+.37f,z-.04f,.11f,.05f,.11f,0xffd686);
    }
    private void camp(){
        // Horizontal split log with end grain and strips of bark.
        box(-3.24f,0,-.4f,4.35f,.72f,.8f,0x8e4829);
        for(int j=0;j<4;j++){
            float r=.35f-.081f*j;
            box(-3.25f-.008f*j,.36f-r,-r,.02f,2*r,2*r,j%2==0?0xd29350:0x94582f);
        }
        for(int j=0;j<30;j++)box(-3.21f+rng.nextFloat()*3.92f,.04f+rng.nextFloat()*.57f,.4f,.35f,.055f,.018f,0x5b301f);
        for(int j=0;j<5;j++)box(-3.24f,.72f,-.4f+j*.16f,4.35f,.01f,.16f,j%2==0?0xbd7541:0xaa633a);
        // Fire pit, split wood, glowing coal and rising sparks.
        for(int i=0;i<12;i++){
            float a=i*.523599f;
            box(FIRE_X+.72f*(float)cos(a)-.14f,0,FIRE_Z+.72f*(float)sin(a)-.14f,.29f,.16f+rng.nextFloat()*.13f,.29f,0x786169);
        }
        for(int j=-1;j<=1;j+=2){
            box(.35f,.1f,2.4f+j*.29f,1.3f,.21f,.2f,0x51241b);
            box(.9f+j*.28f,.30f,1.89f,.2f,.19f,1.22f,0x592512);
        }
        for(int j=0;j<34;j++){
            float f=(t*(1+rng.nextFloat())+j*.314f)%1;
            float r=(1-f)*.32f+.04f;
            float dx=(rng.nextFloat()-.5f)*r*1.6f;
            float dz=(rng.nextFloat()-.5f)*r*1.6f;
            box(1+dx-r*.5f+.09f*(float)sin(t*5+f*3),.25f+f*.97f,2.5f+dz-r*.5f,r,.23f,r,
                f>.72f?0xffff6910:f>.43f?0xffffbb18:0xfffff690);
        }
        for(int i=0;i<18;i++){
            float f=(t*.51f+i*.273f)%1;
            box(1+(float)sin(i+f*5)*f*.48f,.65f+f*1.76f,2.5f+(float)cos(i)*.27f,.045f,.06f,.045f,f>.7?0xffde5211:0xffffc43b);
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
        float turn=Locomotion.ease((t-1.93f)/.58f);
        float sit=Locomotion.ease((t-2.46f)/.75f);
        float walk=1-Locomotion.ease((t-1.83f)/.57f);
        float path=min(1,t/2.39f);
        float x=-1.35f+6.85f*(1-path)*(1-.28f*path);
        float z=.88f+.18f*(float)sin(PI*path)-.57f*sit;
        float stride=(float)sin(path*PI*10)*walk;
        float lean=(float)sin(sit*PI);
        float bob=.065f*abs(stride);
        float breath=(float)sin(t*2.35);
        p.head.pitch=.15f+.13f*sit+.026f*breath+.23f*lean;
        p.head.yaw=-.14f+sit*(.27f+.15f*(float)sin(t*.72));
        p.body.pitch=0;
        p.leftLeg.pitch=-stride*.69f-1.31f*sit;
        p.rightLeg.pitch=stride*.69f-1.42f*sit;
        p.leftLeg.yaw=-.15f*sit;p.rightLeg.yaw=.15f*sit;
        bend(p.leftLeg,max(0,stride)*.56f+1.14f*sit);
        bend(p.rightLeg,max(0,-stride)*.56f+1.15f*sit);
        p.leftArm.pitch=.53f*stride-.55f*sit-.62f*lean;
        p.rightArm.pitch=-.53f*stride-.42f*sit-.62f*lean;
        p.leftArm.roll=-.09f-.09f*sit;p.rightArm.roll=.09f+.09f*sit;
        bend(p.leftArm,-.22f-.69f*sit);
        bend(p.rightArm,-.22f-.78f*sit);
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
        m.translate(x,.75f+bob+.095f*sit,z);
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation(-1.57f+turn*1.86f));
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotation(.32f*lean+.055f*sit+.017f*breath));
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
        var world=new Matrix4f().translation(w*.483f,h*.63f,-350).scale(s,-s,14)
                .rotateX(.34f).rotateY(.43f);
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
            end();
            player(g,world);
            // A soft halo around the fire in screen space, behind the labels.
            var fire=world.transformPosition(1,.74f,2.5f,new org.joml.Vector3f());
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
                    rect(fire.x-a,fire.y+(j-.5f)*r/8,2*a,r/8,i<9?0x0affc525:0x04ff8010);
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
