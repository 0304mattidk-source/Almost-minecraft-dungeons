package dk.mattidk.amd;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.Set;
import javax.imageio.ImageIO;

public class LoadingArtTest {
    private static void check(boolean test){
        if(!test)throw new AssertionError("Camp gallery selection");
    }
    public static void main(String[] args) throws Exception {
        var dir=Files.createTempDirectory("amd-gallery");
        try{
            var bad=dir.resolve("bad.png");
            Files.writeString(bad,"not a picture");
            String previous=null;
            for(int i=0;i<30;i++){
                var art=LoadingArt.choose(dir,previous);
                check(art.pixels()==null && Set.of("valley","canyon","fjord").contains(art.file()));
                check(!art.file().equals(previous));
                previous=art.file();
            }
            var image=new BufferedImage(32,18,BufferedImage.TYPE_INT_RGB);
            image.setRGB(1,1,0xffff6000);
            ImageIO.write(image,"PNG",dir.resolve("my art.PNG").toFile());
            var png=LoadingArt.choose(dir,"my art.PNG");
            check(png.pixels().getRGB(1,1)==0xffff6000);
            ImageIO.write(image,"JPEG",dir.resolve("second.jpeg").toFile());
            var jpg=LoadingArt.choose(dir,png.file());
            check(jpg.file().equals("second.jpeg") && jpg.pixels().getWidth()==32);
            check(LoadingArt.choose(dir,jpg.file()).file().equals(png.file()));
            Files.delete(dir.resolve(png.file()));
            Files.delete(dir.resolve(jpg.file()));
            check(LoadingArt.choose(dir,jpg.file()).pixels()==null);
        }finally{
            try(var contents=Files.list(dir)){
                for(var file:contents.toList())Files.delete(file);
            }
            Files.delete(dir);
        }
    }
}
