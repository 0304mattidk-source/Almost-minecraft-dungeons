package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;

import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Redirect(method="updateMouse", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    private void amd$cursor(ClientPlayerEntity p, double dx, double dy) {
        if (!Pointer.enabled()) {
            p.changeLookDirection(dx,dy);
            return;
        }
        Pointer.move(dx,dy);
    }
}
