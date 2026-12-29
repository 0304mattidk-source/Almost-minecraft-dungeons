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
        if (!Pointer.canControl()) return;
        var player = MinecraftClient.getInstance().player;
        float f = movementForward, l = movementSideways;
        if(mode==2 && !Pointer.aiming() && (f!=0 || l!=0)) {
            float facing=Motion.movementYaw()-(float)Math.toDegrees(Math.atan2(l,f));
            player.setYaw(player.getYaw()+net.minecraft.util.math.MathHelper.wrapDegrees(facing-player.getYaw()));
        }
        double delta = Math.toRadians(player.getYaw() - Motion.movementYaw());
        movementForward = (float)(f * Math.cos(delta) - l * Math.sin(delta));
        movementSideways = (float)(l * Math.cos(delta) + f * Math.sin(delta));
    }
}
