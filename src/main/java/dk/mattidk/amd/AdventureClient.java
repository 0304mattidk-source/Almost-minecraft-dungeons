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
    public record Animation(int start, float yaw) {}
    public static final Map<Entity, Animation> rolls = new WeakHashMap<>();
    public static int tick, remaining, total, mode;
    public static double x, y = -42;
    public static float baseYaw;
    private static Perspective previous;
    private static KeyBinding dash, camera, menu, closer, farther;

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
        Options.load();
        dash = bind("dash", GLFW.GLFW_KEY_R);
        camera = bind("camera", GLFW.GLFW_KEY_V);
        menu = bind("menu", GLFW.GLFW_KEY_O);
        closer = bind("closer", GLFW.GLFW_KEY_UP);
        farther = bind("farther", GLFW.GLFW_KEY_DOWN);
        ClientTickEvents.END_CLIENT_TICK.register(AdventureClient::update);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, c) -> {
            rolls.clear();
            remaining = 0;
            if (mode != 0) c.options.setPerspective(previous);
            mode = 0;
        });
        ClientPlayNetworking.registerGlobalReceiver(Adventure.Roll.ID, (msg, ctx) -> {
            var c = ctx.client();
            if (c.world == null) return;
            Entity entity = c.world.getEntityById(msg.entity());
            if (entity == null) return;
            rolls.put(entity, new Animation(tick, msg.yaw()));
            if (entity == c.player) remaining = total = msg.cooldown();
        });
        HudRenderCallback.EVENT.register((draw, counter) -> hud(draw));
    }

    private static void update(MinecraftClient c) {
        var p = c.player;
        if (p == null || c.isPaused()) return;
        tick++;
        if (remaining > 0) remaining--;
        rolls.entrySet().removeIf(entry -> tick - entry.getValue().start() >= Dash.DURATION
            || entry.getKey().isRemoved());
        if (PARTICLES.on()) for (Entity e : rolls.keySet()) {
            for (int i = 0; i < DENSITY.value; i++)
                c.world.addParticle(ParticleTypes.CLOUD, e.getParticleX(.5), e.getY()+.1,
                    e.getParticleZ(.5), 0, .018, 0);
        }
        if (c.options.getPerspective() != Perspective.THIRD_PERSON_BACK) mode = 0;
        if (c.currentScreen != null) return;
        while (camera.wasPressed()) {
            if (mode == 0) {
                previous = c.options.getPerspective();
                baseYaw = p.getYaw();
                x = 0;
                y = -42;
            }
            mode = (mode + 1) % 3;
            c.options.setPerspective(mode == 0 ? previous : Perspective.THIRD_PERSON_BACK);
            c.worldRenderer.scheduleTerrainUpdate();
            p.sendMessage(Text.translatable("amd.mode." + mode), true);
        }
        if (mode == 1 && active() && !p.hasVehicle() && !p.isSleeping()) aim();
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

    public static void aim() {
        var p = MinecraftClient.getInstance().player;
        if (Math.hypot(x, y) < 2) return;
        double forward = -y / Math.sin(Math.toRadians(ANGLE.value));
        float target = baseYaw + ROTATION.value + (float)Math.toDegrees(Math.atan2(x, forward));
        p.setYaw(p.getYaw() + net.minecraft.util.math.MathHelper.wrapDegrees(target - p.getYaw()));
        p.setPitch(AIM.value);
    }

    private static void hud(DrawContext draw) {
        var c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden || c.currentScreen != null) return;
        int cx = draw.getScaledWindowWidth()/2, cy = draw.getScaledWindowHeight()/2;
        if (active() && mode == 1) {
            int u = cx + (int)x, v = cy + (int)y;
            draw.fill(u-4,v-1,u+5,v+2,0xff15212d);
            draw.fill(u-1,v-4,u+2,v+5,0xff15212d);
            draw.fill(u-3,v,u+4,v+1,0xffffda7a);
            draw.fill(u,v-3,u+1,v+4,0xffffda7a);
        }
        if (!HUD.on() || !ClientPlayNetworking.canSend(Adventure.Request.ID)) return;
        int left = cx-39, top = cy*2 - OFFSET.value;
        int color = remaining == 0 ? 0xff70f5ce : 0xffffbd62;
        draw.fill(left-2,top-2,left+80,top+6,0xdf101527);
        draw.fill(left,top,left+(remaining == 0 ? 78 : 78*(total-remaining)/total),top+4,color);
        String label = dash.getBoundKeyLocalizedText().getString() + "  " +
            (remaining == 0 ? "Dash" : String.format(Locale.ROOT,"%.1f s", remaining / 20.0));
        draw.drawCenteredTextWithShadow(c.textRenderer,label,cx,top-12,color);
    }
}
