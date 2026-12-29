package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Motion;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
abstract class ImpactMixin {
    @Inject(method="onExplosion",at=@At("TAIL"))
    private void amd$impact(ExplosionS2CPacket packet,CallbackInfo ci){
        var player=MinecraftClient.getInstance().player;
        if(player!=null)Motion.hit(packet.getRadius(),Math.sqrt(player.squaredDistanceTo(packet.getX(),packet.getY(),packet.getZ())));
    }
}
