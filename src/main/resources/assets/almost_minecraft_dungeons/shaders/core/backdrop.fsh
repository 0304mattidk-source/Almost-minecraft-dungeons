#version 150
uniform sampler2D Sampler0;
uniform float Time;
uniform float Mode;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
float hash(vec2 p){
    vec3 a=fract(vec3(p.xyx)*vec3(.1031,.1030,.0973));
    a+=dot(a,a.yzx+33.33);
    return fract((a.x+a.y)*a.z);
}
float noise(vec2 p){
    vec2 i=floor(p),f=fract(p);
    f=f*f*(3.-2.*f);
    return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),
               mix(hash(i+vec2(0,1)),hash(i+1.),f.x),f.y);
}
vec3 sky(vec2 p){
    float horizon=smoothstep(-.28,-.10,p.y);
    vec3 c=mix(vec3(.008,.024,.10),vec3(.052,.11,.52),horizon);
    vec2 cell=p*34.;
    float star=hash(floor(cell));
    vec2 d=fract(cell)-.15-.7*vec2(hash(floor(cell)+9.),hash(floor(cell)-3.));
    c+=smoothstep(.72,.99,star)*(1.-smoothstep(.014,.037,length(d)))*(.72+.16*sin(Time+star*92.));
    vec2 moon=p-vec2(.269,-.204);
    c+=vec3(.29,.48,.76)*exp(-length(moon)*45.);
    c=mix(c,vec3(.87,.93,1.),1.-smoothstep(.009,.010,max(abs(moon.x),abs(moon.y))));
    vec2 q=p*vec2(9.,31.)+vec2(3.2,5.7)+vec2(.014*Time,0.);
    float cloud=noise(q)*.76+noise(q*2.7)*.24;
    float rim=noise(q+vec2(.0,.24));
    return mix(c,vec3(.042,.081,.19)+vec3(.075,.11,.21)*max(0.,cloud-rim)*2.,
               .84*smoothstep(.41,.66,cloud)*(1.-smoothstep(-.18,-.116,p.y)));
}
void main(){
    int mode=int(Mode);
    vec2 p=uv-.5;
    if(mode==0){fragColor=vec4(sky(uv),1.);return;}
    if(mode==7){
        float pulse=.89+.11*sin(Time*3.+gl_FragCoord.x*.03);
        fragColor=vec4(1.,.51,.12,pulse*(.44*exp(-dot(p,p)*21.)+.51*exp(-dot(p,p)*340.)));
        return;
    }
    if(mode==6){
        float a=Time*.39;
        vec2 st=mat2(cos(a),-sin(a),sin(a),cos(a))*p+.5;
        if(any(lessThan(st,vec2(0)))||any(greaterThan(st,vec2(1))))discard;
        fragColor=texture(Sampler0,st);return;
    }
    vec4 tex=texture(Sampler0,uv);
    if(mode==1){fragColor=tex*tint;fragColor.rgb*=vec3(.86,.95,1.14);return;}
    if(mode==2||mode==3){
        float mist=noise(uv*vec2(10.,6.)+vec2(.032*Time,0.));
        float mask=mode==2?tex.g:tex.r;
        fragColor=vec4(.22,.31,.79,mask*(.14+.21*mist));return;
    }
    float ripple=mode==4?sin(uv.y*660.+Time*2.+4.*sin(uv.x*33.)):sin(uv.y*55.-Time*6.);
    fragColor=vec4(.29,.6,1.,(mode==4?tex.b*.11:tex.r*.32)*(.64+.36*ripple));
}
