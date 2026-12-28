package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import static dk.mattidk.amd.AdventureClient.*;

public final class AdventureBar {
    private static final int DARK = 0xff101217, RIM = 0xff849199, GOLD = 0xffffb947;

    public static boolean visible() {
        var p = MinecraftClient.getInstance().player;
        return p != null && Options.HOTBAR.on() && !p.isSpectator();
    }

    private static void icon(DrawContext g, int x, int y, boolean heart, float amount) {
        for (int i=0; i<36; i++) {
            int half = heart ? (i<6 ? 10+i*2 : i<21 ? 20 : 20-(i-20)*19/15)
                : (i<10 ? 2+i*17/9 : i<27 ? 19 : 19-(i-26)*17/9);
            int notch = heart && i<6 ? 6-i : 0;
            int shade = i<10 ? 0xffb3bec3 : i<25 ? 0xff626c73 : 0xff424951;
            int color = i<36-amount*36 ? 0xff23242c : heart ?
                net.minecraft.util.math.ColorHelper.Argb.lerp(i/36f,0xffff5766,0xffa70428) :
                net.minecraft.util.math.ColorHelper.Argb.lerp(i/36f,0xff81e6ff,0xff1570b7);
            for (int dir=-1; dir<=1; dir+=2) {
                int a=x+(dir<0?-half:notch), b=x+(dir<0?-notch:half);
                g.fill(a-(dir<0?1:0),y+i,b+(dir>0?1:0),y+i+1,0xff06070b);
                g.fill(a,y+i,b,y+i+1,shade);
                int inner = notch>0 ? 3 : 0;
                int u=a+(dir<0?3:inner), v=b-(dir<0?inner:3);
                if (u<v && i>=3 && i<33) g.fill(u,y+i,v,y+i+1,color);
            }
        }
    }

    private static void item(DrawContext g, ItemStack stack, int x, int y) {
        g.drawItem(stack,x,y);
        g.drawItemInSlot(MinecraftClient.getInstance().textRenderer,stack,x,y);
    }

    public static void render(DrawContext g) {
        var c=MinecraftClient.getInstance();
        var p=c.player;
        var font=c.textRenderer;
        int cx=g.getScaledWindowWidth()/2, base=g.getScaledWindowHeight()-2;
        int left=cx-99;
        for (int i=0;i<20;i++) {
            int w=153-Math.abs(10-i)/2;
            g.fill(cx-w,base-20+i,cx+w,base-19+i,i==0 || i==19 ? RIM : 0xec080c12);
        }
        g.fill(left,base-5,cx+99,base-2,0xff34263e);
        g.fill(left,base-5,left+(int)(198*p.experienceProgress),base-2,0xffbd78ff);
        for (int i=0;i<9;i++) {
            int x=left+i*22, y=base-31;
            boolean selected=i==p.getInventory().selectedSlot;
            g.fill(x,y,x+21,y+23,DARK);
            g.drawBorder(x,y,21,23,selected?GOLD:0xff54626a);
            g.fillGradient(x+2,y+2,x+19,y+21,selected?0xff654631:0xff26353c,0xff0a1014);
            if (selected) g.drawBorder(x-1,y-1,23,25,0xfff8dfa2);
            item(g,p.getInventory().getStack(i),x+2,y+3);
        }
        icon(g,cx-122,base-37,true,Math.min(1,p.getHealth()/p.getMaxHealth()));
        g.drawCenteredTextWithShadow(font,Integer.toString((int)Math.ceil(p.getHealth()+p.getAbsorptionAmount())),cx-122,base-23,0xffffffff);
        if (!p.getOffHandStack().isEmpty()) item(g,p.getOffHandStack(),cx-158,base-19);
        if (Options.HUD.on()) {
            icon(g,cx+122,base-37,false,remaining==0?1:1-remaining/(float)total);
            String key = remaining==0 ? dash.getBoundKeyLocalizedText().getString() :
                String.format(java.util.Locale.ROOT,"%.1f",remaining/20f);
            g.drawCenteredTextWithShadow(font,key,cx+122,base-23,0xffffffff);
        }
        g.drawTextWithShadow(font,Integer.toString(p.experienceLevel),left-10,base-9,0xffdca4ff);
        for (int i=0; i<20; i++) {
            int x=left+i*3;
            g.fill(x,base-36,x+2,base-33,i<p.getArmor()?0xffd7ecfa:0x90384344);
            x=cx+96-i*3;
            g.fill(x,base-36,x+2,base-33,i<p.getHungerManager().getFoodLevel()?0xfff8a34c:0x90384344);
        }
        if (p.getAir()<p.getMaxAir()) {
            g.fill(cx-30,base-37,cx+30,base-33,DARK);
            g.fill(cx-30,base-37,cx-30+60*Math.max(0,p.getAir())/p.getMaxAir(),base-33,0xff70deff);
        } else if (p.getMainHandStack().isOf(Items.BOW) || p.getOffHandStack().isOf(Items.BOW)) {
            int arrows = p.getInventory().count(Items.ARROW)+p.getInventory().count(Items.SPECTRAL_ARROW)+p.getInventory().count(Items.TIPPED_ARROW);
            g.getMatrices().push();
            g.getMatrices().translate(cx-15,base-44,0);
            g.getMatrices().scale(.65f,.65f,1);
            g.drawItem(Items.ARROW.getDefaultStack(),0,0);
            g.getMatrices().pop();
            g.drawTextWithShadow(font,Integer.toString(arrows),cx-2,base-43,0xfff1f8ff);
        }
    }
}
