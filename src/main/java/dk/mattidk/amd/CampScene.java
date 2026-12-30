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
            for(int j:i==0?new int[]{-6,-1,5}:new int[]{-4,2}){
                int x=center+j*5,base=terrace(j,i)+7+Math.floorMod(j,3)*4,high=6+Math.floorMod(j*5+i,7);
                int y=base-high;
                rect(x,y,9,base-y,0xff301e32);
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
    // Exact endpoints shared with the horizontal faces, no recessed top or gap.
    private void cliff(float x,float low,float high,float z,int color){
        float light=warmth(x+.5f,high,z+.5f);
        int a=tint(color,.39f,light*.84f),b=tint(color,.28f,light*.52f);
        v(x,low,z+1,a);v(x+1,low,z+1,a);v(x+1,high,z+1,a);v(x,high,z+1,a);
        v(x,low,z,b);v(x,low,z+1,b);v(x,high,z+1,b);v(x,high,z,b);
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
                cliff(x,y-1.5f,y-.20f,z,0x795335);
                cliff(x,y-.20f,y,z,0x53782e);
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
    // BP_Lobby3D PlainsBush 12–15, relative to the terrain origin. The local
    // models have a fixed base and independent branches sharing a moving gust.
    private void plants(){
        shrub(1.2f,.5f,3,1.3f,1.18f);
        shrub(1.7f,0,5,1.95f,1.6f);
        shrub(4.7f,0,5.5f,1.55f,1.6f);
        shrub(-1.8f,0,-9,1.65f,1.5f);
        flower(-1.36f,.61f,.83f,0xb998ff);
        flower(-.94f,1.04f,1.18f,0x9487ff);
        flower(-.48f,1.18f,.89f,0xceadff);
        flower(-.33f,.78f,.65f,0xffdca5);
        flower(5.89f,-7.85f,.95f,0x9b85ff);
        flower(5.56f,-7.65f,.69f,0xc0adff);
        flower(6.16f,-7.99f,.61f,0x9775de);
    }
    private void shrub(float x,float y,float z,float radius,float h){
        var leaves=new Random((long)(z*425));
        float gust=.049f*(float)sin(t*1.63+x-z*.5)+.019f*(float)sin(t*3.1+x);
        // Overlapping groups follow the terrain axes. Only their tips flutter.
        for(int i=0;i<9;i++){
            float a=(i%3-1)*.52f,b=(i/3-1)*.52f;
            float crown=h*(1-.49f*(a*a+b*b)-leaves.nextFloat()*.26f);
            float cx=x+a*radius,cz=z+b*radius;
            float r=.30f*radius;
            box(cx-r,y-.48f,cz-r,r*2,crown+.33f,r*2,0x1b321e);
            for(int j=0;j<52;j++){
                float u=leaves.nextFloat()*2-1,w=leaves.nextFloat()*2-1;
                float dx=u*r,dz=w*r;
                float level=.96f;
                if(j%3!=0){
                    level=leaves.nextFloat();
                    if(j%3==1)dx=-r;else dz=r;
                }
                float px=cx+dx,py=y+crown*level,pz=cz+dz;
                float wind=(gust+.024f*(float)sin(3*t+dx*4+pz*3))*level;
                float length=.13f+leaves.nextFloat()*.18f;
                float angle=leaves.nextFloat()*6.283f;
                float ax=length*(float)cos(angle),az=length*(float)sin(angle);
                float rise=length*(leaves.nextFloat()-.55f)+wind*.48f;
                float light=.25f+.43f*level;
                int green=leaves.nextBoolean()?0x3c682c:0x38553b;
                int col=tint(green,light,warmth(px,py,pz)*.55f);
                int tip=tint(green,light*1.17f,warmth(px,py,pz)*.66f);
                px+=wind*.48f;
                v(px,py,pz,col);
                v(px+ax*.62f-az*.40f,py+rise*.6f+.035f,pz+az*.62f+ax*.40f,col);
                v(px+ax+wind,py+rise,pz+az,tip);
                v(px+ax*.62f+az*.40f,py+rise*.6f+.035f,pz+az*.62f-ax*.40f,tip);
            }
        }
    }

    // Cup-shaped flowers. Each petal is a curved strip with a rounded tip.
    private void flower(float x,float z,float size,int color){
        float base=height((int)floor(x),(int)floor(z));
        float h=.49f*size;
        float sway=.039f*(float)sin(t*1.8f+x*3+z);
        float cx=x+sway,cy=base+h;
        for(int i=0;i<8;i++){
            double a=i*PI/4,b=a+PI/4;
            int c=tint(0x74a038,.61f,warmth(x,base,z));
            float u=.016f*(float)cos(a),w=.016f*(float)sin(a);
            float U=.016f*(float)cos(b),W=.016f*(float)sin(b);
            v(x+u,base,z+w,c);v(x+U,base,z+W,c);v(cx+U,cy,z+W,c);v(cx+u,cy,z+w,c);
        }
        for(int i=0;i<2;i++){
            float q=i==0?1:-1,y=base+h*(.32f+i*.21f);
            v(x,y,z,0xff344a1c);v(x+.10f*q,y+.06f,z-.07f,0xff557130);
            v(x+.19f*q,y+.17f,z,0xff76913d);v(x+.09f*q,y+.04f,z+.07f,0xff445d2b);
        }
        float heat=warmth(cx,cy,z)*.45f;
        for(int i=0;i<6;i++){
            double a=i*PI/3+x;
            float dx=(float)cos(a),dz=(float)sin(a);
            for(int k=0;k<10;k++){
                for(int corner=0;corner<4;corner++){
                    float f=(k+(corner==1||corner==2?1:0))*.1f;
                    float r=f*.235f*size;
                    float side=(corner<2?1:-1)*.094f*size*(float)sqrt(max(0,1-pow(2*f-1,2)));
                    float oz=dz*r+dx*side;
                    float y=cy+size*(.15f*f*f-.061f*f*f*f)-oz*.36f;
                    v(cx+dx*r-dz*side,y,z+oz,tint(color,.69f+.48f*f,heat));
                }
            }
        }
        for(int j=0;j<16;j++){
            double a=j*PI/8,b=a+PI/8;
            float r=.054f*size;
            v(cx,cy+r,z,0xffffefae);
            v(cx+r*(float)cos(a),cy,z+r*(float)sin(a),0xffd28625);
            v(cx+r*(float)cos(b),cy,z+r*(float)sin(b),0xffffb134);
            v(cx,cy+r,z,0xffffefae);
        }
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
    }
    // A full log extends from -0.5 to +0.5. Only its upper half clears the soil.
    private void endGrain(){
        RenderSystem.setShaderTexture(0,net.minecraft.util.Identifier.ofVanilla("textures/block/oak_log_top.png"));
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        int bottom=0xff633f41,top=0xffae806a;
        buf.vertex(matrix,1,0,-8).texture(0,.5f).color(bottom);
        buf.vertex(matrix,1,0,-7).texture(1,.5f).color(bottom);
        buf.vertex(matrix,1,.5f,-7).texture(1,0).color(top);
        buf.vertex(matrix,1,.5f,-8).texture(0,0).color(top);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
    // Eight phases per lick. Accumulate light on one pixel grid so overlapping
    // flames share a hot core without z-fighting or a rectangular silhouette.
    private final int[] heat=new int[25*32];
    private static final int[] colors={0,0xffff5a0e,0xffff9114,0xffffbd1c,0xffffde38,0xffffef78,0xfffff8b8,0xffffffeb};
    private void lick(int frame,int offset,int base,int side,int tall){
        int age=frame&7;
        int radius=age<=3?age+1:8-age;
        int rise=age*age/5;
        int height=radius*2+tall*radius/4;
        for(int j=0;j<height;j++){
            float v=(j+.5f)/height;
            float dx=side*(v*(1.9f+age*.25f)-.8f*(float)sin(6*v+frame*.6));
            int cx=offset+round(dx);
            int half=round((radius-.45f)*(1-abs(v-.36f)*1.48f));
            int y=base+rise+j;
            for(int i=-half;i<=half;i++){
                int x=cx+i+12;
                if(x<0 || x>=25 || y>=32)continue;
                int strength=1+half-abs(i)+(v<.55f?1:0);
                heat[y*25+x]+=strength;
            }
        }
    }
    private void fire(){
        java.util.Arrays.fill(heat,0);
        int frame=(int)(t*12);
        // Keep a low bed of embers between the logs as the tips lift away.
        for(int x=-5;x<=5;x++){
            int bed=3-abs(x)/2+round(.6f*(float)sin(frame*.8+x));
            for(int j=0;j<=bed;j++)heat[25*j+12+x]=max(1,bed+1-j);
        }
        lick(frame,0,0,0,6);
        lick(frame+4,0,0,0,5);
        lick(frame+2,-3,0,-1,3);
        lick(frame+6,3,0,1,3);
        lick(frame+1,round(1.6f*(float)sin(frame*.4)),3,frame%16<8?1:-1,6);
        for(int i=0;i<9;i++){
            int age=(frame+i*7)%23;
            int column=round((float)sin(i*4.3+age*.26)*(3+age*.32f));
            int idx=(9+age)*25+column+12;
            heat[idx]+=age<9?5:age<17?3:1;
        }
        float pixel=.058f,dx=.858f*pixel,dz=.514f*pixel;
        for(int i=0;i<heat.length;i++){
            if(heat[i]==0)continue;
            int c=colors[min(7,heat[i])];
            float u=i%25-12.5f,x=FIRE_X+dx*u,z=FIRE_Z+dz*u,y=.285f+(i/25)*pixel;
            v(x,y,z,c);v(x+dx,y,z+dz,c);
            v(x+dx,y+pixel,z+dz,c);v(x,y+pixel,z,c);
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
    }
    private static void bend(net.minecraft.client.model.ModelPart part,float a){
        ((Pose.Joint)(Object)part).amd$set(a);
    }
    private void player(DrawContext g,Matrix4f world,float t){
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
    void render(DrawContext g,int w,int h,float seconds,float actorTime){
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
            endGrain();
            if(actorTime>=0)player(g,world,actorTime);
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
