package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
abstract class ActionMixin {
    @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at=@At("TAIL"))
    private void amd$actions(LivingEntity e, float phase, float amount, float age, float yaw,
                             float pitch, CallbackInfo ci) {
        if (!(e instanceof PlayerEntity p) || !Options.ACTIONS.on() || p.isSleeping()
            || p.isSwimming() || p.isFallFlying() || p.hasVehicle()) return;
        var model = (BipedEntityModel<?>)(Object)this;
        boolean right = (p.getMainArm() == Arm.RIGHT) != (p.isUsingItem() && p.getActiveHand() == Hand.OFF_HAND);
        var hand = right ? model.rightArm : model.leftArm;
        var other = right ? model.leftArm : model.rightArm;
        float side = right ? 1 : -1;
        float swing = model.handSwingProgress;
        if (AdventureClient.rolls.containsKey(p) && Options.ROLL.on()) {
            hand.pitch = other.pitch = -1.7f;
            hand.roll = -.45f * side;
            other.roll = .45f * side;
            model.leftLeg.pitch = model.rightLeg.pitch = -1.1f;
        } else if (p.isUsingItem()) {
            float use = p.getItemUseTime() + age - p.age;
            if (p.getActiveItem().getItem() instanceof BowItem) {
                float draw = Math.clamp(use / 20f, 0f, 1f);
                model.body.yaw = side * .38f * draw;
                hand.yaw += side * .52f * draw;
                hand.roll += side * .25f * draw;
                other.pitch -= .13f * draw;
            } else if (p.getActiveItem().getItem() instanceof TridentItem) {
                float wind = Math.clamp(use / 10f, 0f, 1f);
                hand.pitch = -1.6f - 1.65f * wind + model.head.pitch;
                other.pitch = -1.15f * wind;
                model.body.yaw = side * .55f * wind;
            }
        } else if (swing > 0 && p.getMainHandStack().getItem() instanceof SwordItem) {
            float strength = (float)Math.sin(Math.PI * swing);
            float sweep = (float)Math.cos(Math.PI * swing);
            hand.pitch += (-1.6f + .46f * sweep + model.head.pitch * .35f - hand.pitch) * strength;
            hand.yaw = -side * 2.45f * sweep * strength;
            hand.roll = side * .76f * strength;
            model.body.yaw = -side * .85f * sweep * strength;
            other.pitch += .65f * strength;
        }
    }
}
