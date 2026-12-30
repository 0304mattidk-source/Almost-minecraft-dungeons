package dk.mattidk.amd.mixin;

import dk.mattidk.amd.CampTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
abstract class WidgetSkinMixin {
    @Inject(method="drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V",at=@At("HEAD"),cancellable=true)
    private void amd$frame(Identifier sprite,int x,int y,int width,int height,CallbackInfo ci){
        if(CampTheme.skin((DrawContext)(Object)this,sprite,x,y,width,height))ci.cancel();
    }
}
