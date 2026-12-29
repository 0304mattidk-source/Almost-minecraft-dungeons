package dk.mattidk.amd;

import java.util.WeakHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;

public final class Combos {
    private record Strike(int tick,int index,boolean jump) {}
    private static final WeakHashMap<PlayerEntity,Strike> strikes=new WeakHashMap<>();

    static void track(PlayerEntity p) {
        if(!Options.COMBO.on() || !(p.getMainHandStack().getItem() instanceof SwordItem)
                || p.isUsingItem() || AdventureClient.rolls.containsKey(p)) {
            strikes.remove(p);
            return;
        }
        if(!p.handSwinging || p.preferredHand!=Hand.MAIN_HAND) return;
        var last=strikes.get(p);
        // Capture the restart once per swing, independently of render layers and FPS.
        int start=p.age-Math.max(0,p.handSwingTicks);
        if(last!=null && start<=last.tick+1) return;
        boolean jump=!p.isOnGround() && !p.isTouchingWater() && !p.isClimbing() && !p.getAbilities().flying;
        int next=last==null?0:EffectMath.nextCut(last.index,start-last.tick,last.jump);
        strikes.put(p,new Strike(start,next,jump));
    }

    public static int variant(PlayerEntity p) {
        var strike=strikes.get(p);
        return strike==null || !Options.COMBO.on()?0:strike.jump?3:strike.index;
    }
}
