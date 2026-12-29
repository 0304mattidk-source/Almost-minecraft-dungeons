package dk.mattidk.amd;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.BufferUtils;
import static org.lwjgl.opengl.GL32.*;

/** Small camera-relative light volume, independent of the block-fade texture. */
public final class LocalLight {
    private static final int SIZE=24, COUNT=6;
    private static final java.nio.ByteBuffer solids=BufferUtils.createByteBuffer(SIZE*SIZE*SIZE*2);
    private static final BlockPos[] positions=new BlockPos[COUNT];
    private static final float[] power=new float[COUNT], data=new float[COUNT*4];
    private static final boolean[] flame=new boolean[COUNT];
    private static final double[] distances=new double[COUNT];
    private static BlockPos base;
    private static Vec3d offset=Vec3d.ZERO;
    private static int texture, last;
    private static boolean ready;

    public static void update(Camera camera) {
        ready=false;
        if(!Cave.active && !Veil.lighting()) {
            base=null;
            return;
        }
        var c=MinecraftClient.getInstance();
        var center=c.player.getBlockPos();
        if(base==null || AdventureClient.tick-last>=3 || !base.add(12,12,12).isWithinDistance(center,2)) {
            scan(c.world,center);
            last=AdventureClient.tick;
        }
        offset=camera.getPos().subtract(Vec3d.of(base));
        for(int i=0;i<COUNT;i++) {
            if(positions[i]==null) {
                data[i*4+3]=0;
                continue;
            }
            Vec3d relative=positions[i].toCenterPos().subtract(camera.getPos());
            data[i*4]=(float)relative.x;
            data[i*4+1]=(float)relative.y;
            data[i*4+2]=(float)relative.z;
            float t=(AdventureClient.tick+camera.getLastTickDelta())*.05f+positions[i].hashCode()%107;
            float pulse=flame[i]?1+Options.FLICKER.value*.001f*(float)(Math.sin(t*7)+.62*Math.sin(t*16.7)):1;
            data[i*4+3]=power[i]*Options.LAMPS.value*.01f*pulse;
        }
        ready=true;
    }

    private static void scan(ClientWorld world,BlockPos center) {
        base=center.add(-12,-12,-12);
        java.util.Arrays.fill(distances,Double.MAX_VALUE);
        java.util.Arrays.fill(positions,null);
        var pos=new BlockPos.Mutable();
        solids.clear();
        for(int z=0;z<SIZE;z++) for(int y=0;y<SIZE;y++) for(int x=0;x<SIZE;x++) {
            pos.set(base.getX()+x,base.getY()+y,base.getZ()+z);
            var state=world.getBlockState(pos);
            solids.put((byte)(state.isOpaqueFullCube(world,pos)?255:0));
            solids.put((byte)(state.getFluidState().isIn(net.minecraft.registry.tag.FluidTags.WATER)?255:0));
            int brightness=state.getLuminance();
            if(brightness<9 || (state.isOf(Blocks.LAVA) && ((pos.getX()+pos.getZ())&3)!=0)) continue;
            double distance=pos.getSquaredDistance(center);
            if(distance>=distances[COUNT-1]) continue;
            int slot=COUNT-1;
            while(slot>0 && distance<distances[slot-1]) {
                distances[slot]=distances[slot-1];
                positions[slot]=positions[slot-1];
                power[slot]=power[slot-1];flame[slot]=flame[slot-1];
                slot--;
            }
            boolean cold=state.isOf(Blocks.SOUL_LANTERN)||state.isOf(Blocks.SOUL_TORCH)
                ||state.isOf(Blocks.SOUL_WALL_TORCH)||state.isOf(Blocks.SOUL_FIRE)
                ||state.isOf(Blocks.SOUL_CAMPFIRE)||state.isOf(Blocks.SEA_LANTERN);
            flame[slot]=state.getBlock() instanceof net.minecraft.block.TorchBlock || state.isOf(Blocks.LAVA)
                ||state.getBlock() instanceof net.minecraft.block.CampfireBlock || state.isOf(Blocks.FIRE);
            positions[slot]=pos.toImmutable();
            distances[slot]=distance;
            power[slot]=brightness*(cold?-.075f:.067f);
        }
        solids.flip();
        int unit=glGetInteger(GL_ACTIVE_TEXTURE);
        glActiveTexture(GL_TEXTURE6);
        if(texture==0) {
            texture=glGenTextures();
            glBindTexture(GL_TEXTURE_3D,texture);
            glTexParameteri(GL_TEXTURE_3D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
            glTexParameteri(GL_TEXTURE_3D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
            glTexImage3D(GL_TEXTURE_3D,0,GL_RG8,SIZE,SIZE,SIZE,0,GL_RG,GL_UNSIGNED_BYTE,0L);
        }
        glBindTexture(GL_TEXTURE_3D,texture);
        glTexSubImage3D(GL_TEXTURE_3D,0,0,0,0,SIZE,SIZE,SIZE,GL_RG,GL_UNSIGNED_BYTE,solids);
        glActiveTexture(unit);
    }

    public static void bindCave(int program) {
        glUniform1i(glGetUniformLocation(program,"caveGrid"),6);
        glUniform4f(glGetUniformLocation(program,"caveCamera"),(float)offset.x,(float)offset.y,(float)offset.z,
            ready && Cave.active ? 1f:0f);
    }

    public static void bind(int volume,int grid,int lights,int mood) {
        glUniform1i(grid,6);
        glUniform4f(volume,(float)offset.x,(float)offset.y,(float)offset.z,
            ready?Options.SHADOW.value*.01f:-1f);
        glUniform4fv(lights,data);
        glUniform2f(mood,Options.DUSK.value*.01f,Options.HERO.value*.01f);
    }

    public static final String GLSL="""
        uniform sampler3D amdSolids;
        uniform vec4 amdVolume;
        uniform vec4 amdLamps[6];
        uniform vec2 amdMood;
        float obstruction(vec3 start, vec3 ray) {
            float block=0.0;
            for(int i=1;i<=7;i++){
                vec3 pt=(start+ray*(float(i)/8.0))/24.0;
                if(any(lessThan(pt,vec3(.022))) || any(greaterThan(pt,vec3(.978)))) break;
                block=max(block,textureLod(amdSolids,pt,0.0).r);
            }
            return smoothstep(.34,.79,block);
        }
        vec3 illuminate(vec3 color,vec3 n,float sky){
            vec3 cell=amdPosition+amdVolume.xyz;
            vec3 border=abs(cell-vec3(12.0));
            float blend=1.0-smoothstep(8.0,11.0,max(border.x,max(border.y,border.z)));
            if(amdVolume.w<0.0 || blend<=0.0) return color;
            vec3 start=cell+n*.24;
            vec3 lit=color;
            for(int i=0;i<6;i++) {
                vec4 lamp=amdLamps[i];
                if(lamp.w==0.0) break;
                vec3 ray=lamp.xyz-amdPosition;
                float r2=dot(ray,ray);
                if(r2>=25.0) continue;
                float facing=max(0.0,dot(n,ray)*inversesqrt(max(.001,r2)));
                float mask=1.0-smoothstep(9.0,25.0,r2);
                float soft=(.16+facing)*mask/(1.0+.45*r2);
                if(amdVolume.w>0.0 && r2>1.0)
                    soft*=1.0-amdVolume.w*obstruction(start,ray-n*.24);
                vec3 hue=lamp.w<0.0?vec3(.09,.70,1.0):vec3(1.0,.41,.095);
                float glow=soft+.35*(1.0-smoothstep(.04,.44,r2));
                lit+=hue*abs(lamp.w)*glow*(color+.22)*1.45;
            }
            return mix(color,lit,blend);
        }
        """;
}
