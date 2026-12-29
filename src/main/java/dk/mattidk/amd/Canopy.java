package dk.mattidk.amd;

import java.util.Random;

/** Two overlapping layers of leaf silhouettes. Each texel points to its twig,
 * so a leaf can project beyond the block supporting it, in either direction. */
final class Canopy {
    static final int SIZE=512;
    private static final int SCALE=SIZE/8;

    static byte[] make() {
        var random=new Random(87311);
        byte[] tile=new byte[SIZE*SIZE*4];
        for(int layer=0;layer<2;layer++) for(int i=0;i<465;i++) {
            int x=random.nextInt(SIZE), y=random.nextInt(SIZE);
            double angle=random.nextDouble()*2*Math.PI;
            double size=SCALE*(.25+.23*random.nextDouble());
            for(int j=-1;j<=1;j++) {
                double a=angle+j*(.76+random.nextDouble()*.52);
                double length=size*(j==0?1:.72);
                draw(tile,layer*2,x,y,a,length,length*(.19+.13*random.nextDouble()));
            }
        }
        return tile;
    }

    private static void draw(byte[] tile,int layer,int x,int y,double a,double len,double width) {
        double cs=Math.cos(a), sn=Math.sin(a);
        for(int j=-(int)len;j<=len;j++) for(int i=-(int)len;i<=len;i++) {
            double u=(i*cs+j*sn)/len;
            if(u<=0 || u>=1) continue;
            double v=j*cs-i*sn;
            double curve=4*u*(1-u);
            if(Math.abs(v-width*.23*curve)>width*curve*(1.3-.64*u)) continue;
            int k=4*(Math.floorMod(y+j,SIZE)*SIZE+Math.floorMod(x+i,SIZE))+layer;
            tile[k]=(byte)(128-i*4);
            tile[k+1]=(byte)(128-j*4);
        }
    }
}
