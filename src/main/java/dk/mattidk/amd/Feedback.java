package dk.mattidk.amd;

import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import java.util.Locale;
import static dk.mattidk.amd.Options.*;

final class Feedback {
    static final int[] palette={0xffffac42,0xff51e0cc,0xff62bdff,0xffcd93ff,0xffff7886,0xffc7ec57};
    static int accent() { return palette[TINT.value]; }

    static final org.joml.Matrix4f screen=new org.joml.Matrix4f();
    static void enemies(DrawContext g,MinecraftClient c,float dt){
        if(!ENEMIES.on()||c.world==null)return;
        var cam=c.gameRenderer.getCamera().getPos();
        for(var e:c.world.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                c.player.getBoundingBox().expand(16),mob->mob.isAlive()&&!mob.isInvisibleTo(c.player))){
            var at=e.getLerpedPos(dt).add(0,e.getHeight()+.28,0);
            var rel=at.subtract(cam);
            var q=screen.transform(new org.joml.Vector4f((float)rel.x,(float)rel.y,(float)rel.z,1));
            if(q.w<.15f||Math.abs(q.x)>q.w||Math.abs(q.y)>q.w||!c.player.canSee(e))continue;
            int x=Math.round((1+q.x/q.w)*g.getScaledWindowWidth()*.5f)-13;
            int y=Math.round((1-q.y/q.w)*g.getScaledWindowHeight()*.5f)-2;
            int hp=Math.round(26*Math.clamp(e.getHealth()/e.getMaxHealth(),0f,1f));
            g.fill(x-1,y-1,x+27,y+4,0xe7140d1a);
            g.fill(x,y,x+hp,y+3,0xffba243d);
            g.fill(x,y,x+hp,y+1,0xffff8464);
        }
    }

    static void prompt(DrawContext g,MinecraftClient c,int x,int y) {
        if(!PROMPT.on() || !(c.crosshairTarget instanceof BlockHitResult hit)
            || hit.getType()!=HitResult.Type.BLOCK || c.player.isSneaking() || c.player.isUsingItem()) return;
        var state=c.world.getBlockState(hit.getBlockPos());
        var b=state.getBlock();
        if(!(b instanceof ButtonBlock || b instanceof LeverBlock || b instanceof FenceGateBlock
                || b instanceof CraftingTableBlock || state.createScreenHandlerFactory(c.world,hit.getBlockPos())!=null
                || b instanceof DoorBlock door && door.getBlockSetType().canOpenByHand()
                || state.isIn(net.minecraft.registry.tag.BlockTags.WOODEN_TRAPDOORS))) return;
        String text=c.options.useKey.getBoundKeyLocalizedText().getString()+"  "+b.getName().getString();
        int w=c.textRenderer.getWidth(text)+12;
        int left=Math.clamp(x-w/2,3,Math.max(3,g.getScaledWindowWidth()-w-3));
        int top=Math.clamp(y-25,3,g.getScaledWindowHeight()-18);
        g.fill(left,top,left+w,top+15,0xe808101a);
        g.fill(left,top,left+2,top+15,accent());
        g.drawTextWithShadow(c.textRenderer,text,left+7,top+4,0xffffffff);
    }

    static void meter(DrawContext g,int cx,int y,float remaining,int total,int ready,String key) {
        var font=MinecraftClient.getInstance().textRenderer;
        boolean done=remaining<=0;
        int color=done?0xff7cffe1:accent();
        String status=done?Text.translatable("amd.ready").getString():
                String.format(Locale.ROOT,"%.1f s",Math.ceil(remaining*.5)/10);
        int w=Math.max(100,font.getWidth(key)+font.getWidth(status)+34);
        int x=cx-w/2;
        g.fill(x-1,y-14,x+w+1,y+4,0xe106101a);
        g.fill(x+1,y-15,x+w-1,y+5,0xd906101a);
        for(int i=0;i<2;i++) for(int j=-3;j<=3;j++) {
            int dx=x+8+5*i-Math.abs(j)+(done?ready%4:0);
            g.fill(dx,y-8+j,dx+3,y-7+j,color);
        }
        g.drawTextWithShadow(font,key,x+21,y-12,0xfff1f8ff);
        g.drawTextWithShadow(font,status,x+w-font.getWidth(status)-4,y-12,color);
        int fill=(int)((w-6)*(1-remaining/Math.max(1,total)));
        g.fill(x+3,y-1,x+w-3,y+3,0xff344251);
        g.fill(x+3,y-1,x+3+fill,y+2,color);
        if(fill>1) g.fill(x+2+fill,y-1,x+3+fill,y+2,0xffffffff);
        for(int i=1;i<5;i++){
            int mark=x+3+(w-6)*i/5;
            g.fill(mark,y-1,mark+1,y+3,0xff0a1622);
        }
        if(done && ready>8) g.drawBorder(x-1,y-15,w+2,20,0xffbcfff6);
    }
}
