package dk.mattidk.amd;

import java.nio.file.*;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public final class CampLoading {
    static final Path FOLDER=FabricLoader.getInstance().getGameDir().resolve("almost-minecraft-dungeons/backgrounds");
    private static final Identifier CUSTOM=Identifier.of("almost_minecraft_dungeons","user_background");
    private static boolean active;
    private static Identifier texture;
    private static int imageWidth,imageHeight;
    static String previous;

    static void ensureFolder(){
        try{Files.createDirectories(FOLDER);}
        catch(IOException|SecurityException e){System.err.println("Cannot create backgrounds folder: "+e.getMessage());}
    }

    static void begin(LoadingArt art){
        finish();
        previous=art.file();
        if(art.pixels()==null){
            texture=Identifier.of("almost_minecraft_dungeons","textures/"+art.file()+".png");
            imageWidth=1672;
            imageHeight=941;
        }else{
            var image=art.pixels();
            imageWidth=image.getWidth();
            imageHeight=image.getHeight();
            var pixels=new NativeImage(imageWidth,imageHeight,false);
            int[] row=new int[imageWidth];
            for(int y=0;y<imageHeight;y++){
                image.getRGB(0,y,imageWidth,1,row,0,imageWidth);
                for(int x=0;x<imageWidth;x++){
                    int argb=row[x];
                    pixels.setColor(x,y,(argb&0xff00ff00)|((argb&255)<<16)|((argb>>16)&255));
                }
            }
            texture=CUSTOM;
            MinecraftClient.getInstance().getTextureManager().registerTexture(CUSTOM,new NativeImageBackedTexture(pixels));
        }
        active=true;
    }

    static void finish(){
        if(active && CUSTOM.equals(texture))MinecraftClient.getInstance().getTextureManager().destroyTexture(CUSTOM);
        active=false;
    }

    public static void draw(Screen screen,DrawContext g){
        if(!active || !Options.LOADING.on())return;
        if(screen instanceof CampScreen || screen instanceof TitleScreen || screen instanceof DisconnectedScreen){
            finish();
            return;
        }
        // Never obscure backup, version, recovery or datapack prompts.
        if(!(screen instanceof LevelLoadingScreen || screen instanceof DownloadingTerrainScreen ||
             screen.getClass()==MessageScreen.class))return;
        int w=screen.width,h=screen.height;
        float scale=Math.max((float)w/imageWidth,(float)h/imageHeight);
        int a=Math.round(imageWidth*scale),b=Math.round(imageHeight*scale);
        var m=g.getMatrices();
        m.push();
        m.translate(0,0,200);
        g.fill(0,0,w,h,0xff081626);
        g.drawTexture(texture,(w-a)/2,(h-b)/2,a,b,0,0,imageWidth,imageHeight,imageWidth,imageHeight);
        g.fillGradient(0,h*2/3,w,h,0x0003111a,0x9903111a);
        int p=Math.max(6,h/34),ink=0x94f0f7e9;
        g.drawBorder(p,p,w-2*p,h-2*p,ink);
        for(int x:new int[]{p,w-p-1})for(int y:new int[]{p,h-p-1}){
            g.drawBorder(x-2,y-2,5,5,ink);
            CampScreen.diamond(g,x,y,1,0xfffcf6cf);
        }
        long time=Util.getMeasuringTimeMs();
        var font=MinecraftClient.getInstance().textRenderer;
        float size=Math.max(1,h/275f);
        m.translate(w-3*p-12*size,h-3*p-8*size,0);
        m.scale(size,size,1);
        var label=Text.literal("LOADING"+".".repeat(1+(int)(time/360%3))).formatted(Formatting.BOLD);
        g.drawTextWithShadow(font,label,-font.getWidth(Text.literal("LOADING...").formatted(Formatting.BOLD))-12,-4,0xfffffbef);
        walker(g,time);
        m.pop();
    }

    // Continuous gait with swinging feet and a slight tilt through the spine.
    private static void walker(DrawContext g,long time){
        var m=g.getMatrices();
        double phase=(time%980)*Math.PI*2/980;
        float swing=(float)Math.sin(phase);
        m.push();
        m.translate(0,.9f*Math.cos(phase*2),0);
        m.scale(.061f,.061f,1);
        int white=0xfffffdf3;
        for(int side:new int[]{1,-1}){
            m.push();
            m.translate(side*26,94-13*side*swing,0);
            m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-side*(.10f+.73f*swing*swing)));
            int leg=side*swing>0?0xffd7dfdc:white;
            g.fill(-35,-29,35,100,leg);
            g.fill(-47,60,37,105,leg);
            m.pop();
        }
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(-.12f+.042f*swing));
        g.fill(-41,-105,41,123,white);
        m.translate(-17,-140,0);
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(.055f*swing));
        g.fill(-98,-80,98,80,white);
        int ink=0xff0c202a;
        g.fill(-97,-39,-79,-2,ink);
        g.fill(-54,-39,-34,-2,ink);
        g.fill(-79,-2,-54,44,ink);
        g.fill(-94,20,-79,74,ink);
        g.fill(-54,20,-39,74,ink);
        m.pop();
    }
}
