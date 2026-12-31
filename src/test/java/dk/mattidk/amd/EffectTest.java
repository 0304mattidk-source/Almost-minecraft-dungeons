package dk.mattidk.amd;

public class EffectTest {
    private static void check(boolean ok,String name) {
        if(!ok) throw new AssertionError(name);
    }
    public static void main(String[] args) throws java.io.IOException {
        for(String name:new String[]{"grass.png","grass_mre.png","bush.png","spruce.png","sm_plainsbush_01.mesh","sm_plainsbush_02.mesh",
                "sm_plainsbush_03.mesh","sm_plainsbush_04.mesh","sm_tree_spruce_3x3_var1.mesh",
                "sm_tree_spruce_3x3_var2.mesh","sm_tree_spruce_3x3_var3.mesh"}){
            try(var in=EffectTest.class.getResourceAsStream("/assets/almost_minecraft_dungeons/camp/"+name)){
                check(in!=null,"missing bundled camp art "+name);
                if(name.endsWith(".mesh"))CampMesh.read(in);
                else {
                    var texture=javax.imageio.ImageIO.read(in);
                    check(texture!=null,"invalid camp texture "+name);
                    if(name.equals("grass.png")){
                        for(var patch:java.util.List.of(CampGrass.SHORT_01,CampGrass.SHORT_02)){
                            check(patch.bottom()-patch.top()==6,"grass atlas height");
                            int occupied=0;
                            for(int row=patch.top();row<patch.bottom();row++){
                                for(int x=24;x<47;x++)
                                    if((texture.getRGB(x,row)>>>24)>127){occupied++;break;}
                            }
                            check(occupied==(patch==CampGrass.SHORT_01?6:5),"short grass silhouette");
                        }
                    }
                    if(name.startsWith("grass"))check(texture.getWidth()==64 && texture.getHeight()==64,"grass UV scale");
                }
            }
        }
        var triangle=java.nio.ByteBuffer.allocate(90);
        triangle.putInt(0x414d4401).putInt(3).putInt(3);
        for(int i=0;i<3;i++)triangle.putFloat(i-1).putFloat(i%2).putFloat(0).putFloat(0).putFloat(1).putFloat(1);
        triangle.putShort((short)2).putShort((short)1).putShort((short)0);
        var mesh=CampMesh.read(new java.io.ByteArrayInputStream(triangle.array()));
        check(mesh.vertices()[2].x()==-1 && mesh.vertices()[0].x()==1,"mesh pivot and indexing");
        triangle.putShort(88,(short)3);
        try{
            CampMesh.read(new java.io.ByteArrayInputStream(triangle.array()));
            throw new AssertionError("invalid index accepted");
        }catch(java.io.IOException expected){}
        int variants=0;
        for(var bush:CampLayout.BUSHES)variants|=1<<bush.variant();
        check(variants==30 && CampLayout.BUSHES[2].variant()==2,"four bush variants and foreground mesh");
        for(int i=0;i<=1000;i++){
            float x=CampLayout.entranceX(i*.001f),z=CampLayout.entranceZ(i*.001f);
            check(CampLayout.height((int)Math.floor(x),(int)Math.floor(z))==0,"level camp path");
            check(Math.hypot(x-CampLayout.FIRE_X,z-CampLayout.FIRE_Z)>1.25,"clear fire pit");
        }
        check(CampLayout.height(3,-8)==.5f && CampLayout.height(3,-4)==0,"log and clearing");
        check(CampLayout.BUSHES.length==19,"lobby shrub pivots");
        check(CampLayout.PLANTS.length==65 && CampLayout.TREES.length==10,"map vegetation");
        var pit=new CampLayout.Point(CampLayout.FIRE_X,0,CampLayout.FIRE_Z);
        var slot=new CampLayout.Point(CampLayout.entranceX(1),-.05514f,CampLayout.entranceZ(1));
        check(Math.abs(pit.screenX(800,450)-417)<1 && Math.abs(pit.screenY(800,450)-339)<1,"lobby fire");
        check(Math.abs(slot.screenX(800,450)-297)<1 && Math.abs(slot.screenY(800,450)-306)<1,"first player");
        check(Math.abs(pit.screenX(1000,450)-pit.screenX(800,450)-100)<.01,"wide view");
        var near=CampLayout.BUSHES[2];
        check(Math.abs(near.east()-1.2)<.0001 && near.up()==.5f && near.south()==3,"terrain pivot");
        for(int row:new int[]{15,18,24,31,45}){
            int top=124;
            check(CampLayout.menuY(top,row,0)==top-row/4,"large first button");
            for(int i=1;i<=4;i++)
                check(CampLayout.menuY(top,row,i)==top+i*row,"no skipped row before Back or Quit");
        }
        check(CampLight.falloff(49)==0 && CampLight.falloff(64)==0,"lamp radius");
        float previous=Float.MAX_VALUE;
        for(int i=0;i<700;i++){
            float r=i*.01f,light=CampLight.falloff(r*r);
            check(light>0 && light<previous,"lamp falloff");
            previous=light;
            float pulse=CampLight.intensity(i*.02);
            check(pulse>.85f && pulse<1.15f,"bounded flicker");
        }
        var anim=new Locomotion();
        for(int i=0;i<54;i++)anim.update(false,true,0,0,false,false,false);
        check(anim.phase==Locomotion.Phase.LOOK,"idle variation");
        anim.update(false,true,0,0,true,true,false);
        check(anim.phase==Locomotion.Phase.MOVE && anim.run(0)==0,"run transition");
        for(int i=0;i<4;i++)anim.update(false,true,0,0,true,true,false);
        check(anim.run(0)==1,"run blended after 200ms");
        anim.update(true,false,.42f,0,true,true,false);
        check(anim.phase==Locomotion.Phase.TAKEOFF,"takeoff");
        anim.update(true,false,-.2f,.7f,false,false,false);
        check(anim.phase==Locomotion.Phase.FALL,"descending");
        anim.update(false,true,0,0,false,false,false);
        check(anim.phase==Locomotion.Phase.LAND && anim.landing(1)>.5,"short landing");
        anim.update(true,false,-1,4,false,false,false);
        anim.update(false,true,0,0,false,false,false);
        check(anim.phase==Locomotion.Phase.HEAVY,"large drop");
        for(int i=0;i<15;i++)anim.update(false,true,0,0,false,false,false);
        check(anim.phase==Locomotion.Phase.IDLE && anim.landing(0)==0,"recovery");
        check(FadeMath.sphere(.1,-1,8,3)==0 && FadeMath.sphere(.1,1,8,3)==1,"front hemisphere");
        check(FadeMath.sphere(3.2,1.5,6,3)>FadeMath.position(3.2,3.35),"player zone widens default corridor");
        check(FadeMath.sphere(0,3,10,3)>FadeMath.sphere(0,3,2,3),"zoom");
        for(int shift:new int[]{0,8,16})for(boolean sky:new boolean[]{true,false})
            for(int i=0;i<24000;i++){
                float value=Daylight.channel(i,sky,shift);
                check(value>=0&&value<=1&&Math.abs(value-Daylight.channel(i-1,sky,shift))<.001,"continuous palette");
            }
        check(EffectMath.shock(4,0)==1&&EffectMath.shock(4,18)==0&&EffectMath.shock(8,50)==0,"impact range");
        check(EffectMath.shock(4,9)==.25f&&EffectMath.shock(0,0)==0,"impact fade");
        for(int i=-170;i<=170;i++){
            float a=i*.01f,s=(float)Math.sin(a),c=(float)Math.cos(a);
            for(float z:new float[]{-3,-2,2,3}){
                float y=EffectMath.seam(z,s,c);
                check(Math.abs(c*z-s*y-z)<.00001,"shared elbow seam in lower limb coordinates");
                check(Math.abs(y)<6,"joint within limb");
            }
        }
        for(int fps:new int[]{20,60,144}) {
            float value=0;
            for(int i=0;i<fps/4;i++) value+=(1-value)*EffectMath.follow(1.0/fps,50);
            check(Math.abs(value-(1-Math.exp(-.25/.06)))<.00001,"frame-independent easing");
        }
        check(EffectMath.follow(.01,0)==1,"direct control");
        check(EffectMath.nextCut(0,12,false)==1 && EffectMath.nextCut(1,14,false)==2
              && EffectMath.nextCut(2,20,false)==0,"swing cycle");
        check(EffectMath.nextCut(1,23,false)==0 && EffectMath.nextCut(1,10,true)==0,"reset combo");
        for(int r=1;r<=26;r++) {
            for(int x=-r;x<=r;x++) {
                int z=(int)Math.round(Math.sqrt(r*r-x*x));
                check(EffectMath.ring(x,z,r)==0 && EffectMath.ring(-z,x,r)==0,"unbroken pixel ring");
            }
            check(EffectMath.ring(0,r+1,r)<0,"outside");
            if(r>2) check(EffectMath.ring(0,0,r)<0,"hollow centre");
        }
        check(EffectMath.wake(8,3,9,0,1)&&EffectMath.wake(-8,3,9,0,1),"two arms");
        check(!EffectMath.wake(0,-9,9,0,1),"no front wave");
    }
}
