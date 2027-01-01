#version 150
uniform float Time;
uniform vec2 Moon;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;

float hash(float n){return fract(sin(n*63.723+7.61)*7391.21);}
float slab(vec2 p,vec2 size){
    vec2 d=abs(p)-size;
    return length(max(d,0.))+min(max(d.x,d.y),0.);
}
// A broad shelf with three uneven steps along the top and a shaded underside.
vec4 bank(vec2 point,float seed,float spacing,float altitude,float scale){
    float cell=floor(point.x/spacing);
    float n=cell+seed;
    vec2 p=vec2(mod(point.x,spacing)-spacing*.5,point.y-altitude-29.*hash(n));
    p/=scale;
    p.x*=mix(.9,1.22,hash(n+5.));
    float side=hash(n+7.)>.5?1.:-1.;
    p.x*=side;
    float d=slab(p,vec2(79.,6.));
    d=min(d,slab(p-vec2(-9.,-5.),vec2(52.,9.)));
    d=min(d,slab(p-vec2(5.,-14.),vec2(21.+10.*hash(n+4.),6.+8.*hash(n+8.))));
    d=min(d,slab(p-vec2(38.,-6.),vec2(15.,10.)));
    d=min(d,slab(p-vec2(-32.,6.),vec2(24.,4.)));
    float a=1.-smoothstep(-2.2,4.2,d);
    float rim=(1.-smoothstep(-8.,3.,-d))*(1.-smoothstep(-7.,2.,p.y));
    float lit=1.-smoothstep(-14.,3.,p.y);
    vec3 rgb=mix(vec3(.019,.032,.104),vec3(.074,.131,.263),lit);
    rgb+=vec3(.052,.073,.11)*rim;
    return vec4(rgb,a);
}
void main(){
    vec4 farCloud=bank(uv-vec2(Time*.95+120.,0.),18.,164.,65.,.69);
    vec4 nearCloud=bank(uv-vec2(Time*2.35-8.,0.),4.,248.,8.,1.18);
    float back=.74*farCloud.a,front=.91*nearCloud.a;
    float alpha=front+back*(1.-front);
    vec3 color=(front*nearCloud.rgb+back*(1.-front)*farCloud.rgb)/max(alpha,.0001);
    float dist=length(uv-Moon);
    color+=vec3(.12,.22,.38)*exp(-dist*.021);
    fragColor=vec4(color,alpha*smoothstep(17.,69.,dist))*tint;
}
