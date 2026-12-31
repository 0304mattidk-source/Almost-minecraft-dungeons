#version 150
in vec3 Position;
in vec2 UV0;
in vec4 Color;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 CampWorld;
out vec3 localPos;
out vec2 uv;
out vec4 tint;
void main(){
    gl_Position=ProjMat*ModelViewMat*CampWorld*vec4(Position,1.0);
    localPos=Position;
    uv=UV0;
    tint=Color;
}
