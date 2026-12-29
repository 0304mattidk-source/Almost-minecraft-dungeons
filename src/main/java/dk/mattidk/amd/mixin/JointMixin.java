package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Pose;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(ModelPart.class)
abstract class JointMixin implements Pose.Joint {
    @Shadow @Final private List<ModelPart.Cuboid> cuboids;
    @Unique private float amd$bend;
    public void amd$set(float radians){ amd$bend=radians; }
    public float amd$get(){ return amd$bend; }

    // Vanilla copies the pose to its armour model just before rendering that layer.
    @Inject(method="copyTransform",at=@At("TAIL"))
    private void amd$copy(ModelPart source,CallbackInfo ci){
        amd$bend=((Pose.Joint)(Object)source).amd$get();
    }

    @Inject(method="renderCuboids",at=@At("HEAD"),cancellable=true)
    private void amd$skin(MatrixStack.Entry entry,VertexConsumer out,int light,int overlay,int color,CallbackInfo ci){
        if(Math.abs(amd$bend)<.002f)return;
        for(var box:cuboids)Pose.draw(box,amd$bend,entry,out,light,overlay,color);
        ci.cancel();
    }
}
