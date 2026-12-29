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
    @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("RETURN"),order=1100)
    private void amd$pose(LivingEntity e,float phase,float amount,float age,float yaw,float pitch,CallbackInfo ci){
        Pose.apply((BipedEntityModel<?>)(Object)this,e,phase,amount,age);
    }
    @org.spongepowered.asm.mixin.Unique
    private static float amd$ease(float value) {
        float t=Math.clamp(value,0f,1f);
        return t*t*(3-2*t);
    }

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
        var roll=AdventureClient.rolls.get(p);
        if (roll!=null && Options.ROLL.on()) {
            float t=(AdventureClient.tick-roll.start()+age-p.age)/Dash.DURATION;
            float tuck=amd$ease(t*4)*amd$ease((1-t)*4);
            model.head.pitch += (.92f-model.head.pitch)*tuck;
            model.hat.copyTransform(model.head);
            hand.pitch += (-1.88f-hand.pitch)*tuck;
            other.pitch += (-1.54f-other.pitch)*tuck;
            hand.roll = -.45f * side*tuck;
            other.roll = .45f * side*tuck;
            model.leftLeg.pitch += (-1.35f-model.leftLeg.pitch)*tuck;
            model.rightLeg.pitch += (-.98f-model.rightLeg.pitch)*tuck;
        } else if (p.isUsingItem()) {
            float use = p.getItemUseTime() + age - p.age;
            if (p.getActiveItem().getItem() instanceof BowItem) {
                float draw = amd$ease(use / 20f);
                model.body.yaw = side * .38f * draw;
                hand.yaw += side * .52f * draw;
                hand.roll += side * .25f * draw;
                other.pitch -= .13f * draw;
                other.roll -= side * .17f * draw;
                model.head.pitch -= .07f * draw;
                model.hat.copyTransform(model.head);
            } else if (p.getActiveItem().getItem() instanceof TridentItem) {
                float wind = amd$ease(use / 10f);
                hand.pitch = -1.6f - 1.65f * wind + model.head.pitch;
                other.pitch = -1.15f * wind;
                model.body.yaw = side * .55f * wind;
            }
        } else if (swing > 0 && p.getMainHandStack().getItem() instanceof SwordItem) {
            // Wind up, cut across the body, then settle into the walking pose.
            float strength=amd$ease(swing/.24f)*amd$ease((1-swing)/.36f);
            float cut=amd$ease((swing-.24f)/.38f);
            int variant=Combos.variant(p);
            boolean overhead=variant>=2;
            float sweep=(1-2*cut)*(variant==1?-1:1);
            // Diagonal forehand, rising backhand, then an overhead finisher.
            float lift=switch(variant) {
                case 1 -> -1.12f-1.22f*cut;
                case 2 -> -3.08f+2.35f*cut;
                case 3 -> -3.28f+2.68f*cut;
                default -> -2.35f+1.24f*cut;
            };
            hand.pitch+=(lift+model.head.pitch*.28f-hand.pitch)*strength;
            hand.yaw=-side*(overhead?.38f:1.28f)*sweep*strength;
            hand.roll=side*(overhead?.16f:.42f+.56f*cut)*strength*(variant==1?-1:1);
            model.body.yaw=-side*(overhead?.42f:.74f)*sweep*strength;
            other.pitch+=(overhead?-1.35f+cut:.46f-.94f*cut)*strength;
            other.roll-=side*(overhead?.72f:.46f)*strength;
            if(variant==3) {
                model.leftLeg.pitch-=.72f*strength;
                model.rightLeg.pitch+=.46f*strength;
            }
            model.rightArm.pivotZ = 5*(float)Math.sin(model.body.yaw);
            model.leftArm.pivotZ = -model.rightArm.pivotZ;
            model.rightArm.pivotX = -5*(float)Math.cos(model.body.yaw);
            model.leftArm.pivotX = -model.rightArm.pivotX;
        } else if (p.isSprinting() && p.isOnGround() && !p.isSneaking()) {
            float stride = (float)Math.sin(phase*.6662f)*amount;
            model.body.yaw = .17f*stride;
            hand.pitch -= .3f*amount;
            other.pitch -= .3f*amount;
            hand.roll += side*.18f*amount;
            other.roll -= side*.18f*amount;
        }
    }
}
