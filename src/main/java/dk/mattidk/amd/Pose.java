package dk.mattidk.amd;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.*;
import java.util.WeakHashMap;
import static java.lang.Math.*;

public final class Pose {
    public interface Joint { void amd$set(float v); float amd$get(); }

    // Split each vertical skin face at its UV midpoint. Both halves share
    // the same bisector at the joint so the sleeve cannot open at the elbow.
    public static void draw(ModelPart.Cuboid box,float angle,MatrixStack.Entry entry,VertexConsumer out,int light,int overlay,int color){
        float pivot=(box.minY+box.maxY)*.5f, c=(float)cos(angle),s=(float)sin(angle);
        for(var face:box.sides){
            var n=face.direction;
            boolean cap=abs(n.y)>.5;
            for(int part=0;part<(cap?1:2);part++){
                boolean lower=cap?face.vertices[0].pos.y>pivot:part==1;
                float ny=lower?c*n.y-s*n.z:n.y,nz=lower?s*n.y+c*n.z:n.z;
                for(int i=0;i<4;i++){
                    var a=face.vertices[i];
                    float x=a.pos.x,y=a.pos.y,z=a.pos.z,u=a.u,v=a.v;
                    if((y>pivot)!=lower){
                        var b=face.vertices[(i+1)%4];
                        if(b.pos.y==y)b=face.vertices[(i+3)%4];
                        u=(u+b.u)*.5f; v=(v+b.v)*.5f;
                        y=pivot+EffectMath.seam(z,s,c);
                    }else if(lower){
                        float dy=y-pivot;
                        y=pivot+c*dy-s*z;
                        z=s*dy+c*z;
                    }
                    out.vertex(entry,x/16,y/16,z/16).color(color).texture(u,v).overlay(overlay).light(light).normal(entry,n.x,ny,nz);
                }
            }
        }
    }

    private static class State {
        final Locomotion motion=new Locomotion();
        float draw,recoil,equip;
        boolean airborne,ranged,charged;
        Item item;
    }
    private static final WeakHashMap<PlayerEntity,State> states=new WeakHashMap<>();
    static void tick(PlayerEntity p){
        var st=states.computeIfAbsent(p,k->new State());
        st.recoil*=.69f;st.equip*=.76f;
        boolean air=!p.isOnGround()&&!p.isTouchingWater()&&!p.getAbilities().flying&&!p.isClimbing()&&!p.hasVehicle()&&!p.isFallFlying();
        st.motion.update(air,p.isOnGround(),(float)(p.getY()-p.prevY),p.fallDistance,
                Math.hypot(p.getX()-p.prevX,p.getZ()-p.prevZ)>.01,p.isSprinting(),
                p.handSwinging||p.isUsingItem()||p.isSneaking()||AdventureClient.rolls.containsKey(p));
        st.airborne=air;
        Item item=p.getMainHandStack().getItem();
        if(st.item!=null&&item!=st.item)st.equip=1;
        st.item=item;
        boolean using=p.isUsingItem() && (p.getActiveItem().getItem() instanceof RangedWeaponItem||p.getActiveItem().getItem() instanceof TridentItem);
        if(st.ranged&&!using && !(item instanceof CrossbowItem))st.recoil=1;
        boolean loaded=item instanceof CrossbowItem&&CrossbowItem.isCharged(p.getMainHandStack());
        if(st.charged&&!loaded&&item instanceof CrossbowItem)st.recoil=1;
        st.charged=loaded;
        st.draw+=((using?1:0)-st.draw)*.36f;
        st.ranged=using;
    }

    private static void set(ModelPart part,float value){((Joint)(Object)part).amd$set(value);}
    private static void bend(BipedEntityModel<?> m,float r,float l,float kr,float kl){
        set(m.rightArm,r);set(m.leftArm,l);set(m.rightLeg,kr);set(m.leftLeg,kl);
        if(m instanceof PlayerEntityModel<?> skin){
            set(skin.rightSleeve,r);set(skin.leftSleeve,l);set(skin.rightPants,kr);set(skin.leftPants,kl);
        }
    }
    public static void apply(BipedEntityModel<?> m,net.minecraft.entity.LivingEntity entity,float phase,float amount,float age){
        if(!(entity instanceof PlayerEntity p)||!Options.JOINTS.on()||!Options.ACTIONS.on()
           ||p.isSleeping()||p.hasVehicle()||p.isSwimming()||p.isFallFlying()){
            bend(m,0,0,0,0);return;
        }
        var st=states.get(p);
        if(st==null){bend(m,0,0,0,0);return;}
        boolean right=p.getMainArm()==Arm.RIGHT;
        if(p.isUsingItem()&&p.getActiveHand()==Hand.OFF_HAND)right=!right;
        var hand=right?m.rightArm:m.leftArm;
        var free=right?m.leftArm:m.rightArm;
        float stride=(float)sin(phase*.6662),speed=min(1,amount),idle=(1-speed)*Options.IDLE.value*.01f;
        float dt=clamp(age-p.age,0f,1f);
        var motion=st.motion;
        float flight=motion.air(dt),land=motion.landing(dt);
        float run=.5f+.5f*motion.run(dt);
        boolean heavy=st.item instanceof AxeItem || st.item instanceof MaceItem;
        float look=motion.look(dt)*idle;
        float gesture=look*(float)sin(PI*min(1,motion.time(dt)/3.333f));
        float arm=.09f+speed*run*.79f,other=arm;
        float k=.06f+.91f*speed*run,kr=k*max(0,stride)+land,kl=k*max(0,-stride)+land;
        var roll=AdventureClient.rolls.get(p);
        if(roll!=null&&Options.ROLL.on()){
            float t=roll.progress(dt);
            float f=(float)sin(PI*t);
            double dir=toRadians(roll.yaw()-p.bodyYaw);
            kr=f*(1.34f+.32f*(float)sin(dir));kl=2.68f*f-kr;
            arm=f*(1.12f+.27f*(float)cos(dir));other=1.98f*f-arm;
        }else{
            if(flight>.01f){
                float lift=motion.phase==Locomotion.Phase.LAND || motion.phase==Locomotion.Phase.HEAVY ? -1 : motion.phase==Locomotion.Phase.FALL
                    ? 1-2*Locomotion.ease(motion.time(dt)/.20f):1;
                lift+=.09f*(float)sin(motion.time(dt)*2*PI/.833);
                m.body.pitch+=flight*(heavy?.22f:.11f);
                if(heavy)arm+=.38f*flight;
                kr+=(.57f+.32f*lift-kr)*flight;kl+=(.54f-.28f*lift-kl)*flight;
                m.rightLeg.pitch-=.31f*lift*flight;m.leftLeg.pitch+=.31f*lift*flight;
                free.roll+=(right?-1:1)*(.35f-.26f*lift)*flight;
            }
            if(!p.isSneaking())m.body.pitch+=land*(heavy?.39f:.26f);
            if(!p.isUsingItem()&&!p.handSwinging&&!st.airborne&&!p.isSneaking()){
                m.body.pitch+=.026f*idle*(float)sin(age*.05*2*PI/2.667)+.13f*speed*run;
                m.head.yaw+=gesture*.48f*(float)sin(motion.time(dt)*2.65);
                if(st.item instanceof SwordItem || heavy){
                    hand.pitch-=.92f*gesture;
                    hand.yaw+=(right?.41f:-.41f)*gesture;
                    m.head.pitch+=.26f*gesture;
                    arm+=.56f*gesture;
                }
                if(heavy){arm+=.38f;hand.pitch-=.46f;hand.roll+=(right?1:-1)*.18f;}
                if(st.item instanceof CrossbowItem)m.body.yaw+=(right?1:-1)*.18f;
                m.hat.copyTransform(m.head);
                if(st.item instanceof SwordItem||st.item instanceof TridentItem)arm+=.36f;
                if(st.item instanceof BowItem)hand.roll+=(right?1:-1)*.34f;
                if(st.item instanceof CrossbowItem){arm=.63f;other=.52f;}
                hand.pitch-=st.equip*.74f;
            }
            if(p.isUsingItem()&&p.getActiveItem().getUseAction()==UseAction.EAT){
                arm=1.47f;hand.pitch=-.81f+.1f*(float)sin(age*1.7);
                hand.yaw=right?-.36f:.36f;
            }else if(st.draw>.01f){
                arm=.08f+st.draw*(st.item instanceof CrossbowItem?.68f:.33f);
                other=.12f;
            }
            if(p.handSwinging&&heavy){
                float strike=Locomotion.ease(m.handSwingProgress*4)*Locomotion.ease((1-m.handSwingProgress)*3);
                hand.pitch-=strike*(1.9f-2.1f*Locomotion.ease((m.handSwingProgress-.25f)*2.5f));
                free.roll+=(right?-.55f:.55f)*strike;
                m.body.pitch+=.26f*strike;
            }
            if(p.handSwinging&&st.item instanceof SwordItem)arm=.48f*(1-m.handSwingProgress);
            hand.pitch-=st.recoil*(st.item instanceof TridentItem?.9f:.35f);
            m.rightLeg.pitch-=kr*.47f;m.leftLeg.pitch-=kl*.47f;
            hand.pitch+=arm*.38f;free.pitch+=other*.38f;
        }
        bend(m,right?-arm:-other,right?-other:-arm,kr,kl);
    }
}
