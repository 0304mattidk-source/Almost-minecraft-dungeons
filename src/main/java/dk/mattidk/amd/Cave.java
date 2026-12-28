package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import static org.lwjgl.opengl.GL32.*;

/** Mask parts of the scene hidden from the player's eyes even when the camera is inside rock. */
public final class Cave {
    public static boolean active;
    private static float x,y,z;

    public static void update(Camera camera) {
        active=false;
        if(!Veil.enabled()) return;
        var c=MinecraftClient.getInstance();
        var eye=c.player.getCameraPosVec(camera.getLastTickDelta());
        var pos=BlockPos.ofFloored(eye);
        // A client does not always have the no-leaves heightmap. Inspect the
        // actual ceiling, and keep the mask active near a lit cave entrance.
        var column=pos.mutableCopy();
        int solid=0;
        int sky=c.world.getLightLevel(LightType.SKY,pos);
        for(int i=1;i<=24 && solid<2;i++) {
            column.setY(pos.getY()+i);
            if(c.world.getBlockState(column).isOpaqueFullCube(c.world,column)) solid++;
        }
        if(solid==0 || (solid==1 && sky>6) || sky>=14) return;
        var relative=eye.subtract(camera.getPos());
        x=(float)relative.x;
        y=(float)relative.y;
        z=(float)relative.z;
        active=true;
    }

    public static void bind(int program) {
        glUniform3f(glGetUniformLocation(program,"caveEye"),x,y,z);
    }

    public static final String GLSL="""
        uniform sampler3D caveGrid;
        uniform vec4 caveCamera;
        uniform vec3 caveEye;
        float caveVisibility(vec3 hit) {
            if(caveCamera.w<.5) return 1.0;
            vec3 start=caveCamera.xyz+caveEye;
            vec3 ray=hit-caveEye;
            float distanceToHit=length(ray);
            if(distanceToHit<.1) return 1.0;
            vec3 endPoint=start+ray;
            vec3 margin=min(endPoint,vec3(24.0)-endPoint);
            float limit=min(margin.x,min(margin.y,margin.z));
            if(limit<=.01) return 0.0;
            // Traverse each crossed voxel, stopping just short of the visible face.
            vec3 dir=ray/distanceToHit;
            vec3 stride=1.0/max(abs(dir),vec3(.000001));
            ivec3 cell=ivec3(floor(start));
            ivec3 stepDir=ivec3(sign(dir));
            vec3 edge=mix(fract(start),1.0-fract(start),step(vec3(0),dir))*stride;
            for(int i=0;i<48;i++){
                float next=min(edge.x,min(edge.y,edge.z));
                if(next>=distanceToHit-.025) break;
                ivec3 crossAxis=ivec3(lessThanEqual(edge,vec3(next)));
                cell+=crossAxis*stepDir;
                edge+=vec3(crossAxis)*stride;
                if(texelFetch(caveGrid,cell,0).r>.5) return 0.0;
            }
            return smoothstep(0.0,1.8,limit);
        }
        """;
}
