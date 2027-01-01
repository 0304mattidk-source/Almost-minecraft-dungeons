#version 150
uniform sampler2D Sampler0;
uniform float Time;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;

void main(){
    vec2 size=vec2(textureSize(Sampler0,0));
    vec2 units=vec2(450.*size.x/size.y,450.);
    vec2 p=vec2(uv.x,1.-uv.y)*units;
    float valley=smoothstep(56.,122.,p.y)*(1.-smoothstep(205.,300.,p.y));
    // Separable binomial weights in one pass. Keep the sky's fine stars.
    vec2 stepUV=vec2(mix(.82,1.48,valley))/units;
    vec3 rgb=vec3(0.);
    for(int y=-1;y<=1;y++) for(int x=-1;x<=1;x++){
        float weight=float((2-abs(x))*(2-abs(y)))/16.;
        rgb+=texture(Sampler0,uv+vec2(x,y)*stepUV).rgb*weight;
    }
    // A cool veil against the far hills and low, drifting wisps in the hollows.
    float x=p.x+Time*1.6;
    float z=p.y+6.*sin(x*.029)+3.*sin(x*.064);
    float upper=(z-126.)/19.;
    float lower=(z-194.-10.*sin(x*.021-Time*.093))/16.;
    float mist=.085+.14*exp(-upper*upper)+(.10+.068*sin(x*.047))*exp(-lower*lower);
    vec3 fog=vec3(.29,.435,.80);
    fragColor=vec4(mix(rgb,fog,valley*mist),1.)*tint;
}
