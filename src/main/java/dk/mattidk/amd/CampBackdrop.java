package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;

/** Original Blender renders with a 160 unit overscan margin on either side. */
final class CampBackdrop {
    private static ShaderProgram shader;
    private static Identifier id(String path){return Identifier.of("almost_minecraft_dungeons",path);}
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(ctx->ctx.register(
            id("backdrop"),VertexFormats.POSITION_TEXTURE_COLOR,p->shader=p));
    }
    private static final Identifier MOON=id("lobby/moon.png"),SNOW=id("lobby/snow.png");
    static void draw(int w,int h,float time){
        float scale=Math.max(w/1120f,Math.min(w/800f,h/450f));
        float sx=w*.5f/scale,sy=h*.5f/scale;
        RenderSystem.setShader(()->shader);
        shader.getUniformOrDefault("Time").set(Options.SHADERS.on()?time:0f);
        RenderSystem.setShaderTexture(0,Options.WINTER_VALLEY.on()?SNOW:MOON);
        var buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        buf.vertex(0,0,0).texture(-sx,-sy).color(0xffffffff);
        buf.vertex(w,0,0).texture(sx,-sy).color(0xffffffff);
        buf.vertex(w,h,0).texture(sx,sy).color(0xffffffff);
        buf.vertex(0,h,0).texture(-sx,sy).color(0xffffffff);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
