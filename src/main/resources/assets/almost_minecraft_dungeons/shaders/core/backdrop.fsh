#version 150
uniform sampler2D Sampler0;
uniform float Time;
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
float halo(vec2 p,float radius){
    return exp(-dot(p,p)/(radius*radius));
}
vec3 valley(vec2 p){
    vec2 st=p/vec2(1120.,480.);
    vec4 terrain=texture(Sampler0,st);
    if(p.y<0.)terrain.a=0.;
    vec3 c=terrain.rgb;
    // Depth haze in the far pass and low mist across the water.
    float fog=halo(vec2(0.,p.y-174.),37.)*noise(p*vec2(.009,.036)+vec2(.035*Time,0.));
    c+=vec3(.055,.105,.23)*fog;
    float blue=smoothstep(.33,.56,c.b)*smoothstep(.12,.34,c.g-c.r);
    c+=blue*vec3(.04,.11,.21)*(.5+.5*sin(p.y*.78-Time*6.));
    float glow=halo(p-vec2(448.,158.),21.)+.7*halo(p-vec2(416.,156.),10.)
              +.6*halo(p-vec2(574.,119.),11.)+.55*halo(p-vec2(858.,89.),8.)
              +.55*halo(p-vec2(911.,60.),8.);
    c+=vec3(.25,.068,.011)*glow*(.91+.09*sin(Time*3.+p.x*.22));
    // Four narrow wood sails at the projected centre of the mill.
    vec2 rotor=p-vec2(466.,138.);
    float a=Time*.38+.78;
    vec2 arm=abs(mat2(cos(a),-sin(a),sin(a),cos(a))*rotor);
    float span=max(arm.x,arm.y);
    float blade=(1.-smoothstep(.28,1.05,min(arm.x,arm.y)))*(1.-smoothstep(6.6,7.6,span));
    c=mix(c,vec3(.39,.30,.23),blade);
    c+=vec3(.29,.12,.02)*halo(rotor,1.2);
    return mix(sky((p-vec2(560.,225.))/841.),c,terrain.a);
}
void main(){
    vec2 p=uv+vec2(560.,225.);
    fragColor=vec4(valley(p)*(1.-smoothstep(285.,382.,p.y)),1.)*tint;
}
