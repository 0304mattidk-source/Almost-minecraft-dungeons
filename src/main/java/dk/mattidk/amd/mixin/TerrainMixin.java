package dk.mattidk.amd.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dk.mattidk.amd.Veil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class TerrainMixin {
    @Shadow private void renderLayer(RenderLayer layer,double x,double y,double z,Matrix4f view,Matrix4f projection) {
        throw new AssertionError();
    }

    @Inject(method="render",at=@At("HEAD"))
    private void amd$view(net.minecraft.client.render.RenderTickCounter counter,boolean outline,
            net.minecraft.client.render.Camera camera,net.minecraft.client.render.GameRenderer renderer,
            net.minecraft.client.render.LightmapTextureManager lightmap,Matrix4f view,Matrix4f projection,CallbackInfo ci) {
        dk.mattidk.amd.Sun.view(view,projection);
    }

    // Draw the faded faces after opaque entities, keeping the underlying depth intact.
    @Inject(method="renderLayer",at=@At("HEAD"),require=0)
    private void amd$ghost(RenderLayer layer,double x,double y,double z,Matrix4f view,Matrix4f projection,CallbackInfo ci) {
        if(!Veil.visible || dk.mattidk.amd.Cave.active || layer!=RenderLayer.getTranslucent()) return;
        Veil.overlay=true;
        try {
            renderLayer(RenderLayer.getSolid(),x,y,z,view,projection);
            renderLayer(RenderLayer.getCutoutMipped(),x,y,z,view,projection);
            renderLayer(RenderLayer.getCutout(),x,y,z,view,projection);
        } finally {
            Veil.overlay=false;
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }
}
