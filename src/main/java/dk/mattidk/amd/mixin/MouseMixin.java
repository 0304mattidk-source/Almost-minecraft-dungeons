package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;

import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import static dk.mattidk.amd.AdventureClient.*;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Redirect(method="updateMouse", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    private void amd$cursor(ClientPlayerEntity p, double dx, double dy) {
        if (!active() || mode != 1 || p.hasVehicle() || p.isSleeping()) {
            p.changeLookDirection(dx,dy);
            return;
        }
        x += dx * Options.SENSITIVITY.value / 100.0;
        y += dy * Options.SENSITIVITY.value / 100.0;
        double scale = Math.max(1, Math.hypot(x,y) / Options.RADIUS.value);
        x /= scale;
        y /= scale;
        aim();
    }
}
