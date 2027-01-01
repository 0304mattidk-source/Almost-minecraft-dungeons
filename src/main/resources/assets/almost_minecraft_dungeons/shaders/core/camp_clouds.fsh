#version 150
uniform float Time;
uniform vec2 Moon;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;

float hash(float n){
    n=fract(n*.1031);
    n*=n+33.33;
    return fract(n*(n+n));
}

// A bank is a connected group of tiles. The gradient starts over at each
// exposed ledge, while neighbouring columns share a continuous underside.
vec4 bank(float seed,float spacing,float altitude,float speed,float depth){
    float x=(uv.x-Time*speed)/spacing+seed;
    float n=floor(x);
    float span=.28+.175*hash(n+7.);
    float u=fract(x)-.5;
    float y=(uv.y-altitude)/spacing+.11*(hash(n)-.5);
    float stepWidth=span*.33333;
    float column=floor(u/stepWidth);
    float edge=abs(u)-span;
    float slope=hash(n+21.)-.5;
    float top=-.068+.038*abs(column*.4+slope)-.05*hash(17.*n+column);
    float base=.046+.036*hash(19.*n+floor(column*.5));
    float blur=.013+1.1/spacing;
    // Interpolate across the seams without rounding away the stepped profile.
    float direction=sign(fract(u/stepWidth)-.5);
    float next=column+direction;
    float blend=.5*(1.-smoothstep(0.,blur,stepWidth*(.5-abs(fract(u/stepWidth)-.5))));
    top=mix(top,-.068+.038*abs(next*.4+slope)-.05*hash(17.*n+next),blend);
    base=mix(base,.046+.036*hash(19.*n+floor(next*.5)),blend);
    float mask=1.-smoothstep(-blur,blur,max(edge,max(top-y,y-base)));
    float light=1.-smoothstep(top-.015,base-.01,y);
    float rim=1.-smoothstep(top-.005,top+.035,y);
    vec3 rgb=mix(vec3(.016,.029,.103),vec3(.09,.153,.302),light);
    rgb+=vec3(.04,.065,.09)*rim;
    rgb=mix(rgb,vec3(.115,.185,.44),depth);
    return vec4(rgb,mask*(.93-.29*depth));
}

void main(){
    vec4 cloud=vec4(0.);
    // Smaller, more closely spaced silhouettes recede into the valley haze.
    for(int i=0;i<5;i++){
        float k=float(i);
        float s=pow(.62,k);
        vec4 layer=bank(4.44+k*13.73,327.*s,113.-95.*s,2.4*s,.19*k);
        cloud+=(1.-cloud.a)*vec4(layer.rgb*layer.a,layer.a);
    }
    float dist=length(uv-Moon);
    vec3 color=cloud.rgb/max(cloud.a,.0001);
    color+=vec3(.15,.26,.42)*exp(-dist*.019);
    float alpha=cloud.a*smoothstep(18.,72.,dist)*(1.-smoothstep(105.,139.,uv.y));
    fragColor=vec4(color,alpha)*tint;
}
