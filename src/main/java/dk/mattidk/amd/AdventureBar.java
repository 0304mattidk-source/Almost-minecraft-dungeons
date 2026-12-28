package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import static dk.mattidk.amd.AdventureClient.*;

public final class AdventureBar {
    private static final HashMap<String,Identifier> ART = new HashMap<>();

    public static boolean visible() {
        var p = MinecraftClient.getInstance().player;
        return p != null && Options.HOTBAR.on() && !p.isSpectator();
    }

    static net.minecraft.text.Text type(net.minecraft.text.MutableText text) {
        return text.styled(style -> style.withFont(Identifier.of("almost_minecraft_dungeons","heading")));
    }

    static void art(DrawContext g, String part, int x, int y, int w, int h) {
        crop(g,part,x,y,w,h,0);
    }

    private static void crop(DrawContext g, String part, int x, int y, int w, int h, int top) {
        var id = ART.computeIfAbsent(part, key ->
            Identifier.of("almost_minecraft_dungeons","textures/gui/"+key+".png"));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.drawTexture(id,x,y+top,0,top,w,h-top,w,h);
        RenderSystem.disableBlend();
    }

    private static void meter(DrawContext g, String part, int x, float amount) {
        art(g,part,x,0,64,60);
        if (amount <= 0) return;
        crop(g,part+"_fill",x,0,64,60,Math.round(53-47*Math.min(1,amount)));
    }

    private static void item(DrawContext g, ItemStack stack, int x, int y) {
        g.drawItem(stack,x,y);
        g.drawItemInSlot(MinecraftClient.getInstance().textRenderer,stack,x,y);
    }

    public static void render(DrawContext g) {
        var c=MinecraftClient.getInstance();
        var p=c.player;
        var font=c.textRenderer;
        var m=g.getMatrices();
        float scale=Math.min(1,g.getScaledWindowWidth()/538f);
        m.push();
        m.translate(g.getScaledWindowWidth()*.5f-230*scale,g.getScaledWindowHeight()-61*scale,0);
        m.scale(scale,scale,1);
        art(g,"base",0,34,460,26);
        g.fill(88,52,372,56,0xff050407);
        g.fillGradient(89,53,89+(int)(282*p.experienceProgress),55,0xffedc4ff,0xff9337e3);
        for (int i=0;i<9;i++) {
            int x=86+i*32;
            boolean selected=i==p.getInventory().selectedSlot;
            int y=selected?8:10;
            art(g,selected?"active":"slot",x,y,32,32);
            item(g,p.getInventory().getStack(i),x+8,y+6);
            art(g,"n"+(i+1),x+20,y+23,12,12);
        }
        meter(g,"heart",21,p.getHealth()/p.getMaxHealth());
        if (!p.getOffHandStack().isEmpty()) item(g,p.getOffHandStack(),7,38);
        if (Options.HUD.on()) {
            meter(g,"dash",371,remaining==0?1:1-remaining/(float)total);
            String key = remaining==0 ? dash.getBoundKeyLocalizedText().getString() :
                String.format(java.util.Locale.ROOT,"%.1f",remaining/20f);
            g.drawCenteredTextWithShadow(font,type(net.minecraft.text.Text.literal(font.trimToWidth(key,31))),403,26,0xffffffff);
        }
        g.drawCenteredTextWithShadow(font,Integer.toString(p.experienceLevel),78,50,0xffdca4ff);
        g.drawCenteredTextWithShadow(font,type(net.minecraft.text.Text.literal(Integer.toString((int)Math.ceil(p.getHealth()+p.getAbsorptionAmount())))),
            53,26,p.getAbsorptionAmount()>0?0xffffdf7b:0xffffffff);
        for (int i=0;i<20;i++) {
            int x=88+i*4;
            g.fill(x,4,x+4,7,0xbb080f16);
            if(i<p.getArmor()) g.fill(x,5,x+4,6,0xffd5efff);
            x=368-i*4;
            g.fill(x,4,x+4,7,0xbb080f16);
            if(i<p.getHungerManager().getFoodLevel()) g.fill(x,5,x+4,6,0xffffae53);
        }
        if (p.getAir()<p.getMaxAir()) {
            g.fill(200,2,260,6,0xff101217);
            g.fill(200,2,200+60*Math.max(0,p.getAir())/p.getMaxAir(),6,0xff70deff);
        } else if (p.getMainHandStack().isOf(Items.BOW) || p.getOffHandStack().isOf(Items.BOW)) {
            int arrows = p.getInventory().count(Items.ARROW)+p.getInventory().count(Items.SPECTRAL_ARROW)+p.getInventory().count(Items.TIPPED_ARROW);
            g.drawItem(Items.ARROW.getDefaultStack(),211,-7);
            g.drawTextWithShadow(font,Integer.toString(arrows),229,-2,0xfff1f8ff);
        }
        m.pop();
    }
}
