package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import static dk.mattidk.amd.CampLayout.*;

final class CampMaterial {
    private static ShaderProgram shader;
    private Matrix4f world;
    private BufferBuilder buf;
    private boolean lit;
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(ctx->ctx.register(
            Identifier.of("almost_minecraft_dungeons","camp"),VertexFormats.POSITION_TEXTURE_COLOR,p->shader=p));
    }
    void begin(Matrix4f matrix,String texture,float pulse){
        world=matrix;
        lit=Options.SHADERS.on() && shader!=null;
        RenderSystem.setShaderTexture(0,Identifier.ofVanilla("textures/block/"+texture+".png"));
        if(lit){
            RenderSystem.setShader(()->shader);
            shader.getUniformOrDefault("CampWorld").set(matrix);
            shader.getUniformOrDefault("Lamp").set(LIGHT_X,LIGHT_Y,LIGHT_Z,CampLight.RADIUS);
            shader.getUniformOrDefault("Power").set(CampLight.EXPOSURE*pulse);
        }else RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        buf=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
    }
    void vertex(float x,float y,float z,float u,float v,int color){
        if(lit)buf.vertex(x,y,z).texture(u,v).color(color);
        else buf.vertex(world,x,y,z).texture(u,v).color(color|0xff000000);
    }
    void end(){BufferRenderer.drawWithGlobalProgram(buf.end());}
}
