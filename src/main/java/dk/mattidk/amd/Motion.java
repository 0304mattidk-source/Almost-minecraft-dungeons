package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Motion {
    public static float yaw, pitch, zoom;
    private static long last;
    private static Vec3d previous;
    private static float speed, oldSpeed;
    private static boolean following;

    static void reset() {
        last=0;
        previous=null;
        following=false;
        speed=oldSpeed=0;
    }

    static void tick(Vec3d pos) {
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
        zoom+= (Options.ZOOM.value-zoom)*gain;
        if(!control) return;
        float target=AdventureClient.cameraYaw();
        yaw+=MathHelper.wrapDegrees(target-yaw)*gain;
        pitch+=((AdventureClient.mode==1?Options.ANGLE.value:AdventureClient.orbitPitch)-pitch)*gain;
    }

    public static float movementYaw() {
        return following ? yaw : AdventureClient.cameraYaw();
    }
}
