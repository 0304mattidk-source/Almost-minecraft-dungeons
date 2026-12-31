#version 150
in vec3 Position;
in vec2 UV0;
in vec4 Color;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 uv;
out vec4 tint;
void main(){
    // Preserve perspective interpolation after projecting the plane into GUI coordinates.
    gl_Position=(ProjMat*ModelViewMat*vec4(Position.xy,0.,1.))*Position.z;
    uv=UV0;
    tint=Color;
}
