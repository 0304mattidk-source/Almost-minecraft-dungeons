package dk.mattidk.amd.mixin;

import dk.mattidk.amd.CampScreen;
import dk.mattidk.amd.Options;
import net.minecraft.client.gui.widget.PressableTextWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextIconButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TitleScreen.class)
abstract class TitleCampMixin extends Screen {
    protected TitleCampMixin(Text title){super(title);}

    @Inject(method="init",at=@At("TAIL"))
    private void amd$menu(CallbackInfo ci){
        if(client.isDemo())return;
        for(var child:children())if(child instanceof PressableTextWidget footer)footer.visible=false;
        if(!Options.BUTTONS.on())return;
        var keys=java.util.List.of("menu.singleplayer","menu.multiplayer","menu.online","menu.options","menu.quit");
        var buttons=children().stream().filter(ButtonWidget.class::isInstance).map(ButtonWidget.class::cast).toList();
        var ordered=new java.util.ArrayList<ButtonWidget>();
        for(String key:keys){
            var original=buttons.stream().filter(b->b.getMessage().equals(Text.translatable(key))).findFirst();
            if(original.isEmpty())return;
            ordered.add(original.get());
        }
        int iconX=width-53;
        for(var button:buttons)if(button instanceof TextIconButtonWidget){
            button.setPosition(iconX,height-28);
            iconX+=23;
        }
        addDrawable((g,mx,my,delta)->CampScreen.rail(g,width,height));
        for(int i=0;i<ordered.size();i++){
            var original=ordered.get(i);
            var label=Text.literal(original.getMessage().getString().replace("...","").replace("…","")
                .toUpperCase(java.util.Locale.ROOT)).formatted(Formatting.BOLD);
            var button=CampScreen.menuButton(textRenderer,width,height,ordered.size(),i,label,b->original.onPress());
            button.active=original.active;
            button.setTooltip(original.getTooltip());
            remove(original);
            addDrawableChild(button);
        }
    }

    @ModifyArg(method="render",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I"),index=1)
    private String amd$version(String version){
        return client.isDemo() ? version : "";
    }

    // Change only the vanilla Singleplayer callback, never quick play or world reloads.
    @ModifyArg(method="method_19861",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"),index=0)
    private Screen amd$camp(Screen target) {
        return target instanceof SelectWorldScreen ? new CampScreen((Screen)(Object)this) : target;
    }
}
