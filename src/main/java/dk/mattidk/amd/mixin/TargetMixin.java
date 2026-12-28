package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Pointer;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class TargetMixin {
    @Shadow public abstract Camera getCamera();
    @Shadow protected abstract double getFov(Camera camera, float delta, boolean changing);

    @Inject(method="updateCrosshairTarget", at=@At("TAIL"))
    private void amd$pick(float delta, CallbackInfo ci) {
        if (Pointer.enabled()) Pointer.pick(getFov(getCamera(), delta, true));
        else Pointer.highlighted = null;
    }

    @Inject(method="bobView", at=@At("HEAD"), cancellable=true)
    private void amd$steady(CallbackInfo ci) {
        if (Pointer.enabled()) ci.cancel();
    }
}
