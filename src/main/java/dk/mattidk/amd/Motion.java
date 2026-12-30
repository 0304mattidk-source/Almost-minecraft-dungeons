package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Motion {
    public static float yaw, pitch, zoom;
    public static float kick;
    private static float fall,shock,night;
    private static long last;

    public static void hit(float size,double distance){
        if(Pointer.canControl())shock=Math.max(shock,EffectMath.shock(size,distance));
    }
    private static Vec3d previous;
    private static float speed, oldSpeed;
    private static boolean following;

    static void reset() {
        last=0;
        fall=shock=night=kick=0;
        previous=null;
        following=false;
        speed=oldSpeed=0;
    }

    static void tick(Vec3d pos) {
        var c=MinecraftClient.getInstance();
        var p=c.player;
        shock*=.74f;
        if(p.isOnGround() && fall>2.6f)hit(Math.min(4,fall*.58f),0);
        fall=p.isOnGround()||p.isTouchingWater()?0:p.fallDistance;
        float dim=Options.NIGHT.on()&&c.world.isNight()&&c.world.getDimension().hasSkyLight()?1:0;
        night+=(dim-night)*.065f;
        double travel=previous==null?0:pos.subtract(previous).horizontalLength();
        previous=pos;
        oldSpeed=speed;
        if(!Pointer.canControl() || travel>2) {
            oldSpeed=speed=0;
            return;
        }
        float target=Pointer.aiming()?0:(float)Math.clamp((travel-.17)/.32,0,1);
        speed+=(target-speed)*(target>speed?.42f:.23f);
    }

    public static double extraFov(float delta) {
        if(!Pointer.canControl()) return 0;
        return MathHelper.lerp(delta,oldSpeed,speed)*Options.FOV.value
                *MinecraftClient.getInstance().options.getFovEffectScale().getValue();
    }

    public static void update() {
        long now=System.nanoTime();
        double dt=(now-last)*1e-9;
        boolean control=Pointer.canControl();
        int smooth=Options.SMOOTH.value;
        float gain=last==0 || !following ? 1 : EffectMath.follow(dt,smooth);
        last=now;
        following=control;
        float fraction=MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
        float pace=MathHelper.lerp(fraction,oldSpeed,speed);
        float distance=Options.ZOOM.value+Options.PULL.value*.017f*pace-.42f*night;
        zoom+= (Math.clamp(distance,2f,16f)-zoom)*gain;
        kick=control&&!Pointer.aiming()?shock*Options.SHAKE.value*.013f*(float)Math.sin((AdventureClient.tick+fraction)*2.1):0;
        if(!control) return;
        float target=AdventureClient.cameraYaw();
        yaw+=MathHelper.wrapDegrees(target-yaw)*gain;
        pitch+=((AdventureClient.mode==1?Options.ANGLE.value:AdventureClient.orbitPitch)-pitch)*gain;
        if(pitch>89.95f) pitch=90f;
    }

    public static float movementYaw() {
        return following ? yaw : AdventureClient.cameraYaw();
    }
}
