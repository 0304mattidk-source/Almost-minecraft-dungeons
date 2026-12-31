package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import java.util.ArrayList;
import static java.lang.Math.*;
import static dk.mattidk.amd.CampLayout.*;
import static dk.mattidk.amd.CampMesh.Vertex;

/** A mesh and cutout material per variant, shared across every lobby instance. */
final class CampFoliage {
    private record Model(CampMesh mesh,Identifier texture,boolean textured){}
    private final Model[] bushes=new Model[4],trees=new Model[3];
    private static int revision;
    private int loaded=-1;
    static void registerReload(){
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
            new SimpleSynchronousResourceReloadListener(){
                public Identifier getFabricId(){return Identifier.of("almost_minecraft_dungeons","camp_models");}
                public void reload(ResourceManager manager){revision++;}
            });
    }
    private static Model load(String name,boolean spruce,int variant){
        var resources=MinecraftClient.getInstance().getResourceManager();
        var asset=Identifier.of("almost_minecraft_dungeons","camp/"+name+".mesh");
        var png=Identifier.of("almost_minecraft_dungeons","camp/"+(spruce?"spruce":"bush")+".png");
        if(resources.getResource(asset).isPresent() && resources.getResource(png).isPresent()){
            try(var in=resources.open(asset)){
                return new Model(CampMesh.read(in),png,true);
            }catch(Exception e){
                com.mojang.logging.LogUtils.getLogger().warn("Invalid camp model {}",asset,e);
            }
        }
        var shape=new Shape();
        if(spruce)shape.spruce(variant);else shape.bush(variant);
        return new Model(new CampMesh(shape.vertices.toArray(Vertex[]::new)),
            Identifier.ofVanilla("textures/block/"+(spruce?"spruce":"oak")+"_leaves.png"),false);
    }
    void draw(Matrix4f world,float time,float flame,int w,int h){
        if(loaded!=revision){
            for(int i=0;i<4;i++)bushes[i]=load("sm_plainsbush_0"+(i+1),false,i);
            for(int i=0;i<3;i++)trees[i]=load("sm_tree_spruce_3x3_var"+(i+1),true,i);
            loaded=revision;
        }
        float slope=w*.5f/focal(w,h);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        for(var p:TREES)render(trees[p.variant()-1],world,p.x(),p.y(),p.z(),-181.45976f,true,time,flame,slope);
        for(var b:BUSHES)render(bushes[b.variant()-1],world,b.east(),b.up(),b.south(),b.yaw(),false,time,flame,slope);
    }
    private void render(Model model,Matrix4f world,float x,float y,float z,float yaw,boolean spruce,
                        float time,float flame,float slope){
        float d=depth(x,y,z);
        double across=(x-EYE_X)*cos(YAW)+(z-EYE_Z)*sin(YAW);
        if(d<=0 || abs(across)>d*slope+(spruce?9:4))return;
        Matrix4f local=new Matrix4f(world).translate(x,y,z).rotateY((float)-toRadians(yaw));
        float gust=.046f*(float)sin(time*1.63+x-z*.5)+.018f*(float)sin(time*3.1+x);
        float heat=flame*max(0,1.5f/(1+.13f*((x-LIGHT_X)*(x-LIGHT_X)+(z-LIGHT_Z)*(z-LIGHT_Z)))-.08f);
        float haze=clamp((d-16)/55,0f,1f);
        RenderSystem.setShaderTexture(0,model.texture);
        var buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES,VertexFormats.POSITION_TEXTURE_COLOR);
        for(var v:model.mesh.vertices()){
            float level=clamp(v.y()/(spruce?12:2),0f,1f);
            float light=v.light()*(.56f+.5f*level);
            int r=(int)((38+heat*105)*light+5*haze);
            int g=(int)((64+heat*62)*light+10*haze);
            int b=(int)((54+heat*19)*light+55*haze);
            if(model.textured){
                float exposure=v.light()*(.65f+.35f*level);
                r=(int)((spruce?61:56+heat*122)*exposure);
                g=(int)((spruce?96:81+heat*78)*exposure);
                b=(int)((spruce?163:119+heat*24)*exposure+50*haze);
            }
            float bend=level*gust*(spruce?3:1);
            buf.vertex(local,v.x()+bend,v.y(),v.z()+bend*.45f).texture(v.u(),v.v()).color(r,g,b,255);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    // Built-in substitutes use the active resource pack's cutout leaf textures.
    private static final class Shape {
        final ArrayList<Vertex> vertices=new ArrayList<>();
        void quad(Vertex a,Vertex b,Vertex c,Vertex d){
            vertices.add(a);vertices.add(b);vertices.add(c);
            vertices.add(a);vertices.add(c);vertices.add(d);
        }
        void crown(float x,float y,float z,float radius,float height,float light){
            for(int i=0;i<8;i++){
                double a=PI*i/4;
                float dx=(float)cos(a)*radius,dz=(float)sin(a)*radius;
                float u=x-dz*.53f,w=z+dx*.53f;
                float l=light*(.78f+.16f*(float)sin(a));
                quad(new Vertex(u-dx,y,w-dz,0,1,l),new Vertex(u+dx,y,w+dz,1,1,l),
                     new Vertex(u+dx+dz*.23f,y+height,w+dz-dx*.23f,1,0,light),
                     new Vertex(u-dx+dz*.23f,y+height,w-dz-dx*.23f,0,0,light));
            }
            float t=y+height*.86f;
            quad(new Vertex(x-radius,t,z-radius,0,0,light),new Vertex(x+radius,t,z-radius,1,0,light),
                 new Vertex(x+radius,t,z+radius,1,1,light),new Vertex(x-radius,t,z+radius,0,1,light));
        }
        void bush(int variant){
            String[] rows=switch(variant){
                case 0 -> new String[]{"121","232","120"};
                case 1 -> new String[]{"120","232","222"};
                case 2 -> new String[]{"022","232","110"};
                default -> new String[]{"110","221","021"};
            };
            for(int j=0;j<3;j++)for(int i=0;i<3;i++){
                int level=rows[j].charAt(i)-'0';
                if(level==0)continue;
                float x=(i-1)*.86f,z=(j-1)*.86f;
                crown(x,-.35f,z,.61f,1.15f,.63f);
                crown(x,.37f*level-.24f,z,.59f,1.07f,.99f);
            }
        }
        void spruce(int variant){
            float height=12+variant*1.6f;
            crown(0,0,0,.53f,height*.62f,.35f);
            for(int i=0;i<6;i++){
                float r=(3.1f+.24f*variant)*(1-i*.13f);
                float y=height*(.26f+i*.12f);
                crown(0,y,0,r,height*.21f,.83f);
                for(int k=0;k<4;k++){
                    double a=k*PI/2+i*.74+variant;
                    crown((float)cos(a)*r*.72f,y-.38f,(float)sin(a)*r*.72f,r*.54f,1.85f,.79f);
                }
            }
        }
    }
}
