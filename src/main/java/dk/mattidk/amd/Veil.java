package dk.mattidk.amd;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;

public final class Veil {
    private static final boolean VANILLA = !FabricLoader.getInstance().isModLoaded("sodium")
        && !FabricLoader.getInstance().isModLoaded("iris");
    public static boolean supported;
    public static float depth, radius;
    private static float amount;
    private static long last;

    public static boolean enabled() {
        return VANILLA && supported && Options.FADE.on() && AdventureClient.active();
    }

    public static void update(Camera camera) {
        long now = System.nanoTime();
        float step = Math.min(1, (now-last)/155000000f);
        last = now;
        if (!enabled()) {
            amount = radius = 0;
            return;
        }
        var c = MinecraftClient.getInstance();
        var p = c.player;
        var pos = camera.getPos();
        var eyes = p.getCameraPosVec(camera.getLastTickDelta());
        depth = (float)pos.distanceTo(eyes) - .22f;
        boolean blocked = false;
        for (double offset : new double[]{0, -.85, -1.42}) {
            if (c.world.raycast(new RaycastContext(pos,eyes.add(0,offset,0),
                    RaycastContext.ShapeType.VISUAL,RaycastContext.FluidHandling.NONE,p))
                    .getType() == HitResult.Type.BLOCK) {
                blocked = true;
                break;
            }
        }
        amount = Math.clamp(amount + (blocked ? step : -step),0f,1f);
        radius = amount*amount*(3-2*amount)*Math.clamp(3.2f/Math.max(1,depth),.18f,.52f);
    }

    public static boolean terrain(String name) {
        return name.equals("rendertype_solid") || name.equals("rendertype_cutout")
            || name.equals("rendertype_cutout_mipped") || name.equals("rendertype_translucent");
    }

    // Screen-door transparency keeps the depth buffer correct for solid terrain.
    public static final String MAIN = """
        uniform vec4 amdVeil;
        void main() {
            if (amdVeil.w > 0.0 && gl_FragCoord.w * amdVeil.z > 1.0) {
                vec2 d = (gl_FragCoord.xy - amdVeil.xy) / amdVeil.w;
                float coverage = smoothstep(0.70, 1.0, length(d));
                float noise = fract(52.982 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
                if (noise >= coverage) discard;
            }
        """;
}
