package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Pose;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
abstract class GripMixin {
    @Inject(method="setArmAngle",at=@At("TAIL"))
    private void amd$grip(Arm arm,MatrixStack stack,CallbackInfo ci){
        var m=(PlayerEntityModel<?>)(Object)this;
        float a=((Pose.Joint)(Object)(arm==Arm.RIGHT?m.rightArm:m.leftArm)).amd$get();
        stack.translate(0,.25f,0);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(a));
        stack.translate(0,-.25f,0);
    }
}
