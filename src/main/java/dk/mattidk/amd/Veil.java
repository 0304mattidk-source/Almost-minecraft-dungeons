package dk.mattidk.amd;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.BufferUtils;
import static org.lwjgl.opengl.GL33.*;

public final class Veil {
    public static final boolean VANILLA = !FabricLoader.getInstance().isModLoaded("sodium")
        && !FabricLoader.getInstance().isModLoaded("iris");
    public static boolean supported, overlay, visible;
    private static long last;
    private static int texture;
    private static final int SIZE=32;
    private static final java.nio.ByteBuffer grid=BufferUtils.createByteBuffer(SIZE*SIZE*SIZE);
    private static final java.util.Map<BlockPos,FadeMath.Transition> fades=new java.util.HashMap<>();
    private static Vec3d origin=Vec3d.ZERO, focus=Vec3d.ZERO;
    private static BlockPos base=BlockPos.ORIGIN;

    public static boolean shaders() {
        var c=MinecraftClient.getInstance();
        return VANILLA && Options.SHADERS.on() && c.world!=null && c.player!=null;
    }

    public static boolean lighting() {
        return shaders() && Options.LIGHT.value>0;
    }

    public static boolean enabled() {
        return shaders() && supported && !Finish.failed && Options.FADE.on() && AdventureClient.active();
    }

    public static boolean pass(BlockPos pos) {
        var fade=fades.get(pos);
        return visible && fade!=null && fade.value>.45f;
    }

    public static void update(Camera camera) {
        Sun.update(camera);
        LocalLight.update(camera);
        long now=System.nanoTime();
        float seconds=Math.min(.09f,(now-last)*1e-9f);
        last=now;
        visible=false;
        if (lighting()) {
            var player=MinecraftClient.getInstance().player;
            focus=player.getLerpedPos(camera.getLastTickDelta()).subtract(camera.getPos());
        }
        if (!enabled()) {
            fades.clear();
            return;
        }
        var c=MinecraftClient.getInstance();
        var eye=c.player.getCameraPosVec(camera.getLastTickDelta());
        origin=camera.getPos();
        var axis=eye.subtract(origin).normalize();
        double distance=origin.distanceTo(eye);
        base=BlockPos.ofFloored(origin.lerp(eye,.5)).add(-16,-16,-16);
        // Keep individual fade history in world coordinates when the camera moves.

        int pad=Options.WIDTH.value+(Options.SPHERE.on()?2:1);
        for(var cursor:BlockPos.iterate(BlockPos.ofFloored(origin).add(-pad,-pad,-pad),
                BlockPos.ofFloored(eye).add(pad,pad,pad))) {
            // A path or slab can put the feet inside the ground block.
            if (cursor.getY()+.5<=c.player.getY()+.001) continue;
            var relative=cursor.toCenterPos().subtract(origin);
            double z=relative.dotProduct(axis);
            if(z<-.8 || z>distance-.05) continue;
            double radius=1.1+Options.WIDTH.value*z/Math.max(1,distance);
            double lateral=Math.sqrt(Math.max(0,relative.lengthSquared()-z*z));
            float target=FadeMath.position(lateral,radius);
            if(Options.SPHERE.on())target=Math.max(target,FadeMath.sphere(lateral,distance-z,distance,Options.WIDTH.value));
            if(target<=0)continue;
            var state=c.world.getBlockState(cursor);
            if(!CameraSpace.soft(c.world,cursor,state))continue;
            fades.computeIfAbsent(cursor.toImmutable(),key->new FadeMath.Transition()).target=target;
        }
        fades.values().removeIf(fade->{
            fade.advance(seconds,Options.FADE_MS.value,Options.OPACITY.value);
            return fade.value<=0;
        });
        if(fades.isEmpty()) return;
        org.lwjgl.system.MemoryUtil.memSet(grid,0);
        for(var entry:fades.entrySet()) {
            if(!CameraSpace.soft(c.world,entry.getKey(),c.world.getBlockState(entry.getKey())))continue;
            var p=entry.getKey().subtract(base);
            int x=p.getX(), y=p.getY(), z=p.getZ();
            if((x|y|z)<0 || (x|y|z)>=SIZE) continue;
            grid.put(x+SIZE*(y+SIZE*z),(byte)Math.round(entry.getValue().value*255));
        }
        try (var upload=new PixelUpload()) {
            glActiveTexture(GL_TEXTURE7);
            if(texture==0) {
                texture=glGenTextures();
                glBindTexture(GL_TEXTURE_3D,texture);
                glTexParameteri(GL_TEXTURE_3D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
                glTexParameteri(GL_TEXTURE_3D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
                glTexImage3D(GL_TEXTURE_3D,0,GL_R8,SIZE,SIZE,SIZE,0,GL_RED,GL_UNSIGNED_BYTE,0L);
            }
            glBindTexture(GL_TEXTURE_3D,texture);
            glTexSubImage3D(GL_TEXTURE_3D,0,0,0,0,SIZE,SIZE,SIZE,GL_RED,GL_UNSIGNED_BYTE,grid);
        }
        visible=true;
    }

    public static void bind(int loc,int sampler,int light,int center,boolean transparent) {
        glUniform1i(sampler,7);
        glUniform4f(loc,(float)(origin.x-base.getX()),(float)(origin.y-base.getY()),
            (float)(origin.z-base.getZ()),visible?(overlay?2:transparent?3:1):0);
        glUniform3f(center,(float)focus.x,(float)focus.y,(float)focus.z);
        glUniform3f(light,lighting()?Options.LIGHT.value*.01f:0,
            Options.HAZE.value*.01f,Options.SHADE.value*.01f);
        if(overlay) {
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
        }
    }

    public static boolean terrain(String name) {
        return name.equals("rendertype_solid") || name.equals("rendertype_cutout")
            || name.equals("rendertype_cutout_mipped") || name.equals("rendertype_translucent");
    }

    public static final String WAVES=WeatherLight.WAVES;
    public static final String VERTEX=WeatherLight.VERTEX+"""
        uniform vec4 amdVeil;
        out vec3 amdPosition;
        out float amdTorch;
        out float amdSky;
        void main() {
            if (amdVeil.w == 2.0 && any(greaterThan(abs(ChunkOffset + amdVeil.xyz - vec3(8.0)), vec3(25.0)))) {
                gl_Position = vec4(2.0,2.0,2.0,1.0);
                return;
            }
            lake=(insideSprite(UV0,stillUV)||insideSprite(UV0,flowUV))?1.0:0.0;
            amdPosition = Position + ChunkOffset;
            amdSky = clamp(float(UV2.y)/240.0,0.0,1.0);
            amdTorch = float(UV2.x) / 240.0;
        """;

    public static final String FRAGMENT="""
        in vec3 amdPosition;
        in float amdTorch;
        in float amdSky;
        uniform vec4 amdVeil;
        uniform vec3 amdLight;
        uniform vec3 amdFocus;
        uniform sampler3D amdGrid;
        """+ Sun.SURFACE + LocalLight.GLSL + WeatherLight.FRAGMENT +"""
        void amdSurface() {
        """;

    public static final String FINISH="""

        void main() {
            vec3 normal = normalize(cross(dFdx(amdPosition), dFdy(amdPosition)));
            float fade = 0.0;
            if (amdVeil.w > 0.0) {
                ivec3 cell = ivec3(floor(amdPosition + amdVeil.xyz - normal * 0.002));
                if (all(greaterThanEqual(cell, ivec3(0))) && all(lessThan(cell, ivec3(32))))
                    fade = texelFetch(amdGrid, cell, 0).r;
                if (amdVeil.w == 1.0 && fade > 0.0) discard;
                if (amdVeil.w == 2.0 && fade == 0.0) discard;
            }
            amdSurface();
            fragColor.a *= 1.0 - fade;
            if (amdLight.x > 0.0) {
                vec3 rgb = fragColor.rgb;
                float lum = dot(rgb, vec3(0.2126,0.7152,0.0722));
                float sun = max(dot(normal.xy,sunDir.xy),0.0)*sunDir.z*sunDir.w;
                float warm = max(sun*smoothstep(0.08,0.58,lum),amdTorch*amdTorch);
                vec3 tint = mix(vec3(0.72,0.87,1.14),vec3(1.19,1.09,0.92),warm);
                vec3 grade = mix(vec3(lum),rgb,1.14)*tint;
                grade += vec3(0.012,0.024,0.064)*(1.0-lum)*(1.0-.75*sunDir.z*amdSky);
                grade += vec3(0.45,0.17,0.028)*pow(amdTorch,5.0)*(lum+.18);
                float rangeToHero = distance(amdPosition,amdFocus);
                float outdoor=smoothstep(.42,.97,amdSky)*sunDir.z;
                float pool=smoothstep(.88,1.0,normal.y)*amdMood.y*(1.0-.96*outdoor)/(1.0+.18*rangeToHero*rangeToHero);
                float dusk=amdMood.x*(1.0-.90*outdoor)*(1.0-pool)*(1.0-.76*amdTorch);
                grade=mix(grade,grade*vec3(.52,.75,1.14)+vec3(.009,.021,.065),dusk);
                grade *= mix(vec3(0.78,0.84,0.99),vec3(1.30,1.19,1.04),pool);
                grade += vec3(0.054,0.031,0.009)*pool;
                grade=sunlight(grade,normal,amdPosition,amdSky,amdTorch);
                grade=atmosphere(illuminate(grade,normal,amdSky),normal);
                float hazeBand=1.0-smoothstep(-1.0,4.0,amdPosition.y-amdFocus.y);
                float mist = (smoothstep(8.0,56.0,length(amdPosition))+
                    .13*hazeBand*smoothstep(6.0,32.0,rangeToHero))*amdLight.y*.70;
                grade = mix(grade,vec3(0.29,0.43,0.63),mist);
                grade *= 1.0 - amdLight.z*(1.0-sun)*0.46;
                // Preserve the vanilla fog colour at the render horizon.
                float terrainWeight=1.0-smoothstep(min(FogStart,FogEnd*.64),FogEnd,vertexDistance);
                fragColor.rgb = mix(rgb,clamp(grade,0.0,1.0),amdLight.x*terrainWeight);
            }
        }
        """;
}
