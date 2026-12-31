package dk.mattidk.amd;

/** Local camp grid, derived from the supplied lobby geometry. One cell = 100 scene units.
 * Rows run towards the camera. Heights are half steps above the clearing. */
final class CampLayout {
    static final float FIRE_X=3.10f, FIRE_Z=-3.60f;
    static final float LIGHT_X=3.2f, LIGHT_Y=1.7f, LIGHT_Z=-3.6f;
    // BP_Lobby3D component origins in cm. Convert from the terrain pivot
    // (880,-50,-350) and subtract the clearing's 500 cm elevation.
    record Bush(int x,int y,int z,int yaw){
        float east(){return (x-880)*.01f;}
        float up(){return (z-150)*.01f;}
        float south(){return (y+50)*.01f;}
    }
    static final Bush[] BUSHES={
        new Bush(2200,-3350,-400,0), new Bush(1950,-3350,-400,90),
        new Bush(1000,250,200,0), new Bush(700,-950,150,0),
        new Bush(1350,500,150,0), new Bush(1050,450,150,90),
        new Bush(-20,-970,320,-180), new Bush(330,-1010,250,0),
        new Bush(70,-970,140,-180), new Bush(180,-750,150,0),
        new Bush(2430,-3100,-440,0), new Bush(3770,-1370,-150,90),
        new Bush(3530,-1900,-150,0), new Bush(4720,-1300,-150,0),
        new Bush(6070,-880,50,180), new Bush(5180,-1060,-250,0),
        new Bush(1240,-2460,-190,0), new Bush(1950,-3300,-350,0),
        new Bush(1250,-2350,-100,0)
    };
    static final float SEAT_X=3, SEAT_Z=-7.5f;
    static int menuRow(int index,int count){return 5-count+index;}
    static final int LEFT=-8, BACK=-12;
    static final String[] HEIGHT = {
        "........000...000.....",
        "......000000000001....",
        ".....00000000000111...",
        "....000000000000110...",
        "..020000011110022200..",
        ".0222000000000233330..",
        ".02220000000001333300.",
        ".02220000000001223300.",
        ".0222000000000123320..",
        ".0220000000000123220..",
        ".0000000000000112200..",
        ".00000000000000111000.",
        "0000000000000000000000",
        "0000000000000000000000",
        "0000000000000000000000",
        "0000000000000000000000",
        "0000000000000000000000",
        "0000000000000000000000",
        ".000000000000000000000",
        "...0000000000000000000",
        "...0000000000000000000",
        "...........00000000000",
    };
    // Grass, timber, three strengths of worn grass and dirt.
    static final String[] SURFACE = {
        "GGGGGGGGGGGGGGGGGGDDDD",
        "GGGGGGGGGGGGGGGGGGGGDD",
        "GGGGGGGGGG1GGGGGGGGGG2",
        "GGGGGGGG2222221GGGGGGG",
        "GGGGGGGG2LLLL22GGGGGGG",
        "GGGGGGG123DD32GGGGGGGG",
        "GGGGGGGG2DDDD3GGGGGGGG",
        "GGGGGGG23DDDD3GGGGGGGG",
        "GGGGGG1233DDD3GGGGGGGG",
        "GGGGGGGG23DD33GGGGGGGG",
        "GGGGGGGG13DD32GGGG1GGG",
        "GGGGGGGGG23DD32GGG2GGG",
        "GGGGGGGGGG2DDD322222GG",
        "GGG22GGGGG23DDDDD3322G",
        "GG2332GGGGG23DDDDDDD32",
        "GG233322GGGG2223DDDDD3",
        "GGG2323322G2GGG233DDDD",
        "GGGG2222GG222GGG222DDD",
        "GGGGG2G22G2GGGGGGG23DD",
        "GGGGGGGGGG22GGGGGGG23D",
        "GGGGGGGGGGG2GGGGGGGG23",
        "GGGGGGGGGGGGGGGGGGGGG2",
    };
    // Approach on the path, then arc past the right edge of the fire pit.
    static float entranceX(float path){
        float arc=Locomotion.ease((path-.35f)/.65f);
        return SEAT_X+7*(1-path)-1.5f*(float)Math.sin(Math.PI*path)
                +.96f*(float)Math.sin(Math.PI*arc);
    }
    static float entranceZ(float path){
        return SEAT_Z+.93f+10*(1-path);
    }
    static float height(int x,int z){
        int i=z-BACK,j=x-LEFT;
        if(i<0||i>=HEIGHT.length||j<0||j>=HEIGHT[i].length())return -1;
        char c=HEIGHT[i].charAt(j);
        return c=='.'?-1:(c-'0')*.5f;
    }
}
