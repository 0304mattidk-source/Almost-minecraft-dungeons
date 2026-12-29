package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import static dk.mattidk.amd.Options.*;
import static org.lwjgl.glfw.GLFW.*;

final class OptionsScreen extends Screen {
    OptionsScreen() { super(Text.literal("Almost Minecraft Dungeons")); }
    private static final Options[][] PAGES = {
        {ZOOM, ANGLE, ROTATION, SENSITIVITY, FADE, FADE_MS},
        {HIGHLIGHT, ACTIONS, ROLL, PARTICLES, DENSITY},
        {HUD, OFFSET, WIDTH, OPACITY, LEAVES, WATER}, {SHADERS, LIGHT, BLOOM, CONTACT, VIGNETTE, HAZE},
        {LAMPS, SHADOW, DUSK, HERO, QUALITY, SHADE},
        {SUN, RAYS, DAPPLE, FOG, SOFT}
    };
    private static final int GOLD = 0xffff8c35, WHITE = 0xfff1f8ff;
    private int tab, row;
    private boolean dragging;
    private int track() { return divider()-Math.min(126,span()/4); }
    private void slide(double x) {
        var o=current();
        if (o.max==1) return;
        double fraction=Math.clamp((x-track())/(divider()-48-track()),0,1);
        int value=o.min+o.step*(int)Math.round(fraction*(o.max-o.min)/o.step);
        if (value!=o.value) {
            o.value=value;
            Options.save();
        }
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        if (!dragging || button!=0) return false;
        slide(x);
        return true;
    }
    @Override public boolean mouseReleased(double x,double y,int button) {
        dragging=false;
        return super.mouseReleased(x,y,button);
    }
    private int left() { return Math.max(10, (width - 620)/2); }
    private int span() { return width - left()*2; }
    private int divider() { return left() + span()*64/100; }
    private int top() { return Math.max(40, height/2 - 80); }
    private int rows() { return Math.max(5,PAGES[tab].length); }
    private int step() { return Math.min(30,(height-78)/rows()); }
    private Text label(String id) { return Text.translatable("amd." + id); }
    private Options current() { return PAGES[tab][row]; }
    private void select(int page) { tab = Math.floorMod(page,PAGES.length); row = 0; }
    private void change(int d) {
        var o = current();
        o.adjust(o.max == 1 ? (o.on() ? -1 : 1) : d);
    }
    private void reset() {
        for (var o : PAGES[tab]) o.value = o.initial;
        Options.save();
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        switch (key) {
            case GLFW_KEY_TAB -> select(tab + (hasShiftDown() ? -1 : 1));
            case GLFW_KEY_DOWN -> row = (row+1)%PAGES[tab].length;
            case GLFW_KEY_UP -> row = Math.floorMod(row-1,PAGES[tab].length);
            case GLFW_KEY_LEFT -> change(-1);
            case GLFW_KEY_RIGHT, GLFW_KEY_ENTER, GLFW_KEY_SPACE -> change(1);
            case GLFW_KEY_R -> reset();
            default -> { return super.keyPressed(key,scan,mods); }
        }
        return true;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 0 && button != 1) return false;
        if (y < 29 && x >= left() && x < left()+span()) select((int)((x-left())*PAGES.length/span()));
        else if (y > height-26) {
            if (x >= left() && x < left()+82) close();
            else if (x > width-left()-116 && x<width-left()) reset();
        } else if (x >= left() && x <= divider()-8 && y >= top() && y < top()+step()*PAGES[tab].length) {
            row = (int)((y-top())/step());
            if (button==0 && current().max!=1 && x>=track()-5 && x<=divider()-43) {
                dragging=true;
                slide(x);
            } else if (x >= divider()-43 || current().max == 1 || button == 1)
                change(button == 1 ? -1 : 1);
        }
        return true;
    }

    // Draw in integral GUI pixels. A recessed control reverses the lit edges.
    private void panel(DrawContext g,int x,int y,int w,int h,int face,int light,int dark,boolean inset) {
        int upper=inset?dark:light, lower=inset?light:dark;
        g.fill(x+1,y,x+w-1,y+h,0xff040a12);
        g.fill(x,y+1,x+w,y+h-1,0xff040a12);
        g.fill(x+1,y+1,x+w-1,y+h-1,face);
        g.fill(x+1,y+1,x+w-1,y+2,upper);
        g.fill(x+1,y+2,x+2,y+h-2,upper);
        g.fill(x+1,y+h-3,x+w-1,y+h-1,lower);
        g.fill(x+w-2,y+2,x+w-1,y+h-2,lower);
    }

    private void button(DrawContext g,int x,int y,int w,int h,Text text,boolean hot,boolean pressed) {
        panel(g,x,y,w,h,pressed?0xffa24516:hot?0xff49748a:0xff2a4156,
            pressed?0xffffa542:hot?0xffb3eaf0:0xff65879d,pressed?0xff68230e:0xff122332,pressed);
        g.drawCenteredTextWithShadow(textRenderer,text,x+w/2,y+h/2-5+(pressed?1:0),pressed?0xffffefb8:WHITE);
    }

    private void slider(DrawContext g,Options o,int cy,int end,boolean sel) {
        int a=track(), b=divider()-48;
        int knob=a+(b-a)*(o.value-o.min)/(o.max-o.min);
        int color=sel?0xffffab38:0xff52c8c0;
        panel(g,a-4,cy-5,b-a+8,11,0xff0a1521,0xff465f73,0xff050d15,true);
        g.fill(a-1,cy-2,knob+1,cy+2,color);
        g.fill(a-1,cy-2,knob+1,cy-1,sel?0xffffe495:0xffa6fff2);
        for(int i=1;i<5;i++){
            int notch=a+(b-a)*i/5;
            g.fill(notch,cy+1,notch+1,cy+3,0x99061219);
        }
        panel(g,knob-5,cy-8,11,17,sel?0xffffd477:0xffc7dce5,0xffffffff,
              sel?0xffad5c1a:0xff647d90,sel&&dragging);
        for(int i=-1;i<=1;i+=2)g.fill(knob+i,cy-3,knob+i+1,cy+3,sel?0xffa86326:0xff677c91);
        panel(g,end-26,cy-8,29,17,0xff101e2b,0xff466179,0xff050a14,true);
        g.drawCenteredTextWithShadow(textRenderer,Integer.toString(o.value),end-12,cy-4,sel?0xffffd67f:WHITE);
    }

    private void toggle(DrawContext g,Options o,int cy,int end){
        panel(g,end-36,cy-8,39,17,o.on()?0xff118f70:0xff3d4656,
                o.on()?0xff41e3af:0xff8292a5,0xff071624,true);
        int x=o.on()?end-13:end-35;
        panel(g,x,cy-7,15,15,0xffdce9ef,0xffffffff,0xff788c9f,false);
        g.fill(x+6,cy-3,x+9,cy+2,0xff7c91a0);
        g.drawCenteredTextWithShadow(textRenderer,Text.translatable(o.on()?"options.on":"options.off"),
            end-56,cy-4,o.on()?0xff83ffce:0xffbbc6d8);
    }

    @Override public void render(DrawContext g,int mx,int my,float delta) {
        GuiArt.art(g,"sky",0,0,width,height);
        int l=left(), right=width-l, split=divider(), base=top(), h=step();
        g.fill(0,0,width,31,0xb4040913);
        for(int i=0;i<PAGES.length;i++){
            int a=l+span()*i/PAGES.length, b=l+span()*(i+1)/PAGES.length;
            button(g,a+1,4,b-a-2,23,label("tab"+i),mx>=a&&mx<b&&my<29,tab==i);
        }
        panel(g,l-3,base-4,split-l-2,rows()*h+6,0xff081524,0xff3e576d,0xff040a10,true);
        for(int i=0;i<PAGES[tab].length;i++){
            var o=PAGES[tab][i];
            int y=base+h*i, cy=y+h/2-1;
            boolean hot=mx>=l&&mx<split-8&&my>=y&&my<y+h, sel=row==i;
            panel(g,l,y,split-l-8,h-2,hot?0xff37546b:sel?0xff493328:0xff1a3043,
                sel?0xfffca344:0xff486477,sel?0xff973f19:0xff0d1d2b,false);
            if(sel) {
                g.drawBorder(l,y,split-l-8,h-2,GOLD);
                g.fill(l+3,cy-3,l+5,cy+4,GOLD);
                g.fill(l+5,cy-1,l+7,cy+2,0xffffda8f);
            }
            g.drawTextWithShadow(textRenderer,label(o.name()),l+10,cy-4,sel?0xffffdfac:WHITE);
            if(o.max==1) toggle(g,o,cy,split-16);
            else slider(g,o,cy,split-16,sel);
        }
        int x=split+3,w=right-x;
        panel(g,x,base-4,w,rows()*h+6,0xff0b1b2c,0xff536f81,0xff040b14,false);
        panel(g,x+5,base+2,w-10,23,0xff142b3e,0xff334d61,0xff06101b,true);
        g.drawCenteredTextWithShadow(textRenderer,label(current().name()),x+w/2,base+9,0xffffc067);
        g.drawTextWrapped(textRenderer,label(current().name()+".help"),x+11,base+33,w-22,0xffc9deea);
        int foot=base+rows()*h-15;
        for(int i=0;i<PAGES.length;i++) {
            int dx=x+w/2-22+i*10;
            g.fill(dx,foot,dx+5,foot+5,0xff020914);
            g.fill(dx+1,foot+1,dx+4,foot+4,i==tab?GOLD:0xff41617a);
        }
        g.fill(0,height-27,width,height,0xa0030810);
        button(g,l,height-24,82,21,label("back"),mx>=l&&mx<l+82&&my>height-26,false);
        button(g,right-116,height-24,116,21,label("reset"),mx>right-116&&mx<right&&my>height-26,false);
    }
}
