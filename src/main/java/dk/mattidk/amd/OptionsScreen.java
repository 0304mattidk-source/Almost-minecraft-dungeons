package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

final class OptionsScreen extends Screen {
    OptionsScreen() { super(Text.literal("Almost Minecraft Dungeons")); }

    private void button(int x, int y, int w, Text text, Runnable click) {
        addDrawableChild(ButtonWidget.builder(text, b -> click.run()).dimensions(x,y,w,20).build());
    }

    private int top() { return height / 2 - 74; }

    protected void init() {
        int i = 0;
        for (var opt : Options.values()) {
            int x = width/2 - 154 + (i/6)*156, y = top() + 23*(i%6);
            button(x,y,18,Text.literal("−"), () -> opt.adjust(-1));
            button(x+134,y,18,Text.literal("+"), () -> opt.adjust(1));
            i++;
        }
        button(width/2+2,top()+115,152,Text.translatable("controls.reset"), () -> {
            for (var option : Options.values()) option.value = option.initial;
            Options.save();
        });
        button(width/2-76,top()+148,152,Text.translatable("gui.done"),this::close);
    }

    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx,mx,my,delta);
        ctx.drawCenteredTextWithShadow(textRenderer,title,width/2,top()-24,0xff76f5cf);
        int i = 0;
        for (var opt : Options.values()) {
            int x = width/2 - 78 + (i/6)*156, y = top() + 23*(i%6);
            ctx.fill(x-57,y,x+57,y+20,0xb5101724);
            var value = opt.max == 1 ? Text.translatable(opt.on() ? "options.on" : "options.off")
                : Text.literal(Integer.toString(opt.value));
            var label = Text.translatable("amd." + opt.name()).append(" ").append(value);
            ctx.drawCenteredTextWithShadow(textRenderer,label,x,y+6,0xfff2f6ff);
            i++;
        }
    }
}
