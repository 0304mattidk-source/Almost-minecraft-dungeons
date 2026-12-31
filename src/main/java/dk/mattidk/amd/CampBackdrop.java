package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import static java.lang.Math.*;

/** Lobby2D planes in the local frame of the supplied Menu_Spicewood map. */
final class CampBackdrop {
    private static ShaderProgram shader;
    private static Identifier id(String path){return Identifier.of("almost_minecraft_dungeons",path);}
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(ctx->ctx.register(
            id("backdrop"),VertexFormats.POSITION_TEXTURE_COLOR,p->shader=p));
    }
    // Local X points left. Y is distance along the landscape. Sizes are in cm.
    private record Plane(String name,int mode,float x,float y,float z,float width,float height){
        Identifier texture(){return id("lobby/"+name+".png");}
    }
    private static final Plane[] LAYERS={
        new Plane("mountains_left",1,83990,174470,65300,117200,33000),
        new Plane("mountains_right",1,-84040,174470,58540,124400,49200),
        new Plane("mountains_far",1,5620,142460,65100,102000,11500),
        new Plane("desert",1,-8930,110130,67780,30887,5251),
        new Plane("masks_fog_water",2,10160,109980,67200,85000,24700),
        new Plane("plains",1,-8400,82040,67550,101600,24000),
        new Plane("masks_fog_water",4,-4820,82030,67650,94500,26500),
        new Plane("masks_waterfall",5,5830,81990,68940,3200,5400),
        new Plane("windmillblades",6,9830,81850,67750,2000,2000),
        new Plane("masks_fog_water",7,12530,81970,66830,1500,1500),
        new Plane("masks_fog_water",7,11500,81970,65640,1500,1500),
        new Plane("masks_fog_water",7,12380,81970,65920,1700,1700),
        new Plane("masks_fog_water",7,7380,81970,66540,1700,1700),
        new Plane("masks_fog_water",7,16490,81970,69030,2000,2000),
        new Plane("masks_fog_water",7,21650,81970,65300,1700,1700),
        new Plane("masks_fog_water",7,26050,81970,67070,1500,1500),
        new Plane("masks_fog_water",7,29560,81970,67760,1500,1500),
        new Plane("masks_fog_water",7,-50,110070,67640,1300,1300),
        new Plane("masks_fog_water",7,500,110070,67610,1300,1300),
        new Plane("masks_fog_water",7,-4680,110070,68230,1300,1300),
        new Plane("masks_fog_water",7,-36110,81970,74090,1500,1500),
        new Plane("masks_fog_water",7,-38810,81970,74990,1500,1500),
        new Plane("masks_fog_water",7,-39200,82000,73370,1500,1500),
        new Plane("masks_fog_water",7,-39760,81940,74030,1500,1500),
        new Plane("masks_fog_water",7,-45630,81970,74740,1500,1500),
        new Plane("masks_fog_water",3,-0,81110,64390,86200,24700),
        new Plane("tower_small",1,-23390,29750,70700,2500,12000),
        new Plane("tower_larger",1,-23920,21950,72980,3100,11200),
        new Plane("forground",1,-3130,-0,69400,42788,9000),
    };
    private static final double ROOT=toRadians(20),CAMERA=toRadians(109.6),PITCH=toRadians(10.8);
    private static void corner(BufferBuilder buf,Plane p,float u,float v,int w,int h,float focal){
        double x=p.x+(.5-u)*p.width,y=p.y,z=p.z+(.5-v)*p.height+143300-220426.384;
        double dx=x*cos(ROOT)-y*sin(ROOT)-6728.153-75;
        double dy=x*sin(ROOT)+y*cos(ROOT)-36601.79+65260;
        double forward=dx*cos(CAMERA)+dy*sin(CAMERA),right=dy*cos(CAMERA)-dx*sin(CAMERA);
        double depth=forward*cos(PITCH)-z*sin(PITCH),up=z*cos(PITCH)+forward*sin(PITCH);
        buf.vertex((float)(w*.5+right*focal/depth),(float)(h*.5-up*focal/depth),(float)(depth/100000))
            .texture(u,v).color(0xffffffff);
    }
    static void draw(int w,int h,float time){
        float focal=CampLayout.focal(w,h);
        RenderSystem.setShader(()->shader);
        shader.getUniformOrDefault("Time").set(Options.SHADERS.on()?time:0f);
        shader.getUniformOrDefault("Mode").set(0f);
        RenderSystem.setShaderTexture(0,LAYERS[0].texture());
        var sky=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        float sx=w*.5f/focal,sy=h*.5f/focal;
        sky.vertex(0,0,1).texture(-sx,-sy).color(0xffffffff);
        sky.vertex(w,0,1).texture(sx,-sy).color(0xffffffff);
        sky.vertex(w,h,1).texture(sx,sy).color(0xffffffff);
        sky.vertex(0,h,1).texture(-sx,sy).color(0xffffffff);
        BufferRenderer.drawWithGlobalProgram(sky.end());
        BufferBuilder buf=null;
        Plane previous=null;
        for(Plane p:LAYERS){
            if(!Options.SHADERS.on() && p.mode!=1 && p.mode!=6)continue;
            // The sixteen light quads share one batch. Keep painter order for translucent layers.
            if(previous==null || p.mode!=previous.mode || !p.name.equals(previous.name)){
                if(buf!=null)BufferRenderer.drawWithGlobalProgram(buf.end());
                RenderSystem.setShaderTexture(0,p.texture());
                shader.getUniformOrDefault("Mode").set((float)p.mode);
                buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
                previous=p;
            }
            corner(buf,p,0,0,w,h,focal);
            corner(buf,p,1,0,w,h,focal);
            corner(buf,p,1,1,w,h,focal);
            corner(buf,p,0,1,w,h,focal);
        }
        if(buf!=null)BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
