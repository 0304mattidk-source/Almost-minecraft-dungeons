package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Options;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.entity.boss.BossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
abstract class BossMixin {
    @Inject(method="renderBossBar(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/entity/boss/BossBar;)V",at=@At("TAIL"))
    private void amd$boss(DrawContext g,int x,int y,BossBar bar,CallbackInfo ci){
        if(!Options.BOSS.on())return;
        g.drawBorder(x-1,y-1,184,7,0xff29172b);
        for(int i=1;i<4;i++)g.fill(x+182*i/4,y,x+182*i/4+1,y+5,0xa0ffebb1);
        for(int dx:new int[]{-5,182}) {
            g.fill(x+dx,y+1,x+dx+5,y+4,0xff612f28);
            g.fill(x+dx+1,y,x+dx+4,y+5,0xffffbd59);
            g.fill(x+dx+2,y+1,x+dx+3,y+3,0xffffefb8);
        }
    }
}
