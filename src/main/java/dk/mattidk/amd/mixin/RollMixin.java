package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static dk.mattidk.amd.AdventureClient.*;

@Mixin(PlayerEntityRenderer.class)
abstract class RollMixin {
    @Inject(method="setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at=@At("TAIL"))
    private void amd$roll(AbstractClientPlayerEntity p, MatrixStack matrices, float progress,
                          float bodyYaw, float delta, float scale, CallbackInfo ci) {
        var roll = rolls.get(p);
        if (roll == null || !Options.ROLL.on() || !p.isAlive()) return;
        float t = Math.clamp((tick - roll.start() + delta)/Dash.DURATION, 0f, 1f);
        float tuck = (float)Math.sin(t * Math.PI);
        float turn = bodyYaw - roll.yaw();
        matrices.translate(0, .9f + .11f*tuck - .13f*tuck*tuck, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-360*t*t*(3-2*t)));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turn));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(12*tuck));
        matrices.translate(0,-.9f,0);
    }
}
