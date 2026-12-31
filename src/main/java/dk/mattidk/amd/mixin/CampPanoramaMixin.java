package dk.mattidk.amd.mixin;

import dk.mattidk.amd.CampScreen;
import dk.mattidk.amd.CampLoading;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RotatingCubeMapRenderer.class)
abstract class CampPanoramaMixin {
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void amd$landscape(DrawContext g,int width,int height,float alpha,float delta,CallbackInfo ci){
        if(!dk.mattidk.amd.Options.CAMP.on())return;
        if(!CampLoading.covers(MinecraftClient.getInstance().currentScreen))CampScreen.panorama(g,width,height);
        ci.cancel();
    }
}
