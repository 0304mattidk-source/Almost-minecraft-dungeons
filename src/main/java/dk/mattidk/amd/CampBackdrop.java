package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

/** Supersample only the distant scenery. The camp, character and UI stay sharp. */
final class CampBackdrop {
    private static ShaderProgram shader;
    private static SimpleFramebuffer scene;
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(ctx->ctx.register(
            Identifier.of("almost_minecraft_dungeons","backdrop"),VertexFormats.POSITION_TEXTURE_COLOR,p->shader=p));
    }
    static void draw(int w,int h,float seconds,Runnable landscape){
        if(!Options.SHADERS.on() || shader==null){
            landscape.run();
            return;
        }
        var target=MinecraftClient.getInstance().getFramebuffer();
        float scale=Math.min(3072f/Math.max(w,h),Math.max(900f/h,(float)target.textureHeight/h));
        int width=Math.max(1,Math.round(w*scale)),height=Math.max(1,Math.round(h*scale));
        try{
            if(scene==null || scene.textureWidth!=width || scene.textureHeight!=height){
                if(scene!=null)scene.delete();
                scene=new SimpleFramebuffer(width,height,false,MinecraftClient.IS_SYSTEM_MAC);
                scene.setTexFilter(GL11.GL_LINEAR);
            }
            scene.beginWrite(true);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            landscape.run();
        }finally{
            target.beginWrite(true);
        }
        RenderSystem.setShader(()->shader);
        shader.getUniformOrDefault("Time").set(seconds);
        RenderSystem.setShaderTexture(0,scene.getColorAttachment());
        var buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
        buf.vertex(0,0,0).texture(0,1).color(0xffffffff);
        buf.vertex(w,0,0).texture(1,1).color(0xffffffff);
        buf.vertex(w,h,0).texture(1,0).color(0xffffffff);
        buf.vertex(0,h,0).texture(0,0).color(0xffffffff);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
