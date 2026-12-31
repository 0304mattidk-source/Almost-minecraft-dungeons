#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform float Grass;
uniform vec4 Lamp;
uniform float Power;
in vec3 localPos;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
void main(){
    vec4 texel=texture(Sampler0,uv);
    if(texel.a<0.1) discard;
    vec3 ray=Lamp.xyz-localPos;
    float d2=dot(ray,ray);
    float edge=max(0.0,1.0-d2/(Lamp.w*Lamp.w));
    float glow=Power*1.35*edge*edge/(1.0+0.092*d2);
    vec3 amber=vec3(255.0,202.0,125.0)/255.0;
    vec3 moon=vec3(.21,.30,.53);
    vec3 surface=texel.rgb*tint.rgb;
    vec3 diffuse=surface*(moon+amber*glow*tint.a);
    if(Grass>0.5){
        float roughness=texture(Sampler1,uv).g;
        diffuse+=amber*glow*(1.0-roughness)*.12*tint.a;
    }
    fragColor=vec4(diffuse+amber*glow*tint.a*.035,texel.a);
}
