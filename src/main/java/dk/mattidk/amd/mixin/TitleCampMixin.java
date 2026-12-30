package dk.mattidk.amd.mixin;

import dk.mattidk.amd.CampScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TitleScreen.class)
abstract class TitleCampMixin {
    // Change only the vanilla Singleplayer callback, never quick play or world reloads.
    @ModifyArg(method="method_19861",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"),index=0)
    private Screen amd$camp(Screen target) {
        return target instanceof SelectWorldScreen ? new CampScreen((Screen)(Object)this) : target;
    }
}
