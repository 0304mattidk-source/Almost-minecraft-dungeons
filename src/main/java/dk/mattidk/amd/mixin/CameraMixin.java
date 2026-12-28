package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;

import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import static dk.mattidk.amd.AdventureClient.*;

@Mixin(Camera.class)
abstract class CameraMixin {
    @ModifyArgs(method="update", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/render/Camera;setRotation(FF)V", ordinal=0))
    private void amd$angle(Args args) {
        if (Pointer.canControl()) {
            args.set(0, cameraYaw());
            args.set(1, mode==1 ? (float)Options.ANGLE.value : orbitPitch);
        }
    }

    @ModifyArg(method="update", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/render/Camera;clipToSpace(F)F"), index=0)
    private float amd$zoom(float distance) {
        return active() ? distance * Options.ZOOM.value / 4f : distance;
    }

    @Inject(method="clipToSpace", at=@At("HEAD"), cancellable=true)
    private void amd$clip(float distance, CallbackInfoReturnable<Float> ci) {
        if (Veil.enabled()) ci.setReturnValue(distance);
    }

    @Inject(method="update", at=@At("TAIL"))
    private void amd$update(CallbackInfo ci) {
        Veil.update((Camera)(Object)this);
    }
}
