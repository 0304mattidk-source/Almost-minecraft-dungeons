package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import static dk.mattidk.amd.Options.*;
import static org.lwjgl.glfw.GLFW.*;

final class OptionsScreen extends Screen {
    OptionsScreen() { super(Text.literal("Almost Minecraft Dungeons")); }
    private static final Options[][] PAGES = {
        {ZOOM, ANGLE, ROTATION, SENSITIVITY},
        {HIGHLIGHT, ACTIONS, ROLL, PARTICLES, DENSITY},
        {HOTBAR, HUD, OFFSET}
    };
    private static final int GOLD = 0xffff8c35, INK = 0xff08151f, WHITE = 0xfff1f8ff;
    private int tab, row;
    private int left() { return Math.max(10, (width - 620)/2); }
    private int span() { return width - left()*2; }
    private int divider() { return left() + span()*64/100; }
    private int top() { return Math.max(40, height/2 - 80); }
    private int step() { return Math.min(30,(height-78)/5); }
    private Text label(String id) { return Text.translatable("amd." + id); }
    private Options current() { return PAGES[tab][row]; }
    private void select(int page) { tab = Math.floorMod(page,3); row = 0; }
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
        if (y < 29 && x >= left() && x < left()+span()) select((int)((x-left())*3/span()));
        else if (y > height-26) {
            if (x < left()+82) close();
            else if (x > width-left()-116) reset();
        } else if (x >= left() && x <= divider()-8 && y >= top() && y < top()+step()*PAGES[tab].length) {
            row = (int)((y-top())/step());
            if (x >= divider()-92 || current().max == 1 || button == 1)
                change(button == 1 || x < divider()-54 ? -1 : 1);
        }
        return true;
    }

    @Override public void render(DrawContext g, int mx, int my, float delta) {
        g.fillGradient(0,0,width,height,0xf0134251,0xfa030b16);
        g.fill(0,0,width,27,0xe1070a10);
        int l = left(), right = width-l, split = divider();
        for (int i=0;i<3;i++) {
            int a=l+span()*i/3, b=l+span()*(i+1)/3;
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
            g.fill(l,y,split-9,y+h-2,hover ? 0xb3456171 : 0x900a1d29);
            if (row==i) {
                g.drawBorder(l,y,split-9-l,h-2,GOLD);
                g.drawBorder(l+1,y+1,split-11-l,h-4,GOLD);
            }
            g.drawTextWithShadow(textRenderer,label(o.name()),l+7,cy,WHITE);
            if (o.max==1) {
                g.fill(end-33,cy-2,end,cy+10,o.on()?0xff008b68:0xff384249);
                int knob = end-(o.on()?11:32);
                g.fill(knob,cy-1,knob+10,cy+9,WHITE);
                g.drawCenteredTextWithShadow(textRenderer,Text.translatable(o.on()?"options.on":"options.off"),end-55,cy,WHITE);
            } else {
                g.fill(end-76,cy-2,end,cy+10,0xff3d5768);
                g.fill(end-76,cy+9,end-76+76*(o.value-o.min)/(o.max-o.min),cy+10,0xff6ed7e5);
                g.drawCenteredTextWithShadow(textRenderer,"−",end-68,cy,WHITE);
                g.drawCenteredTextWithShadow(textRenderer,"+",end-8,cy,WHITE);
                g.drawCenteredTextWithShadow(textRenderer,Integer.toString(o.value),end-38,cy,WHITE);
            }
        }
        g.fill(split+4,base,right,base+5*h,0xce04101b);
        g.drawBorder(split+4,base,right-split-4,5*h,0xff375563);
        g.fill(split+4,base,split+21,base+2,GOLD);
        g.drawTextWithShadow(textRenderer,label(current().name()),split+12,base+11,WHITE);
        g.drawTextWrapped(textRenderer,label(current().name()+".help"),split+12,base+29,right-split-19,0xffc6d9e3);
        g.fill(0,height-25,width,height,INK);
        g.drawTextWithShadow(textRenderer,label("back"),l,height-16,WHITE);
        g.drawTextWithShadow(textRenderer,label("reset"),right-textRenderer.getWidth(label("reset")),height-16,WHITE);
    }
}
