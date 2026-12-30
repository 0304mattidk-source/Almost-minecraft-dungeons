package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import static org.lwjgl.opengl.GL20.*;
import static dk.mattidk.amd.Options.*;

final class WeatherLight {
    private static final Identifier STILL=Identifier.ofVanilla("block/water_still"), MOVING=Identifier.ofVanilla("block/water_flow");

    static void bind(int id){
        var c=MinecraftClient.getInstance();
        if(c.world==null)return;
        var camera=c.gameRenderer.getCamera();
        var pos=camera.getPos();
        float t=(AdventureClient.tick+camera.getLastTickDelta())*.05f;
        glUniform4f(glGetUniformLocation(id,"season"),t,WIND.value*.01f,CLOUDS.value*.01f,GROUND.value*.01f);
        glUniform2f(glGetUniformLocation(id,"anchor"),(float)(pos.x%1024),(float)(pos.z%1024));
        int a=glGetUniformLocation(id,"stillUV");
        if(a!=-1){
            var atlas=c.getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
            var u=atlas.apply(STILL); var v=atlas.apply(MOVING);
            glUniform4f(a,u.getMinU(),u.getMinV(),u.getMaxU(),u.getMaxV());
            glUniform4f(glGetUniformLocation(id,"flowUV"),v.getMinU(),v.getMinV(),v.getMaxU(),v.getMaxV());
        }
        long ticks=c.world.getTimeOfDay();
        float cycle=c.world.getDimension().hasSkyLight()&&!c.world.getDimension().hasCeiling()?CYCLE.value*.01f:0;
        glUniform4f(glGetUniformLocation(id,"sunTint"),Daylight.channel(ticks,false,16),
                Daylight.channel(ticks,false,8),Daylight.channel(ticks,false,0),cycle);
        glUniform4f(glGetUniformLocation(id,"skyTint"),Daylight.channel(ticks,true,16),
                Daylight.channel(ticks,true,8),Daylight.channel(ticks,true,0),Ambience.fog());
        glUniform3f(glGetUniformLocation(id,"pond"),DEPTH.value*.01f,Ambience.deep,REFLECT.value*.01f);
        glUniform1f(glGetUniformLocation(id,"patches"),c.world.getDimension().hasSkyLight()&&!c.world.getDimension().hasCeiling()?PATCHES.value*.01f*Ambience.fog():0);
        glUniform1f(glGetUniformLocation(id,"eyeHeight"),c.player==null?0:(float)(pos.y-c.player.getY()));
        float active=Veil.lighting()?.01f:0;
        glUniform4f(glGetUniformLocation(id,"waterStyle"),CLEAR.value*active,FLOW.value*active,CAUSTICS.value*active,FOAM.on()?1:0);
        glUniform1f(glGetUniformLocation(id,"waterRange"),8+DETAIL.value*6);
    }

    static final String VERTEX="""
        uniform sampler3D amdSolids;
        uniform vec4 amdVolume;
        uniform vec4 stillUV, flowUV, waterStyle, season;
        uniform vec2 anchor;
        uniform float waterRange;
        out float lake;
        bool insideSprite(vec2 p,vec4 rect){
            return all(greaterThanEqual(p,rect.xy)) && all(lessThanEqual(p,rect.zw));
        }
        """;
    static final String WAVES="""
        if(lake>.5 && waterStyle.y>0.0){
            // A corner belongs to four columns. Pin it if even one is dry,
            // covered by a plant or outside the local volume.
            vec3 corner=pos+amdVolume.xyz;
            ivec3 cell=ivec3(floor(corner+vec3(.01,-.12,.01)));
            bool openWater=amdVolume.w>=0.0 && all(greaterThan(cell,ivec3(0))) && all(lessThan(cell,ivec3(23)));
            for(int i=0;i<4 && openWater;i++){
                ivec3 p=cell-ivec3(i&1,0,i>>1);
                openWater=texelFetch(amdSolids,p,0).g>.95;
            }
            float border=max(abs(corner.x-12.0),abs(corner.z-12.0));
            float freeWave=openWater?1.0-smoothstep(8.0,11.0,border):0.0;
            vec2 q=(anchor+pos.xz)*.006135923;
            float wave=sin(q.x*173.0+q.y*115.0+season.x*1.65)+sin(q.y*318.0-q.x*86.0-season.x*2.35);
            pos.y+=freeWave*(wave-2.0)*.018*waterStyle.y*(1.0-smoothstep(waterRange*.48,waterRange,length(pos)));
        }
        """;
    static final String FRAGMENT="""
        in float lake;
        uniform vec4 waterStyle,skyTint;
        uniform vec3 pond;
        uniform vec2 anchor;
        uniform float waterRange;
        vec3 atmosphere(vec3 color,vec3 n){
            vec2 q=(anchor+amdPosition.xz)*.006135923;
            float t=season.x;
            color*=mix(vec3(1),skyTint.rgb*1.07,.32*sunTint.w*amdSky);
            float wind=t*season.y;
            float shade=sin(q.x*33.0+wind*.22+sin(q.y*25.0))+.66*sin(q.y*51.0+q.x*18.0+wind*.17)+.25*sin(q.x*84.0-q.y*88.0+wind*.3);
            float day=sunDir.z*amdSky;
            color*=1.0-.26*season.z*day*smoothstep(-.4,.85,shade);
            float low=1.0-smoothstep(-.75,2.4,amdPosition.y-amdFocus.y);
            float bank=sin(q.x*85.0+t*.26)+sin(q.y*67.0-q.x*47.0-t*.17);
            bank+=.44*sin(q.y*201.0+wind*.156+sin(q.x*141.0-wind*.564));
            vec3 mist=mix(vec3(.51,.54,.75),vec3(.86,.88,.92),1.0-low);
            color=mix(color,mist,season.w*.22*skyTint.w*low*smoothstep(3.0,13.0,length(amdPosition))*smoothstep(-.5,1.3,bank)*amdSky);
            vec3 cell=amdPosition+amdVolume.xyz;
            vec3 edge=abs(cell-12.0);
            float nearGrid=1.0-smoothstep(8.0,11.0,max(edge.x,max(edge.y,edge.z)));
            float lod=1.0-smoothstep(waterRange*.46,waterRange,length(amdPosition));
            vec2 px=floor((anchor+amdPosition.xz)*8.0)*.0007669904;
            if(lake>.5){
                fragColor.a*=1.0-waterStyle.x;
                if(lod>0.0 && n.y>.65 && nearGrid>0.0){
                    // Read successive water cells under the surface. Stop at the first floor.
                    float depthWeight=0.0;
                    for(int i=1;i<=5;i++){
                        vec3 sampleAt=cell-vec3(0,float(i)+.39,0);
                        if(sampleAt.y<.5 || textureLod(amdSolids,sampleAt/24.0,0.0).g<.45)break;
                        depthWeight+=.2;
                    }
                    vec3 shallow=mix(vec3(.102,.494,.616),vec3(.612,.945,.894),pond.y);
                    vec3 deep=mix(vec3(0,.212,.31),vec3(.157,.259,.263),pond.y);
                    float ambient=clamp(dot(color,vec3(.3,.55,.15))*2.2,.06,1.0);
                    color=mix(color,mix(shallow,deep,depthWeight)*ambient,nearGrid*lod*pond.x);
                    float grazing=pow(1.0-clamp(dot(normalize(-amdPosition),n),0.,1.),3.);
                    color=mix(color,skyTint.rgb,grazing*.25*day*pond.z*nearGrid*lod);
                    float openWater=smoothstep(.87,.99,textureLod(amdSolids,(cell-vec3(0,.39,0))/24.0,0.0).g);
                    float wt=t*mix(1.0,.1,pond.y);
                    float ripple=sin(px.x*415.0+px.y*584.0+wt*1.74)+sin(px.y*1064.0-wt*2.25+sin(px.x*756.0));
                    color+=vec3(.18,.37,.45)*waterStyle.y*lod*nearGrid*openWater*smoothstep(1.79,2.0,ripple)*(.25+.75*day);
                }
            }else if(nearGrid>0.0 && day>.02 && waterStyle.z>0.0){
                float wet=textureLod(amdSolids,(cell+n*.49)/24.0,0.0).g;
                if(wet>.12){
                    float a=sin(px.x*592.0+t+sin(px.y*347.0-t*.78));
                    float b=sin(px.y*716.0-t*1.33+sin(px.x*469.0+t*.9));
                    float lines=1.0-smoothstep(.08,.38,abs(a+b));
                    color+=vec3(.19,.31,.38)*mix(1.,.04,pond.y)*lines*nearGrid*wet*waterStyle.z*day*lod;
                }
            }
            return color;
        }
        """;
}
