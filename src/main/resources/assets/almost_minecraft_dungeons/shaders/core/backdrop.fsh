#version 150
uniform sampler2D Sampler0;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
void main(){
    // A small 1-2-1 filter in the old 450-unit coordinate system.
    vec2 stepUV=vec2(0.82/450.0)/vec2(float(textureSize(Sampler0,0).x)/float(textureSize(Sampler0,0).y),1.);
    vec3 rgb=vec3(0.);
    for(int y=-1;y<=1;y++) for(int x=-1;x<=1;x++){
        float weight=float((2-abs(x))*(2-abs(y)))/16.;
        rgb+=texture(Sampler0,uv+vec2(x,y)*stepUV).rgb*weight;
    }
    fragColor=vec4(rgb,1.)*tint;
}
