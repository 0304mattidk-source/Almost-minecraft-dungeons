package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;

/** Two drifting banks of layered, moonlit clouds, drawn behind the ridges. */
final class CampClouds {
    private static ShaderProgram shader;
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(ctx->ctx.register(
            Identifier.of("almost_minecraft_dungeons","camp_clouds"),VertexFormats.POSITION_TEXTURE_COLOR,p->shader=p));
    }
    static void draw(float width,int height,float seconds){
        if(shader==null || !Options.SHADERS.on())return;
        RenderSystem.setShader(()->shader);
        shader.getUniformOrDefault("Moon").set(width*.776f,68f);
        shader.getUniformOrDefault("Time").set(seconds);
        var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        float right=width*height/450f,bottom=height*145f/450f;
        b.vertex(0,0,0).texture(0,0).color(0xffffffff);
        b.vertex(right,0,0).texture(width,0).color(0xffffffff);
        b.vertex(right,bottom,0).texture(width,145).color(0xffffffff);
        b.vertex(0,bottom,0).texture(0,145).color(0xffffffff);
        BufferRenderer.drawWithGlobalProgram(b.end());
    }
}
