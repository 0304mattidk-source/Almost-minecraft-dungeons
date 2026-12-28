package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import static dk.mattidk.amd.Options.*;
import static org.lwjgl.glfw.GLFW.*;

final class OptionsScreen extends Screen {
    OptionsScreen() { super(Text.literal("Almost Minecraft Dungeons")); }
    private static final Options[][] PAGES = {
        {ZOOM, ANGLE, ROTATION, SENSITIVITY, FADE},
        {HIGHLIGHT, ACTIONS, ROLL, PARTICLES, DENSITY},
        {HOTBAR, HUD, OFFSET}, {LIGHT, HAZE, SHADE, WIDTH, OPACITY}
    };
    private static final int GOLD = 0xffff8c35, INK = 0xff08151f, WHITE = 0xfff1f8ff;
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
    private int step() { return Math.min(30,(height-78)/5); }
    private Text label(String id) { return AdventureBar.type(Text.translatable("amd." + id)); }
    private Options current() { return PAGES[tab][row]; }
    private void select(int page) { tab = Math.floorMod(page,4); row = 0; }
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
        if (y < 29 && x >= left() && x < left()+span()) select((int)((x-left())*4/span()));
        else if (y > height-26) {
            if (x < left()+82) close();
            else if (x > width-left()-116) reset();
        } else if (x >= left() && x <= divider()-8 && y >= top() && y < top()+step()*PAGES[tab].length) {
            row = (int)((y-top())/step());
            if (button==0 && current().max!=1 && x>=track()-3 && x<=divider()-45) {
                dragging=true;
                slide(x);
            } else if (x >= divider()-43 || current().max == 1 || button == 1)
                change(button == 1 || x < divider()-54 ? -1 : 1);
        }
        return true;
    }

    @Override public void render(DrawContext g, int mx, int my, float delta) {
        AdventureBar.art(g,"sky",0,0,width,height);
        g.fill(0,0,width,27,0xf4070a10);
        int l = left(), right = width-l, split = divider();
        for (int i=0;i<4;i++) {
            int a=l+span()*i/4, b=l+span()*(i+1)/4;
            if (tab==i) {
                g.fillGradient(a,0,b,27,0x00201808,0x8856311b);
                g.fill(a+4,25,b-4,27,GOLD);
            }
            g.drawCenteredTextWithShadow(textRenderer,label("tab"+i),(a+b)/2,10,i==tab ? WHITE : 0xff99aab3);
        }
        int base = top(), h = step();
        g.fill(split-5,base,split-3,base+h*5,0x70365b6c);
        g.fill(split-5,base+row*h,split-3,base+(row+1)*h,WHITE);
        for (int i=0; i<PAGES[tab].length; i++) {
            var o = PAGES[tab][i];
            int y = base+h*i, cy = y+h/2-5, end = split-15;
            boolean hover = mx>=l && mx<split-8 && my>=y && my<y+h;
            g.fill(l,y,split-9,y+h-2,hover ? 0x85456171 : 0x59041724);
            if (row==i) {
                g.fillGradient(l,y,split-9,y+h-2,0x646e3716,0x30160e09);
                g.drawBorder(l,y,split-9-l,h-2,GOLD);
                g.drawBorder(l+1,y+1,split-11-l,h-4,GOLD);
            }
            g.drawTextWithShadow(textRenderer,label(o.name()),l+7,cy,WHITE);
            if (o.max==1) {
                AdventureBar.art(g,o.on()?"on":"off",end-32,cy-2,32,12);
                g.drawCenteredTextWithShadow(textRenderer,AdventureBar.type(Text.translatable(o.on()?"options.on":"options.off")),end-50,cy,WHITE);
            } else {
                int start=track(), stop=split-48;
                int knob=start+(stop-start)*(o.value-o.min)/(o.max-o.min);
                g.fill(start,cy+2,stop,cy+6,0xff04111c);
                g.fill(start,cy+3,knob,cy+5,i==row?GOLD:0xff7fccde);
                g.fillGradient(knob-2,cy-2,knob+2,cy+10,WHITE,0xff8ca6b7);
                g.fillGradient(end-26,cy-3,end,cy+11,0xff476276,0xff1a3342);
                g.drawCenteredTextWithShadow(textRenderer,AdventureBar.type(Text.literal(Integer.toString(o.value))),end-13,cy,WHITE);
            }
        }
        g.fillGradient(split+4,base,right,base+5*h,0xa5061724,0xe3020710);
        g.fill(split+12,base+23,right-9,base+24,0x80548391);
        for (int a : new int[]{split+4,right-1}) for (int b : new int[]{base,base+5*h-1}) {
            g.fill(a-2,b-2,a+3,b+3,0xff79919a);
            g.fill(a-1,b-1,a+2,b+2,INK);
        }
        g.drawBorder(split+4,base,right-split-4,5*h,0xff375563);
        g.fill(split+4,base,split+21,base+2,GOLD);
        g.drawTextWithShadow(textRenderer,label(current().name()),split+12,base+10,0xffffbf72);
        g.drawTextWrapped(textRenderer,label(current().name()+".help"),split+12,base+29,right-split-19,0xffc6d9e3);
        g.fill(0,height-25,width,height,INK);
        g.drawTextWithShadow(textRenderer,label("back"),l,height-16,WHITE);
        g.drawTextWithShadow(textRenderer,label("reset"),right-textRenderer.getWidth(label("reset")),height-16,WHITE);
    }
}
