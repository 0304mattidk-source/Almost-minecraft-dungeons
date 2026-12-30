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

    private static final int[] STEP={0,1,2,3,3,2,1,0,-1,-2,-3,-3,-2,-1};

    public static void draw(Screen screen,DrawContext g){
        if(!active)return;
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
        walker(g,(int)(time/78%STEP.length));
        m.pop();
    }

    // Pixel silhouette based on the supplied loading-screen still.
    private static void walker(DrawContext g,int frame){
        int step=STEP[frame],y=Math.abs(step)<2?1:0,c=0xfffffdf3;
        g.fill(-6,y-11,4,y-4,c);
        g.fill(-2,y-4,2,6,c);
        g.fill(-6,y-9,-5,y-7,0xff10212a);
        g.fill(-3,y-9,-2,y-7,0xff10212a);
        g.fill(-5,y-7,-3,y-5,0xff10212a);
        g.fill(-6,y-6,-5,y-4,0xff10212a);
        g.fill(-3,y-6,-2,y-4,0xff10212a);
        for(int side:new int[]{-1,1}){
            for(int i=0;i<4;i++){
                int x=side*(1+step*i/3);
                g.fill(x-2,4+i,x+2,6+i,c);
            }
            int x=side*(1+step);
            g.fill(x-3,8,x+2,step*side>0?9:10,c);
        }
    }
}
