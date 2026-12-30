package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import static org.lwjgl.opengl.GL32.*;

/** World-only post processing. The HUD is drawn after the colour buffer is restored. */
public final class Finish {
    private static int vao, glow, resolve, width, height, output, highlights, scene, depth;
    static boolean failed;
    private static final String VERT = """
        #version 150
        out vec2 uv;
        void main(){
            uv=vec2((gl_VertexID<<1)&2,gl_VertexID&2);
            gl_Position=vec4(uv*2.0-1.0,0.0,1.0);
        }
        """;
    private static final String HEADER = """
        #version 150
        in vec2 uv;
        out vec4 result;
        uniform sampler2D scene;
        uniform sampler2D depth;
        uniform sampler2D highlights;
        uniform vec4 settings;
        """;
    private static final String GLOW = HEADER+Sun.AIR+"""
        uniform vec4 glowSources[6];
        // Bright skin, armour and the sky are not light sources.
        float sourceMask(float z){
            if(z>=.99999)return 0.0;
            vec4 endpoint=sunInverse*vec4(uv*2.0-1.0,z*2.0-1.0,1.0);
            vec3 p=endpoint.xyz/max(.00001,endpoint.w);
            float mask=0.0;
            for(int i=0;i<6;i++){
                if(glowSources[i].w==0.0)break;
                vec3 ray=p-glowSources[i].xyz;
                mask=max(mask,1.0-smoothstep(.22,1.1,dot(ray,ray)));
            }
            return mask;
        }
        void main(){
            vec3 c=vec3(0);
            vec2 pixel=1.0/vec2(textureSize(scene,0));
            for(int i=0;i<4;i++){
                vec2 at=uv+(vec2(i&1,i>>1)-0.5)*pixel;
                vec3 rgb=texture(scene,at).rgb;
                float peak=max(rgb.r,max(rgb.g,rgb.b));
                float amount=smoothstep(.55,1.0,peak);
                c+=rgb*rgb*amount;
            }
            result=vec4(c*.25*sourceMask(texture(depth,uv).r),shafts(uv,texture(depth,uv).r));
        }
        """;
    private static final String RESOLVE = HEADER+"""
        uniform vec3 areaTint;
        uniform vec4 sunTint,season;
        uniform vec2 anchor;
        uniform float patches,eyeHeight;
        uniform vec4 sunEffects;
        uniform vec4 sunDir;
        uniform vec3 sunOrigin;
        uniform mat4 sunInverse;
        float distanceAt(vec2 st){
            return .05/max(.0001,1.0-texture(depth,st).r);
        }
        // Opposing samples cancel the slope of a flat surface.
        float contact(float z,vec2 pixel){
            if(z>42.0 || settings.y==0.0) return 0.0;
            float occ=0.0;
            vec2 dir=vec2(.924,.383);
            for(int i=0;i<8;i++){
                float r=.065+.067*float(i);
                vec2 offset=dir*pixel*r/(1.4*pixel.y*z);
                float a=z-distanceAt(uv+offset);
                float b=z-distanceAt(uv-offset);
                float curve=max(0.0,atan(a/r)+atan(b/r)-.12);
                float edge=1.0-smoothstep(.6,2.4,max(abs(a),abs(b)));
                occ+=min(1.0,curve)*edge;
                dir=mat2(.38268,.92388,-.92388,.38268)*dir;
            }
            return occ*.125*(1.0-smoothstep(18.0,42.0,z));
        }
        vec3 halo(float level){
            vec2 d=exp2(level)/vec2(textureSize(highlights,0))*.55;
            return (textureLod(highlights,uv+d,level).rgb+
                    textureLod(highlights,uv-d,level).rgb+
                    textureLod(highlights,uv+vec2(d.x,-d.y),level).rgb+
                    textureLod(highlights,uv+vec2(-d.x,d.y),level).rgb)*.25;
        }
        void main(){
            vec2 pixel=1.0/vec2(textureSize(scene,0));
            vec3 src=texture(scene,uv).rgb;
            float z=distanceAt(uv);
            vec3 c=src*(1.0-contact(z,pixel)*settings.y*.85);
            vec3 bloom=halo(1.5)*.44+halo(3.0)*.64+halo(4.5)*.87;
            c+=settings.x*max(vec3(0),bloom)*1.25*(1.0-c)*vec3(.69,.55,.44);
            float beam=texelFetch(highlights,clamp(ivec2(uv*vec2(textureSize(highlights,0))),ivec2(0),textureSize(highlights,0)-1),0).a;
            // Integrate exponential height fog between camera and visible surface.
            vec4 endpoint=sunInverse*vec4(uv*2.0-1.0,texture(depth,uv).r*2.0-1.0,1.0);
            vec3 path=endpoint.xyz/max(.00001,endpoint.w);
            float reach=min(length(path),46.0);
            float dy=clamp(path.y*reach/max(length(path),.001)*.105,-3.,3.);
            float mean=abs(dy)<.001?1.0:(1.0-exp(-dy))/dy;
            float density=clamp(exp(-.105*(sunOrigin.y-1.0))*mean,.1,1.55);
            float fog=1.0-exp(-reach*density*.0065*sunEffects.w*sunDir.z);
            vec3 haze=mix(vec3(.29,.41,.62),vec3(.62,.72,.83),sunDir.y*.65);
            c=mix(c,haze,fog);
            // Integrate moving banks along a short ray clipped to the first surface.
            if(patches>0.0 && reach>3.0){
                float bank=0.0;
                vec3 dir=path/max(.001,length(path));
                float span=min(22.,reach);
                for(int i=0;i<5;i++){
                    float d=span*(float(i)+.5)*.2;
                    vec2 q=(anchor+dir.xz*d)*.006135923;
                    float h=dir.y*d+eyeHeight;
                    float field=sin(q.x*114.+season.x*.10)+sin(q.y*88.-season.x*.16);
                    bank+=smoothstep(.72,1.95,field)*exp(-.48*abs(h-.6))*smoothstep(2.,6.,d);
                }
                c=mix(c,haze,clamp(bank*span*.0035*patches,0.,.16));
            }
            vec3 sunlight=mix(vec3(1,.59,.22),vec3(1,.93,.72),sunDir.y);
            c+=mix(sunlight,sunTint.rgb,sunTint.w*.65)*beam*(.43+.4*sunEffects.w)*(1.0-c);
            vec2 q=uv*2.0-1.0;
            float corners=smoothstep(.32,1.85,dot(q,q));
            c*=1.0-settings.z*corners*vec3(.64,.53,.34);
            c*=mix(areaTint,vec3(1),smoothstep(.72,1.0,max(c.r,max(c.g,c.b))));
            vec3 film=c*c*(3.0-2.0*c);
            c=mix(c,film,.29)+vec3(.009,.014,.028)*(1.0-c);
            result=vec4(mix(src,c,settings.w),1);
        }
        """;

    private static int shader(int type,String source) {
        int id=glCreateShader(type);
        glShaderSource(id,source);
        glCompileShader(id);
        if(glGetShaderi(id,GL_COMPILE_STATUS)==0) throw new IllegalStateException(glGetShaderInfoLog(id));
        return id;
    }

    private static int program(String frag) {
        int id=glCreateProgram(), v=shader(GL_VERTEX_SHADER,VERT), f=shader(GL_FRAGMENT_SHADER,frag);
        glAttachShader(id,v);
        glAttachShader(id,f);
        glLinkProgram(id);
        glDeleteShader(v);
        glDeleteShader(f);
        if(glGetProgrami(id,GL_LINK_STATUS)==0) throw new IllegalStateException(glGetProgramInfoLog(id));
        glUseProgram(id);
        glUniform1i(glGetUniformLocation(id,"scene"),0);
        glUniform1i(glGetUniformLocation(id,"depth"),1);
        glUniform1i(glGetUniformLocation(id,"highlights"),2);
        return id;
    }

    private static int texture(int w,int h,boolean depthBuffer,boolean blur) {
        int id=glGenTextures();
        glBindTexture(GL_TEXTURE_2D,id);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,blur?GL_LINEAR_MIPMAP_LINEAR:GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,blur?GL_LINEAR:GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
        glTexImage2D(GL_TEXTURE_2D,0,depthBuffer?GL_DEPTH_COMPONENT24:GL_RGBA8,w,h,0,
            depthBuffer?GL_DEPTH_COMPONENT:GL_RGBA,GL_UNSIGNED_BYTE,0L);
        return id;
    }

    public static void draw() {
        if(failed || !Veil.lighting()) return;
        var target=MinecraftClient.getInstance().getFramebuffer();
        int w=target.textureWidth,h=target.textureHeight;
        if(w<4 || h<4 || !target.useDepthAttachment) return;
        int previous=glGetInteger(GL_CURRENT_PROGRAM), array=glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int unit=glGetInteger(GL_ACTIVE_TEXTURE);
        boolean blend=glIsEnabled(GL_BLEND), test=glIsEnabled(GL_DEPTH_TEST);
        int[] old=new int[3];
        for(int i=0;i<3;i++){
            glActiveTexture(GL_TEXTURE0+i);
            old[i]=glGetInteger(GL_TEXTURE_BINDING_2D);
        }
        try {
            if(vao==0) {
                vao=glGenVertexArrays();
                output=glGenFramebuffers();
                glow=program(GLOW);
                resolve=program(RESOLVE);
            }
            if(width!=w || height!=h) {
                glDeleteTextures(scene);
                glDeleteTextures(depth);
                glDeleteTextures(highlights);
                try (var upload=new PixelUpload()) {
                    scene=texture(w,h,false,false);
                    depth=texture(w,h,true,false);
                    highlights=texture(w/2,h/2,false,true);
                }
                width=w;
                height=h;
            }
            glBindVertexArray(vao);
            glBindFramebuffer(GL_READ_FRAMEBUFFER,target.fbo);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D,scene);
            glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,0,0,w,h);
            glActiveTexture(GL_TEXTURE1);
            glBindTexture(GL_TEXTURE_2D,depth);
            glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,0,0,w,h);
            glActiveTexture(GL_TEXTURE2);
            glBindTexture(GL_TEXTURE_2D,highlights);
            glDisable(GL_BLEND);
            glDisable(GL_DEPTH_TEST);
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER,output);
            glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,highlights,0);
            if(glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER)!=GL_FRAMEBUFFER_COMPLETE)
                throw new IllegalStateException("Bloom target unavailable");
            glViewport(0,0,w/2,h/2);
            glUseProgram(glow);
            Sun.bind(glow,true);
            LocalLight.bindBloom(glow);
            glDrawArrays(GL_TRIANGLES,0,3);
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER,target.fbo);
            glGenerateMipmap(GL_TEXTURE_2D);
            glViewport(0,0,w,h);
            glUseProgram(resolve);
            Sun.bind(resolve,true);

            Ambience.bind(resolve);
            glUniform4f(glGetUniformLocation(resolve,"settings"),Options.BLOOM.value*.01f,
                Options.CONTACT.value*.01f,Options.VIGNETTE.value*.01f,Options.LIGHT.value*.01f);
            glDrawArrays(GL_TRIANGLES,0,3);
        } catch(RuntimeException e) {
            failed=true;
            System.err.println("Adventure post effects disabled: "+e);
        } finally {
            glBindFramebuffer(GL_FRAMEBUFFER,target.fbo);
            glViewport(0,0,w,h);
            glUseProgram(previous);
            glBindVertexArray(array);
            if(blend) glEnable(GL_BLEND);
            if(test) glEnable(GL_DEPTH_TEST);
            for(int i=0;i<3;i++){
                glActiveTexture(GL_TEXTURE0+i);
                glBindTexture(GL_TEXTURE_2D,old[i]);
            }
            glActiveTexture(unit);
        }
    }
}
