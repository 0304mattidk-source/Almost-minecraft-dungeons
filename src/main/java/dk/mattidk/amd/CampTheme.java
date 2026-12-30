package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Draw in GUI units, retaining the original widget hit boxes, icons and text. */
public final class CampTheme {
    public static boolean skin(DrawContext g,Identifier id,int x,int y,int w,int h){
        if(!Options.BUTTONS.on())return false;
        String path=id.getPath();
        if(!id.getNamespace().equals("minecraft") || !path.startsWith("widget/"))return false;
        boolean hot=path.endsWith("_highlighted");
        switch(path){
            case "widget/button","widget/button_highlighted","widget/button_disabled",
                 "widget/tab","widget/tab_highlighted","widget/tab_selected","widget/tab_selected_highlighted" ->
                face(g,x,y,w,h,hot,path.contains("selected"),path.endsWith("_disabled"));
            case "widget/slider","widget/slider_highlighted" -> {
                face(g,x,y,w,h,hot,false,false);
                g.fill(x+4,y+h-5,x+w-4,y+h-3,hot?0xffbe803b:0xff4a7285);
            }
            case "widget/slider_handle","widget/slider_handle_highlighted","widget/scroller" -> {
                g.fill(x,y+1,x+w,y+h-1,0xff080e19);
                g.fill(x+1,y+2,x+w-1,y+h-2,hot?0xffffda82:0xffc28a49);
                g.fill(x+1,y+2,x+w-1,y+3,0xffffefb9);
                g.fill(x+w/2-1,y+h/2-3,x+w/2+1,y+h/2+3,0xff795232);
            }
            case "widget/text_field","widget/text_field_highlighted" -> inset(g,x,y,w,h,hot);
            case "widget/checkbox","widget/checkbox_selected","widget/checkbox_highlighted","widget/checkbox_selected_highlighted" -> {
                inset(g,x,y,w,h,hot);
                if(path.contains("selected"))CampScreen.diamond(g,x+w/2,y+h/2,Math.min(w,h)/4,0xffffbb51);
            }
            default -> {return false;}
        }
        return true;
    }

    public static void inset(DrawContext g,int x,int y,int w,int h,boolean hot){
        g.fill(x,y,x+w,y+h,0xef060e1d);
        g.drawBorder(x,y,w,h,hot?0xffce9046:0xff48627b);
        g.fill(x+2,y+h-2,x+w-2,y+h-1,hot?0xffffcc69:0xff253957);
    }

    public static void face(DrawContext g,int x,int y,int w,int h,boolean hot,boolean pressed,boolean disabled){
        int r=x+w,b=y+h;
        int line=disabled?0xff394152:hot||pressed?0xffffbd53:0xff947654;
        int top=disabled?0xef192233:pressed?0xff87441d:hot?0xff693918:0xee243952;
        int bottom=disabled?0xef0f1522:pressed?0xff542511:hot?0xff331d1b:0xf10b162a;
        g.fill(x+2,y,r-2,b,0xff050919);
        g.fill(x,y+2,r,b-2,0xff050919);
        g.fillGradient(x+2,y+2,r-2,b-2,top,bottom);
        g.fill(x+3,y+1,r-3,y+2,line);
        g.fill(x+3,b-3,r-3,b-2,disabled?0xff222c39:hot||pressed?0xffd57a22:0xff40536b);
        for(int edge:new int[]{x+1,r-2}){
            g.fill(edge,y+3,edge+1,b-3,line);
            int corner=edge==x+1?edge+1:edge-1;
            g.fill(corner,y+2,corner+1,y+3,line);
            g.fill(corner,b-4,corner+1,b-3,line);
        }
        if(!disabled && w>=80 && h>=16){
            for(int edge:new int[]{x+6,r-7})
                CampScreen.diamond(g,edge,b-3,1,hot?0xffffdf83:0xffb69765);
        }
    }
}
