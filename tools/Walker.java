import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

// Draw the supplied silhouette in its original coordinates with articulated feet.
class Walker {
    static void poly(Graphics2D g,int... points){
        Polygon p=new Polygon();
        for(int i=0;i<points.length;i+=2)p.addPoint(points[i],points[i+1]);
        g.fill(p);
    }
    public static void main(String[] args)throws Exception{
        BufferedImage image=new BufferedImage(512,768,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<16;i++){
            Graphics2D g=image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.translate(i%4*128+64,i/4*192+96);
            g.scale(.269,.269);
            double t=i*Math.PI/8, stride=Math.cos(t);
            g.translate(-206,-338+9*Math.cos(2*t));
            g.setColor(new Color(0xdad9d0));
            for(int side:new int[]{1,-1})for(int end:new int[]{-1,1}){
                Graphics2D foot=(Graphics2D)g.create();
                double step=side*end*stride;
                foot.translate(217+side*54+end*59,479-side*18+end*17);
                foot.rotate(-.43*step);
                foot.translate(0,-29*Math.max(0,side*end*Math.sin(t)));
                poly(foot,-64,-46,36,-46,68,-7,65,136,-43,139,-66,104);
                foot.dispose();
            }
            g.rotate(-.045*Math.sin(t),212,480);
            poly(g,98,293,306,274,333,444,264,523,133,494);
            g.rotate(.028*Math.sin(t),190,270);
            poly(g,56,110,189,32,329,105,331,265,195,345,57,270);
            g.setColor(new Color(0x12191c));
            poly(g,72,160,107,178,107,219,72,201);
            poly(g,142,197,177,215,177,255,142,237);
            poly(g,107,218,142,237,142,257,161,266,161,325,143,316,143,297,108,279,108,299,90,290,90,230,107,239);
            g.dispose();
        }
        ImageIO.write(image,"png",new File(args[0]));
    }
}
