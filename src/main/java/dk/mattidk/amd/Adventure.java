package dk.mattidk.amd;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.sound.*;

public class Adventure implements ModInitializer {
    static final String MOD = "almost_minecraft_dungeons";
    private final Map<UUID, Long> ready = new HashMap<>();

    public record Request(float yaw) implements CustomPayload {
        static final Id<Request> ID = new Id<>(Identifier.of(MOD, "dash"));
        static final PacketCodec<RegistryByteBuf, Request> CODEC =
            PacketCodec.tuple(PacketCodecs.FLOAT, Request::yaw, Request::new);
        public Id<Request> getId() { return ID; }
    }

    public record Roll(int entity, float yaw, int cooldown) implements CustomPayload {
        static final Id<Roll> ID = new Id<>(Identifier.of(MOD, "roll"));
        static final PacketCodec<RegistryByteBuf, Roll> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, Roll::entity, PacketCodecs.FLOAT, Roll::yaw,
            PacketCodecs.VAR_INT, Roll::cooldown, Roll::new);
        public Id<Roll> getId() { return ID; }
    }

    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(Request.ID, Request.CODEC);
        PayloadTypeRegistry.playS2C().register(Roll.ID, Roll.CODEC);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ready.clear();
            Rules.load(server.getSavePath(WorldSavePath.ROOT).resolve("amd.properties"));
        });
        Rules.commands();
        ServerPlayNetworking.registerGlobalReceiver(Request.ID, (msg, ctx) -> dash(ctx.player(), msg.yaw()));
    }

    private void dash(ServerPlayerEntity p, float yaw) {
        long now = p.getServerWorld().getTime();
        if (!Float.isFinite(yaw) || !Rules.enabled() || !p.isAlive() || p.isSpectator()
            || p.hasVehicle() || p.isSleeping() || p.isFallFlying() || p.getAbilities().flying
            || p.isTouchingWater() || p.isInLava() || (!p.isOnGround() && !Rules.air())
            || now < ready.getOrDefault(p.getUuid(), 0L)) return;

        int cooldown = Rules.cooldown();
        ready.put(p.getUuid(), now + cooldown);
        var dir = Dash.direction(yaw, 1, 0);
        double speed = Rules.speed() / 100.0;
        p.setVelocity(dir.x() * speed, p.isOnGround() ? 0.18 : p.getVelocity().y, dir.z() * speed);
        p.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(p));
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
            SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.55f, 1.25f);
        Roll roll = new Roll(p.getId(), yaw, cooldown);
        ServerPlayNetworking.send(p, roll);
        for (var watcher : PlayerLookup.tracking(p)) {
            if (watcher != p && ServerPlayNetworking.canSend(watcher, Roll.ID))
                ServerPlayNetworking.send(watcher, roll);
        }
    }
}
