package dk.mattidk.amd;

/** Local camp grid, derived from the supplied lobby geometry. One cell = 100 scene units.
 * Rows run towards the camera. Heights are half steps above the clearing. */
final class CampLayout {
    // Menu_Spicewood Camera_Lobby in platform space, Y up. Fit the full
    // 16:9 gate so that narrower screens keep the seat and fire in view.
    static final float EYE_X=-5.35075f,EYE_Y=4.463841f,EYE_Z=6.697708f;
    static final float YAW=(float)Math.toRadians(38.140238), PITCH=(float)Math.toRadians(10.8);
    static float focal(float w,float h){
        return (float)(.5*Math.min(w,h*16/9)/Math.tan(Math.toRadians(50.83412933/2)));
    }
    static float depth(float x,float y,float z){
        double forward=(x-EYE_X)*Math.sin(YAW)-(z-EYE_Z)*Math.cos(YAW);
        return (float)(forward*Math.cos(PITCH)-(y-EYE_Y)*Math.sin(PITCH));
    }
    record Point(float x,float y,float z){
        float screenX(float w,float h){
            double side=(x-EYE_X)*Math.cos(YAW)+(z-EYE_Z)*Math.sin(YAW);
            return w*.5f+(float)(side*focal(w,h)/depth(x,y,z));
        }
        float screenY(float w,float h){
            double forward=(x-EYE_X)*Math.sin(YAW)-(z-EYE_Z)*Math.cos(YAW);
            double up=(y-EYE_Y)*Math.cos(PITCH)+forward*Math.sin(PITCH);
            return h*.5f-(float)(up*focal(w,h)/depth(x,y,z));
        }
    }
    // Procedural tree roots in the valley. Crowns are drawn locally.
    record Spruce(float x,float y,float z,int variant){}
    static final Spruce[] TREES={
        new Spruce(29.07897f,-19.50000f,-64.44701f,1),
        new Spruce(-2.63995f,-14.50000f,-25.48548f,2),
        new Spruce(3.89923f,-11.00000f,-43.65796f,3),
        new Spruce(17.51256f,-16.00000f,-59.00974f,1),
        new Spruce(68.80671f,-8.65000f,-6.89954f,2),
        new Spruce(58.77232f,-7.30000f,-19.89813f,1),
        new Spruce(56.99706f,-12.65000f,-26.75514f,1),
        new Spruce(66.76353f,-13.85000f,-45.86014f,1),
        new Spruce(81.95671f,-15.00000f,-42.39606f,1),
        new Spruce(105.90434f,-18.50000f,-44.75688f,2),
    };
    static final float FIRE_X=3.10f, FIRE_Z=-3.60f;
    static final float LIGHT_X=3.2f, LIGHT_Y=1.7f, LIGHT_Z=-3.6f;
    // BP_Lobby3D component origins in cm. Convert from the terrain pivot
    // (880,-50,-350) and subtract the clearing's 500 cm elevation.
    record Bush(int x,int y,int z,int yaw,int variant){
        float east(){return (x-880)*.01f;}
        float up(){return (z-150)*.01f;}
        float south(){return (y+50)*.01f;}
    }
    static final Bush[] BUSHES={
        new Bush(2200,-3350,-400,0,3), new Bush(1950,-3350,-400,90,4),
        new Bush(1000,250,200,0,2), new Bush(700,-950,150,0,3),
        new Bush(1350,500,150,0,2), new Bush(1050,450,150,90,3),
        new Bush(-20,-970,320,-180,1), new Bush(330,-1010,250,0,2),
        new Bush(70,-970,140,-180,3), new Bush(180,-750,150,0,4),
        new Bush(2430,-3100,-440,0,1), new Bush(3770,-1370,-150,90,1),
        new Bush(3530,-1900,-150,0,2), new Bush(4720,-1300,-150,0,2),
        new Bush(6070,-880,50,180,3), new Bush(5180,-1060,-250,0,4),
        new Bush(1240,-2460,-190,0,1), new Bush(1950,-3300,-350,0,1),
        new Bush(1250,-2350,-100,0,2)
    };
    // Map instances on the clearing, in the same frame as the camera.
    static final int SHORT=0,TALL=1,BLUET=2,CORNFLOWER=3,TULIP=4;
    record Plant(int kind,float x,float y,float z,float scale,float yaw){}
    static final Plant[] PLANTS={
        new Plant(SHORT,8.49159f,1.00000f,-4.47707f,1.13984f,-2.81800f),
        new Plant(SHORT,6.49154f,0.50000f,-5.42806f,1.13456f,-2.81800f),
        new Plant(SHORT,7.54079f,0.50000f,-1.50090f,1.20104f,-2.81800f),
        new Plant(SHORT,-3.53039f,0.00000f,-2.49023f,1.00229f,-2.81800f),
        new Plant(SHORT,-2.03638f,0.00000f,-10.49016f,1.26066f,-2.81800f),
        new Plant(SHORT,13.42192f,0.00000f,0.54198f,1.19532f,-2.81800f),
        new Plant(SHORT,12.57908f,0.00000f,0.52311f,1.02615f,-2.81800f),
        new Plant(SHORT,12.38730f,0.00000f,-0.48691f,1.10384f,-2.81800f),
        new Plant(SHORT,6.55744f,0.00000f,-11.49478f,1.28874f,-2.81800f),
        new Plant(SHORT,8.47165f,0.00000f,-10.46571f,1.27371f,-2.81800f),
        new Plant(SHORT,0.51953f,0.00000f,-11.52902f,1.01089f,-2.81800f),
        new Plant(SHORT,-0.44584f,0.00000f,-10.42396f,1.03343f,-2.81800f),
        new Plant(SHORT,-3.48768f,0.00000f,-7.54791f,1.13089f,-2.81800f),
        new Plant(SHORT,-2.55515f,0.00000f,-3.47077f,1.21870f,-2.81800f),
        new Plant(SHORT,7.40071f,0.00000f,0.49959f,1.07302f,-0.00000f),
        new Plant(SHORT,2.53638f,0.00000f,2.51849f,1.12869f,-2.81800f),
        new Plant(SHORT,1.43574f,0.00000f,2.41708f,1.27820f,-2.81800f),
        new Plant(SHORT,-4.46249f,1.00000f,-6.43718f,1.26490f,-2.81800f),
        new Plant(SHORT,-5.40388f,1.00000f,-5.54135f,1.10364f,-2.81800f),
        new Plant(SHORT,-4.62960f,1.00000f,-2.50961f,1.14588f,-2.81800f),
        new Plant(SHORT,5.20954f,0.00000f,4.51563f,1.01659f,-2.81800f),
        new Plant(SHORT,9.40409f,0.00000f,6.62120f,1.00020f,-2.81800f),
        new Plant(SHORT,9.16623f,0.00000f,7.77647f,1.06769f,-2.81800f),
        new Plant(SHORT,10.12992f,0.00000f,9.04511f,1.19402f,-2.81800f),
        new Plant(SHORT,12.47285f,0.00000f,-4.48364f,1.27523f,-2.81800f),
        new Plant(SHORT,10.42232f,1.00000f,-3.43774f,1.11907f,-2.81800f),
        new Plant(SHORT,11.35464f,0.00000f,-2.35057f,1.07619f,-2.81800f),
        new Plant(SHORT,7.43539f,0.00000f,6.52113f,1.21820f,-2.81800f),
        new Plant(SHORT,4.62208f,0.00000f,6.64683f,1.04537f,-2.81800f),
        new Plant(SHORT,5.59680f,0.00000f,9.27533f,1.29750f,-2.81800f),
        new Plant(SHORT,-1.77461f,-0.00000f,-4.74157f,1.01486f,-2.81800f),
        new Plant(SHORT,-2.61493f,-0.00000f,0.83648f,1.26287f,-2.81800f),
        new Plant(SHORT,0.39832f,-0.00000f,1.92715f,1.09080f,-2.81800f),
        new Plant(SHORT,-0.56050f,-0.00000f,1.48301f,1.10634f,-2.81800f),
        new Plant(SHORT,1.14164f,-0.00000f,-8.51906f,1.04013f,-2.81800f),
        new Plant(TALL,10.45360f,0.00000f,-0.53218f,1.22768f,-0.62550f),
        new Plant(TALL,0.47917f,0.00000f,-10.49076f,1.08267f,-4.17063f),
        new Plant(TALL,11.39956f,0.00000f,-0.59642f,1.37826f,-1.33211f),
        new Plant(TALL,11.45367f,0.00000f,-1.59609f,1.40223f,-1.90928f),
        new Plant(TALL,-5.52496f,1.00000f,-2.64574f,1.00314f,-1.41245f),
        new Plant(TALL,10.34609f,0.00000f,8.03129f,1.34088f,-0.88379f),
        new Plant(TALL,-3.20856f,-0.00000f,-0.39306f,1.19410f,-3.01398f),
        new Plant(TALL,-2.26456f,-0.00000f,-0.78865f,1.19121f,-4.45194f),
        new Plant(TALL,-1.84815f,-0.00000f,1.64449f,1.35908f,-2.00305f),
        new Plant(BLUET,7.52559f,0.00000f,-10.49038f,1.00000f,-1.51446f),
        new Plant(BLUET,-2.40363f,0.00000f,-8.38663f,1.00000f,-4.21033f),
        new Plant(BLUET,8.57641f,0.50000f,-0.43172f,1.00000f,-2.33421f),
        new Plant(BLUET,-0.55730f,0.00000f,-1.77561f,1.00000f,-0.31620f),
        new Plant(BLUET,7.45754f,0.00000f,-9.19816f,1.00000f,-2.25540f),
        new Plant(BLUET,12.40087f,0.00000f,1.56263f,1.00000f,-0.51100f),
        new Plant(BLUET,8.43460f,0.00000f,6.58432f,1.00000f,-5.32748f),
        new Plant(BLUET,9.12568f,0.00000f,8.85404f,1.00000f,-4.22106f),
        new Plant(BLUET,12.47912f,0.00000f,-5.49905f,1.00000f,-0.18676f),
        new Plant(BLUET,3.49433f,0.00000f,9.51246f,1.00000f,-3.40521f),
        new Plant(BLUET,-6.37728f,0.00000f,5.33553f,1.00000f,-5.44618f),
        new Plant(BLUET,-5.53074f,0.00000f,4.37816f,1.00000f,-1.21878f),
        new Plant(BLUET,-6.51804f,0.00000f,-6.50418f,1.00000f,-5.48683f),
        new Plant(CORNFLOWER,12.72753f,0.00000f,0.51524f,1.00000f,-5.54186f),
        new Plant(CORNFLOWER,10.48533f,0.00000f,-7.50577f,1.00000f,0.04123f),
        new Plant(CORNFLOWER,10.50417f,0.00000f,-8.34945f,1.00000f,-1.32386f),
        new Plant(CORNFLOWER,9.52404f,0.50000f,-8.55362f,1.00000f,-2.54341f),
        new Plant(TULIP,-5.41506f,1.00000f,-4.46489f,1.00000f,-0.26462f),
        new Plant(TULIP,-4.46077f,1.00000f,-3.50728f,1.00000f,0.27613f),
        new Plant(TULIP,12.54605f,0.00000f,-4.40336f,1.00000f,-3.04255f),
        new Plant(TULIP,11.59708f,0.00000f,-3.39642f,1.00000f,-1.65866f)
    };
    // First party preview pivot, before the seated pose shifts back.
    static final float SEAT_X=2.641801f, SEAT_Z=-6.650527f;
    // Row indices include Back. Only the larger first label needs an offset.
    static int menuY(int top,int row,int index){
        return top+index*row-(index==0?row/4:0);
    }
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
                +1.24f*(float)Math.sin(Math.PI*arc);
    }
    static float entranceZ(float path){
        return SEAT_Z+10*(1-path);
    }
    static float height(int x,int z){
        int i=z-BACK,j=x-LEFT;
        if(i<0||i>=HEIGHT.length||j<0||j>=HEIGHT[i].length())return -1;
        char c=HEIGHT[i].charAt(j);
        return c=='.'?-1:(c-'0')*.5f;
    }
}
