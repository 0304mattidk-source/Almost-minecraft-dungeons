"""blender -b -t 2 -P tools/valley/render.py -- /tmp/moon 2"""
import bpy,sys,math,random
from math import sin,cos,pi,exp,sqrt
args=sys.argv[sys.argv.index('--')+1:]
out=args[0]; scale=int(args[1]); winter='snow' in out
rng=random.Random(343 if winter else 831)
r=rng.random
bpy.ops.wm.read_factory_settings(use_empty=True)
sc=bpy.context.scene
sc.render.engine='CYCLES';sc.cycles.samples=3 if scale>1 else 1
sc.cycles.use_denoising=False;sc.cycles.max_bounces=0
sc.render.film_transparent=True;sc.render.image_settings.color_mode='RGBA'
sc.render.resolution_x=1120*scale;sc.render.resolution_y=480*scale;sc.render.resolution_percentage=100
sc.view_settings.view_transform='Standard'
cam=bpy.data.cameras.new('Valley 51 degrees');cam.lens=841*36/1120;cam.sensor_width=36
cam.shift_y=-15/1120;cam.clip_end=800
c=bpy.data.objects.new('Camp overlook',cam);sc.collection.objects.link(c)
c.rotation_euler=(math.radians(72),0,0);sc.camera=c
mat=bpy.data.materials.new('Moonlight');mat.use_nodes=True
nodes=mat.node_tree.nodes;links=mat.node_tree.links
attr=nodes.new('ShaderNodeVertexColor');attr.layer_name='Twilight'
em=nodes.new('ShaderNodeEmission')
links.new(attr.outputs[0],em.inputs[0]);links.new(em.outputs[0],nodes['Material Output'].inputs[0])
verts=[];faces=[];colors=[]
def finish(name):
    mesh=bpy.data.meshes.new(name);mesh.from_pydata(verts,[],faces);mesh.update()
    cl=mesh.color_attributes.new(name='Twilight',type='BYTE_COLOR',domain='CORNER')
    from array import array
    data=array('f')
    for col in colors:data.extend(col*4)
    cl.data.foreach_set('color_srgb',data)
    mesh.materials.append(mat)
    obj=bpy.data.objects.new(name,mesh);sc.collection.objects.link(obj)
    verts.clear();faces.clear();colors.clear()
def rgb(s):return tuple(bytes.fromhex(s))
def mix(a,b,t):return tuple(x*(1-t)+y*t for x,y in zip(a,b))
def mult(a,k):return tuple(v*k for v in a)
def col(c):return tuple(max(0,min(1,k/255)) for k in c)+(1.,)
def box(x,y,z,w,d,h,shade,a=0,light=False):
    base=len(verts);u=cos(a)*w/2;v=sin(a)*w/2;l=-sin(a)*d/2;m=cos(a)*d/2
    for t in (z,z+h):
        verts.extend([(x-u-l,y-v-m,t),(x+u-l,y+v-m,t),(x+u+l,y+v+m,t),(x-u+l,y-v+m,t)])
    fog=min(.86,max(.015,(y-55)/265))
    haze=rgb('203a83' if winter else '152260')
    for inds,g in [((4,5,6,7),1),((0,1,5,4),.58),((1,2,6,5),.76),((2,3,7,6),.69),((3,0,4,7),.45),((3,2,1,0),.32)]:
        faces.append(tuple(base+i for i in inds))
        colors.append(col(shade if light else mix(mult(shade,g),haze,fog)))
def tree(x,y,z,s):
    a=rgb('0b1021');leaf=rgb('101e40' if winter else '0b1936')
    box(x,y,z,.24*s,.24*s,2.4*s,a)
    for i,w in enumerate((1.68,1.31,.91,.47)):
        h=z+(.45+i*.67)*s
        box(x,y,h,w*s,w*s,.79*s,leaf,.08)
        if winter:box(x,y,h+.79*s,w*s,w*s,.06*s,rgb('304777'),.08)
sea=-30
for y in [174,158]:
    for j in range(-20,21):
        x=j*y/25
        height=2.2+min(5.5,max(0,abs(x)-24)*.108)+1.4*sin(j*.81+y)+r()*1.85
        w=y*(.05+r()*.042)
        for k in range(3):
            box(x+k*.5,y,sea-1,w*(1-.24*k),13-3*k,height*(.57+.23*k),rgb('0b1842'),.07)
finish('Distant ranges')
box(0,113,sea-1,400,156,1,rgb('172e68' if not winter else '1b3773'),light=True)
for i in range(740):
    y=60+r()*90
    box((r()-.5)*y,y,sea+.012,.15+1.6*r(),.05+.28*r(),.012,rgb('213e78'),light=True)
finish('Lake and glints')
# Terraced islands, a river fork and shadowed banks. Height is measured from the lake.
isles=[(-16,113,14,14,2.4),(4,148,19,8,1.2),(24,133,18,11,2),
       (-49,139,23,26,4),(-43,85,23,30,5),(-20,69,10,8,2),
       (17,72,6,6,1),(41,90,21,30,4),(65,133,20,30,10),
       (13,104,10,7,1.5),(-8,88,10,5,1),(3,122,6,6,.8),(-12,135,10,6,1.4),(-30,173,16,12,2),
       (-36,49,18,8,3),(-34,60,13,16,4),(40,62,20,20,7)]
if winter:isles.extend([(-17,93,4,4,1),(4,98,5,3,1)])
heights={}
def land(x,y):
    height=0
    for X,Y,W,D,H in isles:
        if abs(x-X)>W+4 or abs(y-Y)>D+4:continue
        q=((x-X)/W)**2+((y-Y)/D)**2
        q+=.14*sin(x*.75+y*.23)+.12*sin(y*.92-x*.3)+.11*sin(x*.34+y*.37)
        if q<1:height=max(height,.33+H*(1-max(0,q)**1.5))
    return round(height*2)*.5
for y in range(43,188):
    for x in range(-int(y*.7),int(y*.7)+1):
        h=land(x,y)
        if h<=0:continue
        heights[x,y]=h
        tint=rgb('253c66' if winter else '13254a')
        if y<79:tint=mult(tint,.61)
        if (x+16)**2+(y-113)**2<53:tint=mix(tint,rgb('943721'),.73*exp(-((x+16)**2+(y-113)**2)/24))
        box(x,y,sea-.2,1,1,h+.2,mult(tint,.94+r()*.10))
finish('Stepped banks')
for (x,y),h in heights.items():
    if (abs(x)<17 and y<80) or h<.8 or (x+16)**2+(y-113)**2<85 or (x-4)**2+(y-160)**2<88:continue
    if r()<(.105 if y<80 or abs(x+8)<7 and abs(y-88)<4 else .036):
        tree(x,y,sea+h,.35+r()*(1.15 if y<80 else .61))
finish('Forest')
# Waterfall terraces
for X,Y,W,H in [(-9,131,5,6),(26,114,12,7),(36,111,10,10),(47,112,14,12)]:
    for j in range(W):
        h=H-r()*.75
        box(X+j-W/2,Y+r()*1.5,sea,1.05,9,h,rgb('162451'))
        if j%3==0:tree(X+j-W/2,Y,sea+h,.9)
    if X>26:continue
    for j in range(6):
        x=X-1+j*.29
        box(x,Y-4.6,sea,.31,.52,H+.07,mult(rgb('447acf'),.55+r()*.48),light=True)
        box(x,Y-5,sea,.4,1.9,.25*r(),rgb('3968b8'))
finish('Cascade walls')
gold=rgb('ff9632')
def house(x,y,z,s,a):
    box(x,y,z,2.1*s,1.65*s,1.5*s,rgb('41263a'),a)
    for j in range(4):box(x,y,z+(1.45+j*.28)*s,(2.62-.58*j)*s,2.1*s,.3*s,rgb('221932'),a)
    for k in [-.54,.54]:
        box(x+(k*cos(a)+.84*sin(a))*s,y+(k*sin(a)-.84*cos(a))*s,z+.6*s,.34*s,.06*s,.43*s,gold,a,True)
    box(x+.54*s,y,z+1.8*s,.38*s,.42*s,.77*s,rgb('422b37'))
for x,y in [(-19,111),(-16,109),(-13,112),(-18,115),(-21,114),(3,146),(6,147),(-1,147)]:
    house(x,y,sea+heights[x,y]-.22,.68+r()*.29,r()-.48)
for x,y,H in [(37.8,110,13.8),(45,112,17.4),(2,148,3)]:
    for j in range(4):box(x,y,sea+H*j/4,4-j*.38,4-j*.38,H/4,rgb('1f2c49'),.26)
    box(x,y,sea+H,3.8,3.8,.65,rgb('243250'),.26)
    for j in [-1,0,1]:
        box(x+j*1.4,y-1.6+j*.37,sea+H+.6,.75,.73,1,rgb('152242'))
    box(x+.25,y-1.48,sea+H-1,.37,.11,.58,gold,0,True)
# Rotor supplied by the menu renderer.
x,y=-13.1,115
box(x,y,-27.9,1.61,1.6,3.4,rgb('4c3441'),.14)
for j in range(4):box(x,y,-24.5+j*.27,2.33-.56*j,2.1,.29,rgb('382136'))
box(x,y-.88,-26.1,.33,.15,.57,gold,0,True)
finish('Mill, beacons and stone keeps')
sc.render.filepath=out+'.png'
if scale>1:bpy.ops.wm.save_as_mainfile(filepath=out+'.blend',compress=True)
bpy.ops.render.render(write_still=True)
