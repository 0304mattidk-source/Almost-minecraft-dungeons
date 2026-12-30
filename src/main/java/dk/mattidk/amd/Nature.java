package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Short-lived, world-space effects. All positions are relative to the camera only at draw time. */
final class Nature {
    private static final Random random=new Random();
    private static final ArrayList<Leaf> leaves=new ArrayList<>();
    private static final ArrayList<Wave> waves=new ArrayList<>();
    private static final IdentityHashMap<Entity,Track> tracks=new IdentityHashMap<>();
    private static ClientWorld world;
    private static int clock;
    private record Track(Vec3d pos,boolean wet,int last,int emitted) {}
    private record Wave(Vec3d center,int born,int life,double heading,double scale,boolean wake) {}

    static void install() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Nature::render);
    }

    static void clear() {
        world=null;
        leaves.clear();
        waves.clear();
        tracks.clear();
    }

    static void tick(MinecraftClient client) {
        if(world!=client.world) {
            clear();
            world=client.world;
        }
        clock++;
        atmosphere(client.player.getBlockPos());
        if(Options.LEAVES.on()) {
            leaves.removeIf(Leaf::step);
            var center=client.player.getBlockPos();
            for(int i=0;i<24 && leaves.size()<72;i++) {
                var block=center.add(random.nextInt(21)-10,random.nextInt(13),random.nextInt(21)-10);
                var state=world.getBlockState(block);
                if(!state.isIn(BlockTags.LEAVES) || !world.isAir(block.down())) continue;
                if(random.nextInt(4)!=0) continue;
                int tint=client.getBlockColors().getColor(state,world,block,0);
                if(state.isOf(Blocks.CHERRY_LEAVES)) tint=0xffb3c9;
                else if(tint==-1) tint=0xa7c555;
                leaves.add(new Leaf(block,tint));
                break;
            }
        } else leaves.clear();

        if(Options.WATER.on()) {
            waves.removeIf(w->clock-w.born>=w.life);
            for(var p:world.getPlayers())
                if(!p.hasVehicle() && !p.isSpectator() && p.squaredDistanceTo(client.player)<1024) track(p);
            for(var boat:world.getEntitiesByClass(BoatEntity.class,client.player.getBoundingBox().expand(32),b->true))
                track(boat);
            for(var animal:world.getEntitiesByClass(net.minecraft.entity.passive.AnimalEntity.class,
                    client.player.getBoundingBox().expand(16),a->a.isTouchingWater()&&!a.hasVehicle()))
                track(animal);
            tracks.values().removeIf(t->t.last!=clock);
        } else {
            waves.clear();
            tracks.clear();
        }
    }

    // Visit one vertical slice each tick. Limit emission even inside a large lava lake.
    private static void atmosphere(BlockPos origin) {
        if(Options.DUST.on()&&Veil.lighting()&&clock%3==0){
            var p=origin.add(random.nextInt(13)-6,random.nextInt(4),random.nextInt(13)-6);
            if(world.isAir(p)&&world.getLightLevel(p)>8){
                world.addParticle(ParticleTypes.WHITE_ASH,p.getX()+random.nextDouble(),p.getY()+.6,p.getZ()+.5,.008,-.004,.003);
                if(Options.GROUND.value>random.nextInt(100)&&!world.isAir(p.down()))
                    world.addParticle(ParticleTypes.CLOUD,p.getX()+.5,p.getY()+.08,p.getZ()+.5,.012,0,.002);
            }
        }
        if(!Options.EMBERS.on() && !(Options.WATER.on()&&Options.SPLASH.on()))return;
        int budget=4;
        for(int x=-7;x<=7;x++)for(int y=-4;y<=4;y++){
            var p=origin.add(x,y,clock%15-7);
            var b=world.getBlockState(p);
            if(Options.EMBERS.on()&&b.getLuminance()>0&&world.isAir(p.up())
               &&(b.isOf(Blocks.LAVA)||b.getBlock() instanceof net.minecraft.block.CampfireBlock
               ||b.getBlock() instanceof net.minecraft.block.TorchBlock||b.isOf(Blocks.FIRE))){
                world.addParticle(ParticleTypes.SMALL_FLAME,p.getX()+.5,p.getY()+.87,p.getZ()+.5,
                    random.nextGaussian()*.015,.04+random.nextDouble()*.04,random.nextGaussian()*.015);
                if(--budget==0)return;
            }
            if(!Options.WATER.on()||!Options.SPLASH.on()||!b.isOf(Blocks.WATER)
                    ||!b.getFluidState().get(net.minecraft.fluid.FlowableFluid.FALLING))continue;
            var below=world.getBlockState(p.down());
            if(!below.isSolidBlock(world,p.down())&&!below.getFluidState().isStill())continue;
            if(below.isAir())continue;
            for(var side:net.minecraft.util.math.Direction.Type.HORIZONTAL){
                var edge=p.offset(side);
                if(!world.isAir(edge))continue;
                double surface=surface(edge.down());
                if(Double.isNaN(surface))surface=p.getY()+.08;
                var center=new Vec3d(edge.getX()+.5-side.getOffsetX()*.44,surface+.03,edge.getZ()+.5-side.getOffsetZ()*.44);
                splash(center,6);
                if(Options.FOAM.on()&&waves.size()<96)waves.add(new Wave(center,clock,18,0,.68,false));
                if(--budget==0)return;
                break;
            }
        }
    }

    private static void splash(Vec3d pos,int count){
        if(!Options.SPLASH.on())return;
        for(int i=0;i<count;i++){
            double a=6.283*i/count;
            world.addParticle(ParticleTypes.SPLASH,pos.x+.21*Math.cos(a),pos.y,pos.z+.21*Math.sin(a),
                    .1*Math.cos(a),random.nextDouble()*.24,.1*Math.sin(a));
        }
    }

    private static double surface(BlockPos pos) {
        var fluid=world.getFluidState(pos);
        if(!fluid.isIn(FluidTags.WATER) || !world.getBlockState(pos.up()).isAir()
                || !world.getBlockState(pos).isOf(Blocks.WATER)) return Double.NaN;
        return pos.getY()+fluid.getHeight(world,pos);
    }

    private static void track(Entity entity) {
        boolean boat=entity instanceof BoatEntity;
        Vec3d pos=entity.getPos();
        Track old=tracks.get(entity);
        int emitted=old==null?clock:old.emitted;
        BlockPos at=BlockPos.ofFloored(pos);
        double y=surface(at);
        if(Double.isNaN(y)) y=surface(at.up());
        if(Double.isNaN(y)) y=surface(at.down());
        boolean wet=pos.y<=y+(boat?.16:.015) && pos.y>y-(boat?.8:1.75);
        if(old!=null && wet && waves.size()<96) {
            Vec3d delta=pos.subtract(old.pos);
            double speed=delta.horizontalLength();
            var center=new Vec3d(pos.x,y+.024,pos.z);
            if(!old.wet && old.pos.y>y && delta.y<-.08 && delta.y>-5 && speed<2) {
                double size=1.35+Math.min(1.35,-delta.y*1.6);
                splash(center,(int)(size*6));
                waves.add(new Wave(center,clock,34,0,size,false));
                waves.add(new Wave(center,clock+5,28,0,size*.76,false));
                emitted=clock;
            } else if(speed>.032 && speed<1.6 && clock-emitted>=(boat?2:4)
                    && (boat || entity instanceof net.minecraft.entity.passive.AnimalEntity || entity instanceof PlayerEntity player && player.isSwimming())) {
                double angle=Math.atan2(-delta.z,-delta.x);
                var stern=center.add(delta.x/speed*(boat?-.54:-.35),0,delta.z/speed*(boat?-.54:-.35));
                waves.add(new Wave(stern,clock,boat?32:22,angle,(boat?1.1:.7)+speed*1.9,true));
                emitted=clock;
            }
        }
        tracks.put(entity,new Track(pos,wet,clock,emitted));
    }

    private static final class Leaf {
        final double phase=random.nextDouble()*6.28, speed=.036+random.nextDouble()*.038;
        final double size=.085+random.nextDouble()*.08;
        final int tint;
        int age,life=168;
        Vec3d prev,pos;

        Leaf(BlockPos p,int color) {
            pos=prev=new Vec3d(p.getX()+random.nextDouble(),p.getY()-.06,p.getZ()+random.nextDouble());
            tint=color;
        }
        boolean step() {
            if(++age>=life) return true;
            prev=pos;
            double swing=phase+age*.13;
            var next=pos.add(.012+.031*Math.sin(swing),-speed*(1+.44*Math.cos(swing*2)),.028*Math.cos(swing*.8));
            if(world.isAir(BlockPos.ofFloored(next))) pos=next;
            else life=Math.min(life,age+9);
            return false;
        }
    }

    private record Batch(Matrix4f matrix,BufferBuilder buffer,Vec3d eye) {
        void vertex(Vec3d p,int rgb,double alpha) {
            buffer.vertex(matrix,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                    .color((rgb&0xffffff)|((int)(255*Math.clamp(alpha,0,1))<<24));
        }
        void leaf(Leaf l,float dt) {
            double time=l.age+dt, a=l.phase+time*.09, tilt=Math.sin(a*1.62);
            var p=l.prev.lerp(l.pos,dt);
            var axis=new Vec3d(Math.cos(a),.6*tilt,Math.sin(a)).multiply(l.size);
            var side=new Vec3d(-Math.sin(a)*Math.cos(tilt),Math.sin(tilt),Math.cos(a)*Math.cos(tilt)).multiply(l.size*.55);
            double opacity=Math.min(1,Math.min(time,l.life-time)/9);
            int sky=world.getLightLevel(BlockPos.ofFloored(p));
            int bright=shade(l.tint,.4+sky*.066);
            for(int sign:new int[]{-1,1}) {
                int color=sign==1?bright:shade(bright,.69);
                Vec3d edge=p.add(side.multiply(sign)).add(0,-.024,0);
                vertex(p.subtract(axis),color,opacity);
                vertex(edge.subtract(axis.multiply(.36)),color,opacity);
                vertex(edge.add(axis.multiply(.22)),color,opacity);
                vertex(p.add(axis),color,opacity);
            }
        }
        int shade(int rgb,double amount) {
            int result=0;
            for(int shift=0;shift<=16;shift+=8)
                result|=Math.min(255,(int)(((rgb>>shift)&255)*amount))<<shift;
            return result;
        }

        void wave(Wave w,float dt) {
            double t=(clock-w.born+dt)/w.life;
            if(t<0 || t>=1) return;
            // Rasterise the crest in a world-aligned 8 x 8 grid per block.
            // Quantise age, not camera position, so pixels stay put while looking around.
            int r=(int)Math.round(8*(.12+w.scale*t*(1.55-.55*t)));
            int cx=(int)Math.floor(8*w.center.x), cz=(int)Math.floor(8*w.center.z);
            double forwardX=Math.cos(w.heading), forwardZ=Math.sin(w.heading);
            boolean foam=w.life==18&&!w.wake;
            int frame=(int)(t*10.8)%8;
            double alpha=foam?Math.sin(t*Math.PI):Math.ceil(6*(1-t))/6.0;
            for(int z=-r;z<=r;z++) for(int x=-r;x<=r;x++) {
                int edge=EffectMath.ring(x,z,r);
                if(edge<0) continue;
                int hash=Math.floorMod(x*37+z*13+w.born,11);
                if(foam && Math.floorMod(hash+frame,8)<2)continue;
                if(edge==2 && (r<5 || hash>1)) continue;
                if(w.wake && !EffectMath.wake(x,z,r,forwardX,forwardZ)) continue;
                int color=foam?0xe5faff:edge==0?(hash<4?0xffffff:0xbcfaff):edge==1?0x399bd9:0x9feafa;
                double opacity=alpha*(edge==0?.93:edge==1?.53:.75);
                double px=(cx+x)*.125, pz=(cz+z)*.125;
                if(!overWater(new Vec3d(px+.0625,w.center.y,pz+.0625))) continue;
                vertex(new Vec3d(px,w.center.y,pz),color,opacity);
                vertex(new Vec3d(px+.125,w.center.y,pz),color,opacity);
                vertex(new Vec3d(px+.125,w.center.y,pz+.125),color,opacity);
                vertex(new Vec3d(px,w.center.y,pz+.125),color,opacity);
            }
        }
        boolean overWater(Vec3d v) {
            return Math.abs(surface(BlockPos.ofFloored(v.x,v.y-.05,v.z))-v.y)<.085;
        }
    }

    private static void render(WorldRenderContext ctx) {
        if(ctx.world()!=world || leaves.isEmpty() && waves.isEmpty()) return;
        var buffer=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_COLOR);
        var batch=new Batch(ctx.matrixStack().peek().getPositionMatrix(),buffer,ctx.camera().getPos());
        float dt=ctx.tickCounter().getTickDelta(false);
        for(var l:leaves) batch.leaf(l,dt);
        for(var w:waves) batch.wave(w,dt);
        var built=buffer.endNullable();
        if(built==null) return;
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(built);
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }
}
