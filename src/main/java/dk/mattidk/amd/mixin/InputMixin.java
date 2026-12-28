package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static dk.mattidk.amd.AdventureClient.*;

@Mixin(KeyboardInput.class)
abstract class InputMixin extends Input {
    @Inject(method="tick", at=@At("TAIL"))
    private void amd$move(boolean slow, float factor, CallbackInfo ci) {
        if (!active() || mode != 1) return;
        var player = MinecraftClient.getInstance().player;
        if (player.hasVehicle()) return;
        double delta = Math.toRadians(player.getYaw() - baseYaw - Options.ROTATION.value);
        float f = movementForward, l = movementSideways;
        movementForward = (float)(f * Math.cos(delta) - l * Math.sin(delta));
        movementSideways = (float)(l * Math.cos(delta) + f * Math.sin(delta));
    }
}
