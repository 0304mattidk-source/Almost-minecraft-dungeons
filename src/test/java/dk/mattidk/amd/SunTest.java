package dk.mattidk.amd;

public final class SunTest {
    private static final SunMap map=new SunMap();

    private static boolean blocked(float x,float y,float z,int layer) {
        int col=(int)((x*map.y-y*map.x+16)*SunMap.RES);
        int row=(int)Math.floor(z)+16;
        return map.depths[2*(row*SunMap.WIDTH+col)+layer]>x*map.x+y*map.y+.035;
    }

    private static void require(boolean value,String message) {
        if(!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        map.start(0);
        map.caster(0,6,0,true);
        require(blocked(.5f,0,.5f,1),"Canopy missing");
        require(!blocked(.5f,0,.5f,0),"Leaf marked opaque");
        map.caster(0,5,0,false);
        require(blocked(.5f,0,.5f,0),"Light leak below roof");
        require(!blocked(.5f,6,.5f,0),"Self-shadow on top");
        require(!blocked(.5f,0,1.5f,0),"Neighbouring opening blocked");
        for(int sign:new int[]{-1,1}) {
            map.start(sign*(float)Math.PI/4);
            map.caster(0,5,0,false);
            require(blocked(.5f+sign*5.5f,0,.5f,0),"Shadow cast in wrong direction");
            require(!blocked(.5f-sign*5.5f,0,.5f,0),"Old shadow still present");
        }
        map.start(0);
        require(!blocked(.5f,0,.5f,0),"Closed roof persisted after removal");
    }
}
