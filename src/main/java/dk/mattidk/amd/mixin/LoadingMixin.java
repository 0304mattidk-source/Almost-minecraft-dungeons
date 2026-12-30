package dk.mattidk.amd.mixin;

import dk.mattidk.amd.CampLoading;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class LoadingMixin {
    // Let vanilla tick, narrate and complete loading normally.
    @Inject(method="renderWithTooltip",at=@At("TAIL"))
    private void amd$journey(DrawContext g,int x,int y,float dt,CallbackInfo ci){
        CampLoading.draw((Screen)(Object)this,g);
    }
}
