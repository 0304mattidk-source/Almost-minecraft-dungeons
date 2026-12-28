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
    @Inject(method="renderHotbar",at=@At("HEAD"),cancellable=true)
    private void amd$bar(DrawContext draw, RenderTickCounter counter, CallbackInfo ci) {
        if (AdventureBar.visible()) {
            AdventureBar.render(draw);
            ci.cancel();
        }
    }

    @Inject(method={"renderStatusBars","renderExperienceBar","renderExperienceLevel"},at=@At("HEAD"),cancellable=true)
    private void amd$stats(CallbackInfo ci) {
        if (AdventureBar.visible()) ci.cancel();
    }

    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void amd$cursor(CallbackInfo ci) {
        if (Pointer.enabled()) ci.cancel();
    }

    @Inject(method={"renderMountHealth","renderHeldItemTooltip"}, at=@At("HEAD"))
    private void amd$raiseHealth(DrawContext g, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,-28,0);
    }

    @Inject(method={"renderMountHealth","renderHeldItemTooltip"}, at=@At("RETURN"))
    private void amd$restoreHealth(DrawContext g, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,28,0);
    }

    @Inject(method="renderChat", at=@At("HEAD"))
    private void amd$raiseChat(DrawContext g, RenderTickCounter counter, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,-24,0);
    }

    @Inject(method="renderChat", at=@At("RETURN"))
    private void amd$restoreChat(DrawContext g, RenderTickCounter counter, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,24,0);
    }

    @Inject(method="renderMountJumpBar", at=@At("HEAD"))
    private void amd$raiseJump(net.minecraft.entity.JumpingMount mount, DrawContext g, int x, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,-39,0);
    }

    @Inject(method="renderMountJumpBar", at=@At("RETURN"))
    private void amd$restoreJump(net.minecraft.entity.JumpingMount mount, DrawContext g, int x, CallbackInfo ci) {
        if (AdventureBar.visible()) g.getMatrices().translate(0,39,0);
    }
}
