package dk.mattidk.amd.mixin;

import dk.mattidk.amd.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class HudMixin {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void amd$cursor(CallbackInfo ci) {
        if (Pointer.enabled()) ci.cancel();
    }

}
