package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(MinecraftClient.class)
abstract class ClientMixin {
    @Inject(method="hasOutline", at=@At("HEAD"), cancellable=true)
    private void amd$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity == Pointer.highlighted && Pointer.enabled() && Options.HIGHLIGHT.on()) cir.setReturnValue(true);
    }

    @Inject(method="doAttack",at=@At("HEAD"))
    private void amd$attack(CallbackInfoReturnable<Boolean> ci) { Pointer.faceTarget(); }

    @Inject(method="doItemUse",at=@At("HEAD"))
    private void amd$use(CallbackInfo ci) { Pointer.faceTarget(); }

    @Inject(method="handleInputEvents", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/network/ClientPlayerInteractionManager;stopUsingItem(Lnet/minecraft/entity/player/PlayerEntity;)V"))
    private void amd$shoot(CallbackInfo ci) { Pointer.release(); }
}
