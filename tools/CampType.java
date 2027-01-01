import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Original condensed capitals. Run "java tools/CampType.java" at repository root.
class CampType {
    // Eight bits across, eleven rows tall including the accent space.
    static final String[] glyphs={
        "fc cc cc cc fc cc cc cc", "f8 cc cc f8 cc cc cc f8",
        "fc c0 c0 c0 c0 c0 c0 fc", "f8 cc cc cc cc cc cc f8",
        "fc c0 c0 f8 c0 c0 c0 fc", "fc c0 c0 f8 c0 c0 c0 c0",
        "fc c0 c0 dc cc cc cc fc", "cc cc cc fc cc cc cc cc",
        "c0 c0 c0 c0 c0 c0 c0 c0", "7c 0c 0c 0c 0c 0c cc fc",
        "cc cc d8 f0 f8 d8 cc cc", "c0 c0 c0 c0 c0 c0 c0 fc",
        "c3 e7 ff db c3 c3 c3 c3", "cc ec ec fc dc dc cc cc",
        "fc cc cc cc cc cc cc fc", "fc cc cc cc fc c0 c0 c0",
        "fc cc cc cc cc dc fc 0c", "fc cc cc cc f8 d8 cc cc",
        "fc c0 c0 fc 0c 0c 0c fc", "fc 30 30 30 30 30 30 30",
        "cc cc cc cc cc cc cc fc", "cc cc cc cc cc cc 78 30",
        "c3 c3 c3 c3 db ff e7 c3", "cc cc 78 30 30 78 cc cc",
        "cc cc cc 78 30 30 30 30", "fc 0c 18 30 60 c0 c0 fc",
        "fc cc cc dc ec cc cc fc", "30 70 30 30 30 30 30 78",
        "fc 0c 0c fc c0 c0 c0 fc", "fc 0c 0c 7c 0c 0c 0c fc",
        "cc cc cc cc fc 0c 0c 0c", "fc c0 c0 fc 0c 0c 0c fc",
        "fc c0 c0 fc cc cc cc fc", "fc 0c 0c 18 30 30 30 30",
        "fc cc cc fc cc cc cc fc", "fc cc cc fc 0c 0c 0c fc",
        "ff d8 d8 df f8 d8 d8 df", "fc cc dc dc ec ec cc fc",
        "38 28 38 fc cc cc cc fc cc cc cc", "00 00 00 00 00 00 c0 c0"
    };
    public static void main(String[] args)throws Exception{
        var image=new BufferedImage(80,44,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<glyphs.length;i++){
            var rows=glyphs[i].split(" ");
            for(int j=0;j<rows.length;j++){
                int bits=Integer.parseInt(rows[j],16);
                for(int x=0;x<8;x++)if((bits & (128>>x))!=0)
                    image.setRGB(i%10*8+x,i/10*11+11-rows.length+j,0xffffffff);
            }
        }
        ImageIO.write(image,"png",new File("src/main/resources/assets/almost_minecraft_dungeons/textures/font/camp.png"));
    }
}
