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

// Low-resolution, softly filtered variation for the haze and star density.
float noiseGrid(vec2 p){
    vec2 i=floor(p), f=smoothstep(.22,.78,fract(p));
    float n=i.x+89.*i.y;
    return mix(mix(hash(n),hash(n+1.),f.x),mix(hash(n+89.),hash(n+90.),f.x),f.y);
}

float stars(vec2 p){
    vec2 cell=floor(p/12.);
    float n=cell.x+137.*cell.y;
    float power=hash(n+34.);
    vec2 d=abs(mod(p,12.)-3.-6.*vec2(hash(n),hash(n+7.)));
    float core=1.-smoothstep(.15,.55+.54*power,max(d.x,d.y));
    float flare=max(0.,1.-min(d.x,d.y)*2.)*max(0.,1.-length(d)/2.8);
    return (core+.48*flare*step(.96,power))*power*power*(.73+.22*sin(Time*.8+n));
}

void main(){
    vec2 delta=uv-Moon;
    float dist=length(delta);
    float haze=noiseGrid(uv/vec2(33.,22.))-.5;
    float horizon=smoothstep(-10.,145.,uv.y+6.*haze);
    // Linear night palette mapped to the camp's display-space landscape.
    vec3 zenith=vec3(.005633,.008984,.036458);
    vec3 low=vec3(.016731,.020537,.105903);
    vec3 sky=sqrt(mix(zenith,low,horizon))*mix(vec3(.30,.34,.64),vec3(.54,.91,1.21),horizon);
    sky+=vec3(.009,.015,.037)*haze;
    float star=stars(uv+vec2(Time*.038,0.))*(1.-smoothstep(54.,123.,uv.y));
    sky+=vec3(.77,.885,1.)*star*(.79+.37*haze)*smoothstep(21.,80.,dist);

    vec4 cloud=vec4(0.);
    for(int i=0;i<5;i++){
        float k=float(i);
        float s=pow(.62,k);
        vec4 layer=bank(4.44+k*13.73,327.*s,113.-95.*s,2.4*s,.19*k);
        cloud+=(1.-cloud.a)*vec4(layer.rgb*layer.a,layer.a);
    }
    float visibility=smoothstep(12.,57.,dist)*(1.-smoothstep(105.,139.,uv.y));
    sky=sky*(1.-cloud.a*visibility)+cloud.rgb*visibility;

    // Scattered light extends well beyond the small square lunar disc.
    vec3 glow=vec3(.35988,.55809,1.);
    float halo=.38*exp(-dist*dist/1580.)+.54*exp(-dist/14.);
    sky+=glow*halo*(1.+.14*haze);
    float edge=max(abs(delta.x),abs(delta.y));
    vec2 tile=floor(delta*.5);
    float detail=hash(tile.x+tile.y*17.);
    vec3 moon=vec3(.7713,.8854,1.)*(.92+.11*detail-.065*step(6.,edge));
    sky=mix(sky,moon,1.-smoothstep(7.5,8.5,edge));
    fragColor=vec4(sky,1.)*tint;
}
