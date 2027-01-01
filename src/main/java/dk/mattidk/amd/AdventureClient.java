package dk.mattidk.amd;

import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import static dk.mattidk.amd.Options.*;

public class AdventureClient implements ClientModInitializer {
    public record Animation(int start, float yaw, boolean backward) {
        public float progress(float delta) {
            // The visual clip can finish independently of server movement and cooldown.
            float duration=backward?.533f/1.25f:.5f;
            return Math.clamp((tick-start+delta)*.05f/duration,0f,1f);
        }
    }
    public static final Map<Entity, Animation> rolls = new WeakHashMap<>();
    public static int tick, remaining, total, mode;
    public static double x, y = -42;
    public static float baseYaw, orbitPitch;
    private static boolean startFree;
    private static int ready;

    public static float cameraYaw() {
        return mode==1 ? baseYaw+ROTATION.value : baseYaw;
    }

    private static void enterFree(MinecraftClient c) {
        previous=c.options.getPerspective();
        baseYaw=c.player.getYaw();
        orbitPitch=24;
        mode=2;
        c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        c.worldRenderer.scheduleTerrainUpdate();
    }
    private static Perspective previous;
    static KeyBinding dash, camera, menu, closer, farther;

    public static boolean active() {
        var c = MinecraftClient.getInstance();
        return mode != 0 && c.player != null && c.getCameraEntity() == c.player
            && c.options.getPerspective() == Perspective.THIRD_PERSON_BACK;
    }

    private static KeyBinding bind(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.amd." + name,
            InputUtil.Type.KEYSYM, key, "category.amd"));
    }

    public void onInitializeClient() {
        CampFoliage.registerReload();
        CampMaterial.register();
        CampBackdrop.register();
        CampClouds.register();
        Options.load();
        CampLoading.ensureFolder();
        ClientTickEvents.END_CLIENT_TICK.register(CampSounds::tick);
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            if(c.currentScreen instanceof CampWorlds list)list.checkDeparture();
            if(c.currentScreen==null && c.world!=null)CampLoading.finish();
        });
        Nature.install();
        dash = bind("dash", GLFW.GLFW_KEY_R);
        camera = bind("camera", GLFW.GLFW_KEY_V);
        menu = bind("menu", GLFW.GLFW_KEY_O);
        closer = bind("closer", GLFW.GLFW_KEY_UP);
        farther = bind("farther", GLFW.GLFW_KEY_DOWN);
        ClientTickEvents.END_CLIENT_TICK.register(AdventureClient::update);
        ClientPlayConnectionEvents.JOIN.register((handler,sender,c) -> startFree=true);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, c) -> {
            startFree=false;
            rolls.clear();
            Nature.clear();
            Motion.reset();
            Ambience.reset();
            Pointer.highlighted = null;
            remaining = ready = 0;
            if (mode != 0) c.options.setPerspective(previous);
            mode = 0;
        });
        ClientPlayNetworking.registerGlobalReceiver(Adventure.Roll.ID, (msg, ctx) -> {
            var c = ctx.client();
            if (c.world == null) return;
            Entity entity = c.world.getEntityById(msg.entity());
            if (entity == null) return;
            rolls.put(entity, new Animation(tick, msg.yaw(),
                Math.cos(Math.toRadians(msg.yaw()-entity.getBodyYaw()))<-.7071));
            if (entity == c.player) remaining = total = msg.cooldown();
        });
        HudRenderCallback.EVENT.register((draw, counter) -> hud(draw,counter.getTickDelta(false)));
    }

    private static void update(MinecraftClient c) {
        var p = c.player;
        if (p == null || c.isPaused()) return;
        if (startFree && c.getCameraEntity()==p) {
            startFree=false;
            enterFree(c);
        }
        tick++;
        Nature.tick(c);
        Motion.tick(p.getPos());
        Ambience.tick(c);
        for(var player:c.world.getPlayers()) { Combos.track(player); Pose.tick(player); }
        if (remaining > 0) ready=--remaining==0?13:0;
        else if(ready>0) ready--;
        rolls.entrySet().removeIf(entry -> entry.getValue().progress(0)>=1
            || entry.getKey().isRemoved());
        if (PARTICLES.on()) for (Entity e : rolls.keySet()) {
            for (int i = 0; i < DENSITY.value; i++)
                c.world.addParticle(ParticleTypes.CLOUD, e.getParticleX(.5), e.getY()+.1,
                    e.getParticleZ(.5), 0, .018, 0);
        }
        if (c.options.getPerspective() != Perspective.THIRD_PERSON_BACK) mode = 0;
        if (c.currentScreen != null) return;
        if (mode==2 && Pointer.canControl() && !Pointer.aiming())
            p.setPitch(p.getPitch()*.7f);
        while (camera.wasPressed()) {
            if (mode==0) enterFree(c);
            else if (mode==2) {
                mode=1;
                x=0;
                y=-42;
            } else {
                mode=0;
                c.options.setPerspective(previous);
            }
            c.worldRenderer.scheduleTerrainUpdate();
            p.sendMessage(Text.translatable("amd.mode." + mode), true);
        }
        while (closer.wasPressed()) if (active()) ZOOM.adjust(-1);
        while (farther.wasPressed()) if (active()) ZOOM.adjust(1);
        while (dash.wasPressed()) {
            if (remaining > 0) continue;
            if (!ClientPlayNetworking.canSend(Adventure.Request.ID)) {
                p.sendMessage(Text.translatable("amd.missing"), true);
                continue;
            }
            var d = Dash.direction(p.getYaw(), p.input.movementForward, p.input.movementSideways);
            ClientPlayNetworking.send(new Adventure.Request((float)Math.toDegrees(Math.atan2(-d.x(), d.z()))));
        }
        if (menu.wasPressed()) c.setScreen(new OptionsScreen());
    }


    private static void hud(DrawContext draw,float dt) {
        var c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden || c.currentScreen != null) return;
        Feedback.enemies(draw,c,dt);
        int cx = draw.getScaledWindowWidth()/2, cy = draw.getScaledWindowHeight()/2;
        if (Pointer.enabled()) {
            int u = cx + (int)x, v = cy + (int)y;
            boolean lock = Pointer.highlighted != null && HIGHLIGHT.on();
            Feedback.prompt(draw,c,u,v);
            if (mode==1) GuiArt.art(draw,lock?"aim":"pointer",u-1,v-1,16,16);
            else {
                draw.fill(u-2,v-2,u+3,v+3,0x99061219);
                draw.fill(u-1,v-1,u+2,v+2,lock?Feedback.accent():0xffffffff);
            }
        }
        if (!HUD.on() || (remaining<=0 && (!READY.on() || ready==0))
                || !ClientPlayNetworking.canSend(Adventure.Request.ID)) return;
        Feedback.meter(draw,cx,cy*2-OFFSET.value,Math.max(0,remaining-dt),total,ready,
                dash.getBoundKeyLocalizedText().getString());
    }
}
