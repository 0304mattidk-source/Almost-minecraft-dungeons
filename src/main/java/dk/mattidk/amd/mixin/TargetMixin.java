package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Pointer;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(GameRenderer.class)
abstract class TargetMixin {
    @Shadow public abstract Camera getCamera();
    @Shadow protected abstract double getFov(Camera camera, float delta, boolean changing);

    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void amd$fov(Camera camera,float delta,boolean changing,CallbackInfoReturnable<Double> ci) {
        if(changing) ci.setReturnValue(ci.getReturnValue()+dk.mattidk.amd.Motion.extraFov(delta));
    }

    @Inject(method="updateCrosshairTarget", at=@At("TAIL"))
    private void amd$pick(float delta, CallbackInfo ci) {
        if (Pointer.enabled()) Pointer.pick(getFov(getCamera(), delta, true));
        else Pointer.highlighted = null;
    }

    @Inject(method="renderWorld", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
        shift=At.Shift.AFTER))
    private void amd$finish(CallbackInfo ci) { dk.mattidk.amd.Finish.draw(); }

    @Inject(method="bobView", at=@At("HEAD"), cancellable=true)
    private void amd$steady(CallbackInfo ci) {
        if (Pointer.enabled()) ci.cancel();
    }
}
