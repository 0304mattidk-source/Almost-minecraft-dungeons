package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import org.joml.Vector3f;
import static dk.mattidk.amd.AdventureClient.*;

public final class Pointer {
    public static MobEntity highlighted;
    public static boolean enabled() {
        var c = MinecraftClient.getInstance();
        return canControl() && c.currentScreen==null;
    }

    public static boolean canControl() {
        var c=MinecraftClient.getInstance();
        return active() && !c.player.isSleeping()
            && !c.player.hasVehicle() && !c.player.isSpectator() && !c.player.isFallFlying() && !c.player.isSwimming();
    }

    public static void move(double dx, double dy) {
        var window = MinecraftClient.getInstance().getWindow();
        double gain = Options.SENSITIVITY.value / 100.0;
        double w = window.getScaledWidth() * .5 - 1, h = window.getScaledHeight() * .5 - 1;
        x = Math.clamp(x + dx * gain, -w, w);
        y = Math.clamp(y + dy * gain, -h, h);
    }

    public static void pick(double fov) {
        highlighted = null;
        if (!enabled()) return;
        var c = MinecraftClient.getInstance();
        var camera = c.gameRenderer.getCamera();
        if (!camera.isReady()) return;
        if(mode==2) {
            x=0;
            // Move the raised reticle onto the camera axis at the vertical limit.
            double blend=Math.clamp((90.0-camera.getPitch())/24,0,1);
            y=-.085*c.getWindow().getScaledHeight()*blend*blend*(3-2*blend);
        } else move(0,0);
        var p = c.player;
        var eyes = p.getEyePos();
        double k = 2 * Math.tan(Math.toRadians(fov * .5)) / c.getWindow().getScaledHeight();
        var v = new Vector3f((float)(x*k), (float)(-y*k), -1).rotate(camera.getRotation()).normalize();
        boolean down=mode==2 && camera.getPitch()>=89.95f;
        Vec3d from=down?eyes:camera.getPos();
        Vec3d end=down?eyes.add(0,-96,0):from.add(v.x*96,v.y*96,v.z*96);
        var block = c.world.raycast(new RaycastContext(from,end,RaycastContext.ShapeType.OUTLINE,
            RaycastContext.FluidHandling.NONE,p) {
            @Override public net.minecraft.util.shape.VoxelShape getBlockShape(net.minecraft.block.BlockState state,
                    net.minecraft.world.BlockView world, BlockPos pos) {
                return !down && Veil.pass(pos) ? net.minecraft.util.shape.VoxelShapes.empty() : super.getBlockShape(state,world,pos);
            }
        });
        var point = block.getPos();
        var entity = ProjectileUtil.raycast(p, from, point, new Box(from,point).expand(1),
            e -> e != p && !e.isSpectator() && e.canHit() && !e.isInvisibleTo(p),
            from.squaredDistanceTo(point));
        var stack = p.getActiveItem();
        boolean bow = stack.getItem() instanceof BowItem;
        boolean ranged = bow || stack.getItem() instanceof TridentItem;
        HitResult hit = BlockHitResult.createMissed(point, block.getSide(), block.getBlockPos());
        c.targetedEntity = null;
        if (entity != null) {
            var e = entity.getEntity();
            point = entity.getPos();
            if (p.canInteractWithEntity(e, 0) && p.canSee(e)) {
                hit = entity;
                c.targetedEntity = e;
            }
            if (ranged && e instanceof MobEntity mob && mob.isAlive() && p.canSee(mob)
                    && p.squaredDistanceTo(mob) <= 64*64) {
                highlighted = mob;
                point = mob.getBoundingBox().getCenter();
                double speed = bow ? 3 * BowItem.getPullProgress(p.getItemUseTime()) : 2.5;
                // Approximate gravity over the flight time. Vanilla still simulates the shot.
                double time = Math.min(35, eyes.distanceTo(point) / Math.max(1, speed));
                point = point.add(0, .1 + .025*time*(time-1), 0);
            }
        } else if (block.getType() == HitResult.Type.BLOCK && eyes.distanceTo(point) <= p.getBlockInteractionRange()) {
            var wall = c.world.raycast(new RaycastContext(eyes, point.add(point.subtract(eyes).normalize().multiply(.01)),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE,p));
            if (wall.getType() == HitResult.Type.MISS || wall.getBlockPos().equals(block.getBlockPos())) hit = block;
        }
        c.crosshairTarget = hit;
        if(mode==2 && !aiming() && !forcing) return;
        var d = point.subtract(eyes);
        float yaw = (float)Math.toDegrees(Math.atan2(-d.x,d.z));
        if(d.horizontalLengthSquared()>1e-8)p.setYaw(p.getYaw() + MathHelper.wrapDegrees(yaw - p.getYaw()));
        p.setPitch((float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength())));
    }

    private static boolean forcing;
    public static boolean aiming() {
        var c=MinecraftClient.getInstance();
        return c.player.isUsingItem() || c.options.useKey.isPressed() || c.options.attackKey.isPressed();
    }

    public static void faceTarget() {
        if(mode!=2 || !enabled()) return;
        var c=MinecraftClient.getInstance();
        var p=c.player;
        forcing=true;
        try { c.gameRenderer.updateCrosshairTarget(1); }
        finally { forcing=false; }
        p.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(p.getYaw(),p.getPitch(),p.isOnGround()));
    }

    public static void release() {
        if (!enabled()) return;
        var c = MinecraftClient.getInstance();
        var p = c.player;
        var item = p.getActiveItem().getItem();
        if (item instanceof BowItem || item instanceof TridentItem) {
            c.gameRenderer.updateCrosshairTarget(1);
            p.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(p.getYaw(),p.getPitch(),p.isOnGround()));
        }
    }
}
