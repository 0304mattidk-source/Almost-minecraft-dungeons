package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import static org.lwjgl.opengl.GL32.*;

public final class Sun {
    private static final SunMap map=new SunMap();
    private static final Matrix4f inverse=new Matrix4f();
    private static BlockPos base;
    private static Vec3d offset=Vec3d.ZERO;
    private static int texture,last;
    private static float strength,phaseX,phaseZ;
    private static boolean lit;

    public static void view(Matrix4f view,Matrix4f projection) {
        if(lit) inverse.set(projection).mul(view).invert();
    }

    public static void update(Camera camera) {
        var c=MinecraftClient.getInstance();
        lit=false;
        if(!Veil.VANILLA || !AdventureClient.active() || Options.LIGHT.value==0
                || !c.world.getDimension().hasSkyLight() || c.world.getDimension().hasCeiling()) {
            base=null;
            return;
        }
        float delta=camera.getLastTickDelta();
        float angle=c.world.getSkyAngleRadians(delta);
        float elevation=(float)Math.cos(angle);
        strength=Math.clamp((elevation-.025f)*4f,0f,1f)*(1-.9f*c.world.getRainGradient(delta));
        if(strength<=0) { base=null; return; }
        var center=c.player.getBlockPos();
        if(base==null || !base.isWithinDistance(center,2) || AdventureClient.tick-last>=3
                || Math.abs(map.y-elevation)>.02f) {
            last=AdventureClient.tick;
            map.start(angle);
            // Retain the position of leaf gaps when the local map is recentered.
            if(base!=null) {
                phaseX+=(center.getX()-base.getX())*map.y-(center.getY()-base.getY())*map.x;
                phaseZ+=center.getZ()-base.getZ();
                if(Math.abs(phaseX)>8192 || Math.abs(phaseZ)>8192) phaseX=phaseZ=0;
            } else phaseX=phaseZ=0;
            base=center;
            var pos=new BlockPos.Mutable();
            for(int z=-16;z<16;z++) for(int y=-7;y<18;y++) for(int x=-16;x<16;x++) {
                pos.set(base.getX()+x,base.getY()+y,base.getZ()+z);
                var state=c.world.getBlockState(pos);
                if(state.isAir()) continue;
                boolean leaves=state.isIn(BlockTags.LEAVES);
                if(leaves || state.isOpaqueFullCube(c.world,pos)) map.caster(x,y,z,leaves);
            }
            int unit=glGetInteger(GL_ACTIVE_TEXTURE);
            glActiveTexture(GL_TEXTURE5);
            if(texture==0) {
                texture=glGenTextures();
                glBindTexture(GL_TEXTURE_2D_ARRAY,texture);
                glTexParameteri(GL_TEXTURE_2D_ARRAY,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
                glTexParameteri(GL_TEXTURE_2D_ARRAY,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
                glTexImage3D(GL_TEXTURE_2D_ARRAY,0,GL_RG32F,SunMap.WIDTH,32,1,0,GL_RG,GL_FLOAT,0L);
            }
            glBindTexture(GL_TEXTURE_2D_ARRAY,texture);
            glTexSubImage3D(GL_TEXTURE_2D_ARRAY,0,0,0,0,SunMap.WIDTH,32,1,GL_RG,GL_FLOAT,map.depths);
            glActiveTexture(unit);
        }
        offset=camera.getPos().subtract(Vec3d.of(base));
        lit=true;
    }

    public static void bind(int id,boolean fog) {
        glUniform1i(glGetUniformLocation(id,"sunDepth"),5);
        glUniform4f(glGetUniformLocation(id,"sunDir"),map.x,map.y,lit?strength:0,Options.SUN.value*.01f);
        glUniform3f(glGetUniformLocation(id,"sunOrigin"),(float)offset.x,(float)offset.y,(float)offset.z);
        glUniform2f(glGetUniformLocation(id,"leafShift"),phaseX,phaseZ);
        glUniform4f(glGetUniformLocation(id,"sunEffects"),Options.DAPPLE.value*.01f,Options.SOFT.value*.01f,
                Options.RAYS.value*.01f,Options.FOG.value*.01f);
        glUniform1i(glGetUniformLocation(id,"sunQuality"),Options.QUALITY.value);
        if(fog) glUniformMatrix4fv(glGetUniformLocation(id,"sunInverse"),false,inverse.get(new float[16]));
    }

    public static final String COMMON="""
        uniform sampler2DArray sunDepth;
        uniform vec2 leafShift;
        uniform vec4 sunDir;
        uniform vec3 sunOrigin;
        uniform vec4 sunEffects;
        uniform int sunQuality;

        float sunNoise(vec2 p) {
            vec3 q=fract(p.xyx*vec3(.1031,.1030,.0973));
            q+=dot(q,q.yzx+33.33);
            return fract((q.x+q.y)*q.z);
        }
        float sunLeaf(vec2 p) {
            vec2 grid=floor(p), t=fract(p);
            t=t*t*(3.0-2.0*t);
            return mix(mix(sunNoise(grid),sunNoise(grid+vec2(1,0)),t.x),
                       mix(sunNoise(grid+vec2(0,1)),sunNoise(grid+1.0),t.x),t.y);
        }
        vec2 sunUV(vec3 p) { return vec2(dot(p.xy,vec2(sunDir.y,-sunDir.x)),p.z); }
        float sunBounds(vec3 p) {
            return 1.0-smoothstep(11.0,15.0,max(max(abs(p.x),abs(p.z)),abs(sunUV(p).x)));
        }
        float sunSample(vec2 coord,float d) {
            vec2 z=texture(sunDepth,vec3(clamp(coord/32.0+.5,.001,.999),0)).rg;
            if(z.r>d+.035) return 0.0;
            if(z.g<=d+.035) return 1.0;
            // Small irregular gaps within a leaf block, shared by shafts and ground light.
            coord+=leafShift;
            float mask=sunLeaf(coord*3.0)*.7+sunLeaf(coord*7.0)*.3;
            return mix(.29,.035+.965*smoothstep(.43,.64,mask),sunEffects.x);
        }
        """;
    public static final String SURFACE=COMMON+"""
        vec3 sunlight(vec3 rgb,vec3 n,vec3 relative,float sky,float torch) {
            if(sunDir.z<=0.0 || sunDir.w<=0.0) return rgb;
            vec3 p=relative+sunOrigin+n*.043;
            float weight=sunBounds(p)*sunDir.z*sunDir.w*smoothstep(.08,.72,sky);
            if(weight<.001) return rgb;
            vec2 st=sunUV(p);
            float d=dot(p.xy,sunDir.xy);
            float light=sunSample(st,d);
            if(sunEffects.y>0.0) {
                float radius=.24*sunEffects.y;
                int count=sunQuality*3;
                vec2 tap=vec2(1,0);
                for(int i=0;i<count;i++){
                    tap=mat2(-.737,.676,-.676,-.737)*tap;
                    light+=sunSample(st+tap*radius*sqrt((float(i)+.5)/float(count)),d);
                }
                light/=float(count+1);
            }
            float face=max(0.0,dot(n.xy,sunDir.xy));
            vec3 cold=rgb*vec3(.48,.62,.81)+vec3(.013,.026,.057);
            vec3 gold=mix(vec3(1.0,.53,.20),vec3(1.0,.91,.65),sunDir.y);
            vec3 bright=rgb+gold*(rgb+.10)*(.52*face+.08);
            return mix(rgb,mix(cold,bright,light),weight*(1.0-.65*torch));
        }
        """;
    public static final String AIR=COMMON+"""
        uniform mat4 sunInverse;
        float shafts(vec2 coord,float depthValue) {
            if(sunDir.z<=0.0 || sunEffects.z<=0.0) return 0.0;
            vec4 endpoint=sunInverse*vec4(coord*2.0-1.0,depthValue*2.0-1.0,1.0);
            vec3 ray=endpoint.xyz/max(.00001,endpoint.w);
            float reach=min(length(ray),20.0);
            vec3 dir=normalize(ray);
            int count=8+sunQuality*8;
            float stepSize=reach/float(count);
            float jitter=sunNoise(gl_FragCoord.xy);
            float sum=0.0;
            for(int i=0;i<count;i++){
                float dist=(float(i)+jitter)*stepSize;
                vec3 p=sunOrigin+dir*dist;
                float gain=sunBounds(p)*smoothstep(.2,2.0,dist);
                if(gain>0.0) {
                    float density=exp(-.10*max(0.0,p.y-1.0)-.022*dist);
                    float visible=sunSample(sunUV(p),dot(p.xy,sunDir.xy));
                    sum+=gain*density*visible*visible;
                }
            }
            float phase=.75+.65*max(dot(dir.xy,sunDir.xy),0.0);
            return min(1.0,sum*stepSize*.131*phase*sunDir.z*sunEffects.z);
        }
        """;
}
