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
    private void band(float left,float right,float y,float nextLeft,float nextRight,float bottom,int c){
        v(left,y,0,c);v(right,y,0,c);v(nextRight,bottom,0,c);v(nextLeft,bottom,0,c);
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
        for(int i=0;i<15;i++){
            float x=(rng.nextFloat()*(width+250)+t*(.9f+i%3))%(width+250)-145;
            int y=14+rng.nextInt(94);
            if(abs(x+66-moon)<90 && abs(y-68)<27)continue;
            for(int k=0;k<5;k++){
                int length=26+rng.nextInt(68),rise=rng.nextInt(14);
                rect(x+k*20,y-rise,length,12+rise,0x571a2d64);
                rect(x+k*20,y-rise,length,4,0x352e4979);
                rect(x+k*20,y+6,length,6,0x66081538);
            }
        }
        // Layered banks. The winding channel widens toward the clearing.
        for(int j=0;j<3;j++){
            int c=new int[]{0xff142e7e,0xff0e245e,0xff0b1740}[j];
            float last=0;
            for(int x=0;x<width;x+=4){
                float k=x/width;
                int y=(int)(125+19*j+12*sin(x*.023+j*5)+6*sin(x*.061+j)-abs(k-.5)*95+rng.nextInt(6));
                if(x>0){
                    v(x-4,last,0,c);v(x,y,0,c);v(x,331,0,c);v(x-4,331,0,c);
                }
                if(x+4>=width)rect(x,y,4,331-y,c);
                last=y;
                if(rng.nextInt(4)==0)fir(x,y+3,4+rng.nextInt(4+j*4),c);
            }
        }
        for(int y=128;y<315;y+=3){
            float d=(y-128)/187f;
            float bend=.495f+.062f*(float)sin(12*d+1)+.022f*(float)sin(26*d);
            float mid=width*bend;
            float r=10+120*d+13*(float)sin(17*d);
            int blue=(int)(d*24);
            float next=d+3f/187;
            float mid2=width*(.495f+.062f*(float)sin(12*next+1)+.022f*(float)sin(26*next));
            float r2=10+120*next+13*(float)sin(17*next);
            band(mid-r,mid+r,y,mid2-r2,mid2+r2,y+3,0xff18419e-blue*0x000104);
            for(int k=0;k<4;k++){
                float u=r*(rng.nextFloat()*1.8f-.9f);
                rect(mid+u+2*(float)sin(t+k+y),y+rng.nextInt(3),2+rng.nextInt(12),1,0x263e79d7);
            }
            if(y%9!=2)continue;
            for(int side:new int[]{-1,1}){
                float x=mid+side*(r+3);
                rect(x-8,y-6,19,10,0xff0d1d46);
                rect(x-8,y-6,19,3,0xff26386e);
                if(rng.nextBoolean())fir(x,y-4,2+rng.nextInt(5),0xff0a193b);
            }
        }
        // A shared contour anchors foundations, roofs and reflected lights.
        for(int i=0;i<2;i++){
            int center=(int)(width*(.365f+i*.225f));
            int water=174+i*4;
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
                band(x+2,x+7,y-4,x-1,x+10,y-2,0xff17132f);
                rect(x+2,y+2,2,2,0xffffbd53);
                rect(x+5,y+2,2,2,0xffde6528);
                for(int r=2;r<10;r+=2)rect(x+4-r/2,y+3-r/2,r,r,0x15ff7519);
                for(int k=0;k<4;k++)rect(x+2+(float)sin(k*4+t),water+k*3,4,1,0x42ff9b40);
            }
        }
        // Soft pools of reflected village light and valley mist.
        for(int i=0;i<2;i++){
            float cx=width*(.365f+i*.225f);
            for(int j=25;j>0;j--){
                float r=j*2.7f;
                for(int k=-6;k<6;k++){
                    float a=r*(float)sqrt(1-pow((k+.5)/6,2));
                    rect(cx-a,155+k*r*.072f,2*a,r*.072f,i==0?0x02e46a32:0x038e567b);
                }
            }
        }
        for(int i=0;i<150;i++){
            float x=rng.nextFloat()*width;
            int y=(int)(328-abs(x/width-.52)*198+18*sin(x*.025));
            int c=i%2==0?0xff0a1532:0xff0b1936;
            rect(x,y,19,450-y,c);
            fir(x,y+6,5+rng.nextInt(13),c);
        }
        end();
        valleyFog(width,h);
    }
    private void valleyFog(float width,int h){
        if(!Options.SHADERS.on())return;
        begin(new Matrix4f().scale(h/450f,h/450f,1));
        // Three independent soft bands with staggered breaks over the river.
        for(int layer=0;layer<3;layer++){
            float phase=t*(.065f+.024f*layer)+layer*2.7f;
            for(int i=0;i<80;i++){
                float x=i*width/80;
                float y=161+layer*31+9*(float)sin(i*.1+phase);
                float mask=.5f+.5f*(float)sin(i*.19+phase);
                for(int j=-4;j<=4;j++){
                    int alpha=round((4+9*mask)*(1-j*j/20f));
                    rect(x,y+5*j,width/80,5,(alpha<<24)|0x728ede);
                }
            }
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
        return 136+island*4+abs(j)/3*7;
    }
    private void fir(float x,float y,int size,int c){
        rect(x-1,y-size*3,3,size*3+4,c);
        for(int k=0;k<6;k++){
            float r=size*(.88f-.14f*k);
            float bottom=y-size*(.8f+.46f*k)+size*.55f;
            float tip=k==5?0:r*.56f;
            band(x-tip,x+tip,bottom-size*.76f,x-r,x+r,bottom,c);
        }
    }
    private static int tint(int c,float light,float heat){
        int r=min(255,(int)((c>>16&255)*(light*.55f+heat*1.21f)+heat*24));
        int g=min(255,(int)((c>>8&255)*(light*.79f+heat*.86f)+heat*12));
        int b=min(255,(int)((c&255)*(light*1.54f+heat*.28f)+light*12));
        return 0xff000000|r<<16|g<<8|b;
    }
    private float warmth(float x,float y,float z){
        float dx=x-LIGHT_X,dz=z-LIGHT_Z,dy=y-LIGHT_Y;
        return flame*CampLight.falloff(dx*dx+dz*dz+dy*dy);
    }
    private void box(float x,float y,float z,float w,float h,float d,int rgb){
        int a=rgb,b=rgb,c=rgb;
        float X=x+w,Y=y+h,Z=z+d;
        v(x,Y,z,a);v(X,Y,z,a);v(X,Y,Z,a);v(x,Y,Z,a);
        v(x,y,Z,b);v(X,y,Z,b);v(X,Y,Z,b);v(x,Y,Z,b);
        v(x,y,z,c);v(x,y,Z,c);v(x,Y,Z,c);v(x,Y,z,c);
    }
    // Sample at shared world coordinates, including the overhanging grass edge.
    private void sideVertex(float x,float y,float z,boolean west,int color,float offset){
        float facing=west?x-LIGHT_X:LIGHT_Z-z;
        float gain=.66f+.105f*min(4,max(0,facing));
        int lit=tint(color,west?.33f:.35f,warmth(x,y,z)*gain);
        v(west?x-offset:x,y,west?z:z+offset,lit);
    }
    private void cliff(float x,float low,float high,float z,float u,float width,int color,float offset){
        sideVertex(x+u,low,z+1,false,color,offset);
        sideVertex(x+u+width,low,z+1,false,color,offset);
        sideVertex(x+u+width,high,z+1,false,color,offset);
        sideVertex(x+u,high,z+1,false,color,offset);
        sideVertex(x,low,z+u,true,color,offset);
        sideVertex(x,low,z+u+width,true,color,offset);
        sideVertex(x,high,z+u+width,true,color,offset);
        sideVertex(x,high,z+u,true,color,offset);
    }
    private static int soil(boolean dark){return dark?0x897152:0x927354;}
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
                // Match the path's soil variation within blocks instead of alternating whole walls.
                for(int row=0;row<5;row++)for(int col=0;col<4;col++){
                    float high=y-.20f-row*.25f;
                    int hash=(x*31+z*13+row*7+col)*0x9e3779b9;
                    cliff(x,row==4?y-1.5f:high-.25f,high,z,col*.25f,.25f,soil(hash<0),0);
                }
                cliff(x,y-.20f,y,z,0,1,0x4e8d2b,0);
                for(int k=0;k<8;k++){
                    int seed=(x*71+z*79+k*11+k*k)&7;
                    float a=y-.2f,b=a-.023f*seed,u=k*.125f;
                    cliff(x,b,a,z,u,.125f,0x4e8d2b,.001f);
                }
            }
            float dirt=switch(tile){case '1'->.20f;case '2'->.56f;case '3'->.90f;case 'D'->1;default->0;};
            int n=(dirt>0 && dirt<1)?8:4;
            for(int u=0;u<n;u++)for(int v=0;v<n;v++){
                float a=x+(float)u/n,b=z+(float)v/n,s=1f/n;
                int color=rng.nextFloat()<dirt ? soil(rng.nextBoolean())
                    : (rng.nextBoolean()?0x518237:0x467c32);
                top(a,y,b,color);top(a+s,y,b,color);top(a+s,y,b+s,color);top(a,y,b+s,color);
            }
        }
    }
    private void top(float x,float y,float z,int color){
        float light=warmth(x,y,z)*(y>0?1.1f:.79f);
        float sky=.21f+.16f*max(0,1-abs(x-3)*.10f);
        v(x,y,z,tint(color,sky,light));
    }
    private final CampMaterial material=new CampMaterial();
    private void surfaces(){
        material.beginGrass(matrix,flame);
        CampGrass.draw(material,t);
        material.end();
        material.begin(matrix,"spruce_planks",flame);
        for(int j=-1;j<=1;j+=2){
            beam(FIRE_X,FIRE_Z+j*.39f,.03f,false);
            beam(FIRE_X+j*.39f,FIRE_Z,.21f,true);
        }
        material.end();
    }
    private void beam(float x,float z,float y,boolean alongZ){
        float h=y+.18f;
        float dx=alongZ?0:.55f,dz=alongZ?.55f:0;
        float sx=alongZ?.09f:0,sz=alongZ?0:-.09f;
        for(int side:new int[]{-1,1}){
            float X=x+side*sx,Z=z+side*sz;
            int c=(X-FIRE_X)*side*sx+(Z-FIRE_Z)*side*sz<0?0xffffda94:0x83bb916f;
            material.vertex(X-dx,y,Z-dz,0,.24f,c);material.vertex(X+dx,y,Z+dz,1,.24f,c);
            material.vertex(X+dx,h,Z+dz,1,0,c);material.vertex(X-dx,h,Z-dz,0,0,c);
            X=x+side*dx;Z=z+side*dz;
            c=0x8ddda274;
            material.vertex(X-sx,y,Z-sz,0,.73f,c);material.vertex(X+sx,y,Z+sz,.23f,.73f,c);
            material.vertex(X+sx,h,Z+sz,.23f,.5f,c);material.vertex(X-sx,h,Z-sz,0,.5f,c);
        }
        int c=0xffffdcad;
        material.vertex(x-dx-sx,h,z-dz-sz,0,.5f,c);material.vertex(x+dx-sx,h,z+dz-sz,1,.5f,c);
        material.vertex(x+dx+sx,h,z+dz+sz,1,.74f,c);material.vertex(x-dx+sx,h,z-dz+sz,0,.74f,c);
    }
    private final CampFoliage foliage=new CampFoliage();
    private void plants(){
        for(var p:PLANTS){
            float d=depth(p.x(),p.y(),p.z());
            if(d<2 || abs((p.x()-EYE_X)*cos(YAW)+(p.z()-EYE_Z)*sin(YAW))>d*.85+1)continue;
            if(p.kind()==SHORT || p.kind()==TALL)continue;
            for(int i=0;i<(p.kind()==BLUET?3:1);i++){
                double angle=p.yaw()+i*2*PI/3;
                float dx=(float)cos(angle),dz=(float)sin(angle);
                float x=p.x(),y=p.y(),z=p.z(),size=p.scale();
                if(p.kind()==BLUET){
                    flower(x+.25f*dx,y,z+.25f*dz,size*(.69f+.11f*i),i==1?0xc1aaff:0x9487ff);
                }else flower(x,y,z,size,p.kind()==TULIP?0xff839c:0x668dff);
            }
        }
    }
    // Cup-shaped flowers. Each petal is a curved strip with a rounded tip.
    private void flower(float x,float base,float z,float size,int color){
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
    // Turn the bark UVs along the seat. The lower half is buried.
    private void seat(){
        material.begin(matrix,"stripped_spruce_log",flame);
        int top=0xffffe8d0,side=0xd5ffceb2,base=0xaac09b89;
        for(int x=1;x<5;x++){
            material.vertex(x,.5f,-8,0,0,top);
            material.vertex(x+1,.5f,-8,0,1,top);
            material.vertex(x+1,.5f,-7,1,1,top);
            material.vertex(x,.5f,-7,1,0,top);
            material.vertex(x,0,-7,.5f,0,base);
            material.vertex(x+1,0,-7,.5f,1,base);
            material.vertex(x+1,.5f,-7,0,1,side);
            material.vertex(x,.5f,-7,0,0,side);
        }
        material.end();
        material.begin(matrix,"stripped_spruce_log_top",flame);
        material.vertex(1,0,-8,0,.5f,base);
        material.vertex(1,0,-7,1,.5f,base);
        material.vertex(1,.5f,-7,1,0,side);
        material.vertex(1,.5f,-8,0,0,side);
        material.end();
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
        box(FIRE_X-.62f,.008f,FIRE_Z-.62f,1.24f,.025f,1.24f,0xff190f16);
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
        float heat=min(1,warmth(x,1,z));
        int tint=0xffff0000 | (int)(206+38*heat)<<8 | (int)(179+26*heat);
        try{
            RenderSystem.setShaderLights(new org.joml.Vector3f(.48f,-.2f,.86f).normalize(),
                new org.joml.Vector3f(-.39f,.55f,.76f).normalize());
            p.render(m,vertex,LightmapTextureManager.MAX_LIGHT_COORDINATE,OverlayTexture.DEFAULT_UV,tint);
            g.draw();
        }finally{
            DiffuseLighting.enableGuiDepthLighting();
            m.pop();
        }
    }
    void render(DrawContext g,int w,int h,float seconds,float actorTime){
        t=seconds;
        flame=Options.SHADERS.on()?CampLight.intensity(t):1;
        float distance=depth(FIRE_X,0,FIRE_Z);
        float s=focal(w,h)/distance;
        var world=new Matrix4f().translation(w*.5f,h*.5f,-350).scale(s,-s,14)
                .translate(0,0,distance).rotateX(PITCH).rotateY(YAW).translate(-EYE_X,-EYE_Y,-EYE_Z);
        g.draw();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try{
            CampBackdrop.draw(w,h,()->sky(w,h));
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            // Perspective divide about the centre, preserving GUI depth at the fire.
            var gui=new Matrix4f(RenderSystem.getProjectionMatrix());
            var sort=RenderSystem.getVertexSorting();
            var lens=new Matrix4f().translation(w*.5f,h*.5f,-350)
                .mul(new Matrix4f().m23(-1f/(14*distance))).translate(-w*.5f,-h*.5f,350);
            var view=RenderSystem.getModelViewMatrix();
            RenderSystem.setProjectionMatrix(new Matrix4f(gui).mul(view).mul(lens).mul(new Matrix4f(view).invert()),sort);
            try{
                begin(world);
                ground();
                camp();
                plants();
                end();
                surfaces();
                seat();
                foliage.draw(world,t,flame,w,h);
                if(actorTime>=0)player(g,world,actorTime);
            }finally{ RenderSystem.setProjectionMatrix(gui,sort); }
            // A soft halo around the fire in screen space, behind the labels.
            var fire=lens.transformProject(world.transformPosition(FIRE_X,.65f,FIRE_Z,new org.joml.Vector3f()));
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
