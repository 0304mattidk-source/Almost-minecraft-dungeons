package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import static dk.mattidk.amd.Options.*;
import static org.lwjgl.glfw.GLFW.*;

final class OptionsScreen extends Screen {
    OptionsScreen() { super(Text.literal("Almost Minecraft Dungeons")); }
    private static final Options[][] PAGES = {
        {ZOOM, ANGLE, ROTATION, SENSITIVITY, FADE, FADE_MS},
        {HIGHLIGHT, ACTIONS, COMBO, ROLL, PARTICLES, DENSITY},
        {HUD, OFFSET, WIDTH, OPACITY, LEAVES, WATER}, {SHADERS, LIGHT, BLOOM, CONTACT, VIGNETTE, HAZE},
        {LAMPS, SHADOW, DUSK, HERO, QUALITY, SHADE},
        {SUN, RAYS, DAPPLE, FOG, SOFT, PROFILES},
        {SMOOTH, FOV, TINT, READY, PROMPT}, {PRESET,CLOUDS,WIND,FLICKER,GROUND,DUST},
        {CLEAR,FLOW,CAUSTICS,FOAM,SPLASH,DETAIL}, {JOINTS,IDLE,SHAKE,PULL,NIGHT,EMBERS}, {ENEMIES,BOSS}, {}
    };
    private final KeyBinding[] keys={AdventureClient.dash,AdventureClient.camera,AdventureClient.menu,
            AdventureClient.closer,AdventureClient.farther};
    private final float[] positions=new float[values().length];
    private final float[] hover=new float[6];
    private int tab,row;
    private boolean dragging,listening;
    private Text warning;
    private long clock,clicked;
    private int press;
    private static final int GOLD=0xffffae47, WHITE=0xfff1f8ff;
    private boolean keysPage(){return tab==PAGES.length-1;}
    private int count(){return keysPage()?keys.length:PAGES[tab].length;}
    private int left(){return Math.max(6,(width-590)/2);}
    private int span(){return width-left()*2;}
    private int split(){return left()+span()*66/100;}
    private int step(){return Math.min(34,(height-78)/6);}
    private int top(){return height/2-3*step();}
    private int end(){return split()-14;}
    private int start(){return end()-Math.min(158,(end()-left())/2+12);}
    private int track(){return start()+21;}
    private int stop(){return end()-57;}
    private Options current(){return PAGES[tab][row];}
    private Text label(String id){return Text.translatable("amd."+id);}
    private Text title(int i){return keysPage()?Text.translatable(keys[i].getTranslationKey()):label(PAGES[tab][i].name());}
    private float fraction(Options o){return (float)(o.value-o.min)/(o.max-o.min);}
    @Override protected void init(){
        for(var o:values()) positions[o.ordinal()]=fraction(o);
    }
    private void select(int page){
        tab=Math.floorMod(page,PAGES.length);
        row=0;
        warning=null;
        dragging=listening=false;
        java.util.Arrays.fill(hover,0);
    }
    private void slide(double x){
        var o=current();
        int val=o.min+o.step*(int)Math.round(Math.clamp((x-track())/(stop()-track()),0,1)*(o.max-o.min)/o.step);
        if(o.value!=val){o.value=val;Options.save();}
    }
    private void change(int d){
        if(keysPage()){ listening=true; warning=null; return; }
        var o=current();
        if(o==PRESET) Options.profile(Math.floorMod(o.value+d,4));
        else if(o==TINT) {o.value=Math.floorMod(o.value+d,Feedback.palette.length);Options.save();}
        else o.adjust(o.max==1?(o.on()?-1:1):d);
        clicked=System.nanoTime();press=d;
    }
    private void bind(InputUtil.Key input){
        listening=false;
        var target=keys[row];
        for(var other:client.options.allKeys) {
            if(other!=target && other.getBoundKeyTranslationKey().equals(input.getTranslationKey())){
                warning=Text.translatable("amd.conflict",Text.translatable(other.getTranslationKey()));
                return;
            }
        }
        client.options.setKeyCode(target,input);
        KeyBinding.updateKeysByCode();
        client.options.write();
        warning=null;
    }
    private void reset(){
        if(keysPage()){
            // Allow swapping our own keys back as a group, but never shadow another mod.
            for(var key:keys) for(var other:client.options.allKeys){
                if(!java.util.Arrays.asList(keys).contains(other)
                    && other.getBoundKeyTranslationKey().equals(key.getDefaultKey().getTranslationKey())){
                    warning=Text.translatable("amd.conflict",Text.translatable(other.getTranslationKey()));
                    return;
                }
            }
            for(var key:keys)key.setBoundKey(key.getDefaultKey());
            KeyBinding.updateKeysByCode();
            client.options.write();
            warning=null;
        }else{
            for(var o:PAGES[tab])o.value=o.initial;
            Options.save();
        }
    }

    @Override public boolean keyPressed(int key,int scan,int mods){
        if(listening) {
            if(key==GLFW_KEY_ESCAPE) listening=false;
            else bind(InputUtil.fromKeyCode(key,scan));
            return true;
        }
        dragging=false;
        warning=null;
        switch(key){
            case GLFW_KEY_TAB -> select(tab+(hasShiftDown()?-1:1));
            case GLFW_KEY_DOWN -> row=(row+1)%count();
            case GLFW_KEY_UP -> row=Math.floorMod(row-1,count());
            case GLFW_KEY_LEFT -> change(-1);
            case GLFW_KEY_RIGHT,GLFW_KEY_ENTER,GLFW_KEY_SPACE -> change(1);
            case GLFW_KEY_R -> reset();
            default -> {return super.keyPressed(key,scan,mods);}
        }
        return true;
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(!dragging||button!=0)return false;
        slide(x);return true;
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        dragging=false;
        return super.mouseReleased(x,y,button);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(listening){bind(InputUtil.Type.MOUSE.createFromCode(button));return true;}
        if(button!=0 && button!=1)return false;
        int right=left()+span();
        dragging=false;
        warning=null;
        if(y<30 && x>=left() && x<right)select((int)((x-left())*PAGES.length/span()));
        else if(y>=height-26){
            if(x>=left() && x<left()+82)close();
            else if(x>right-116 && x<=right)reset();
        }else if(x>=left() && x<split()-6 && y>=top() && y<top()+count()*step()){
            row=(int)((y-top())/step());
            if(!keysPage()&&current()==PRESET) change(button==1?-1:1);
            else if(keysPage()||current().max==1||button==1)change(button==1?-1:1);
            else if(current()==TINT){
                int cell=(end()-start())/6;
                if(x>=start() && x<start()+6*cell){
                    TINT.value=(int)((x-start())/cell);Options.save();
                }
            }else if(x>=start()){
                if(x<start()+16)change(-1);
                else if(x>=end()-16)change(1);
                else if(x<=stop()+6){dragging=true;slide(x);}
            }
        }
        return true;
    }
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
    private void fit(DrawContext g,Text text,int x,int y,int w,int color,boolean center){
        int size=textRenderer.getWidth(text);
        float scale=Math.min(1f,(float)w/Math.max(1,size));
        var m=g.getMatrices();m.push();
        m.translate(x+(center?(w-size*scale)*.5f:0),y-4*scale,0);
        m.scale(scale,scale,1);
        g.drawTextWithShadow(textRenderer,text,0,0,color);
        m.pop();
    }
    private void button(DrawContext g,int x,int y,int w,int h,Text txt,boolean hot,boolean down){
        panel(g,x,y,w,h,down?0xffa24516:hot?0xff49748a:0xff2a4156,
                down?GOLD:hot?0xffb3eaf0:0xff65879d,down?0xff68230e:0xff122332,down);
        if(down)g.fill(x+2,y+h-3,x+w-2,y+h-1,GOLD);
        fit(g,txt,x+3,y+h/2+(down?1:0),w-6,down?0xffffedbb:WHITE,true);
    }
    private void slider(DrawContext g,Options o,int cy,int mx,boolean hot,boolean sel){
        int a=track(),b=stop(),knob=a+Math.round((b-a)*positions[o.ordinal()]);
        int color=sel?GOLD:0xff50dcca;
        for(int d:new int[]{-1,1}){
            int x=d<0?start():end()-15;
            boolean held=sel && d==press && clock-clicked<125000000L;
            button(g,x,cy-8,15,17,Text.literal(d<0?"-":"+"),hot&&mx>=x&&mx<x+15,held);
        }
        panel(g,a-4,cy-5,b-a+8,11,0xff0a1521,0xff465f73,0xff050d15,true);
        g.fill(a-1,cy-2,knob+1,cy+3,color);
        g.fill(a-1,cy-2,knob+1,cy-1,sel?0xffffe495:0xffa6fff2);
        int n=Math.min((o.max-o.min)/o.step,Math.max(2,(b-a)/6));
        for(int i=1;i<n;i++){
            int notch=a+(b-a)*i/n;
            g.fill(notch,cy-2,notch+1,cy+3,0xaa08131e);
        }
        panel(g,knob-4,cy-8,9,17,sel?0xffffd477:0xffc7dce5,0xffffffff,
                sel?0xffad5c1a:0xff647d90,sel&&dragging);
        g.fill(knob,cy-3,knob+1,cy+3,0xff775233);
        panel(g,b+7,cy-8,32,17,0xff101e2b,0xff466179,0xff050a14,true);
        fit(g,Text.literal(Integer.toString(o.value)),b+9,cy,28,sel?0xffffd67f:WHITE,true);
    }
    private void toggle(DrawContext g,Options o,int cy){
        int x=end()-41;
        panel(g,x,cy-8,41,17,o.on()?0xff118f70:0xff62394a,
            o.on()?0xff41e3af:0xffcc7281,0xff071624,true);
        int knob=x+2+Math.round(22*positions[o.ordinal()]);
        panel(g,knob,cy-7,15,15,0xffdce9ef,0xffffffff,0xff788c9f,false);
        g.fill(knob+6,cy-3,knob+9,cy+2,0xff7c91a0);
        fit(g,Text.translatable(o.on()?"options.on":"options.off"),x-36,cy,32,o.on()?0xff83ffce:0xffffb1bf,true);
    }
    private void swatches(DrawContext g,int cy){
        int cell=(end()-start())/6;
        for(int i=0;i<6;i++){
            int x=start()+i*cell;
            g.fill(x,cy-8,x+cell-2,cy+8,0xff06101b);
            g.fill(x+2,cy-6,x+cell-4,cy+6,Feedback.palette[i]);
            if(TINT.value==i)g.drawBorder(x,cy-8,cell-2,16,WHITE);
        }
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        long now=System.nanoTime();
        float gain=(float)-Math.expm1(-(now-clock)*1.9e-8);
        clock=now;
        GuiArt.art(g,"sky",0,0,width,height);
        int l=left(),right=l+span(),h=step(),base=top();
        g.fill(0,0,width,31,0xc4040913);
        for(int i=0;i<PAGES.length;i++){
            int a=l+span()*i/PAGES.length,b=l+span()*(i+1)/PAGES.length;
            button(g,a+1,4,b-a-2,23,label("tab"+i),mx>=a&&mx<b&&my<29,tab==i);
        }
        panel(g,l-3,base-4,split()-l,6*h+6,0xff081524,0xff3e576d,0xff040a10,true);
        for(int i=0;i<count();i++){
            int y=base+h*i,cy=y+h/2-1;
            boolean hot=mx>=l&&mx<split()-6&&my>=y&&my<y+h,sel=row==i;
            hover[i]+=((hot||sel?1:0)-hover[i])*gain;
            int shift=Math.round(3*hover[i]);
            panel(g,l+shift,y,split()-l-6-shift,h-2,sel?0xff4b3329:hot?0xff35516a:0xff1a3043,
                sel?0xfffca344:0xff486477,sel?0xff973f19:0xff0d1d2b,false);
            if(sel)g.drawBorder(l+shift,y,split()-l-6-shift,h-2,GOLD);
            if(shift>0)g.fill(l,y+2,l+shift,y+h-4,sel?GOLD:0xff64e6d1);
            var o=keysPage()?null:PAGES[tab][i];
            int limit=keysPage()?end()-85:o.max==1?end()-76:start();
            fit(g,title(i),l+7+shift,cy,limit-l-12-shift,sel?0xffffdfac:WHITE,false);
            if(keysPage()){
                button(g,end()-83,cy-9,83,19,listening&&sel?Text.literal("..."):keys[i].getBoundKeyLocalizedText(),hot,listening&&sel);
            }else{
                int k=o.ordinal();
                positions[k]+=(fraction(o)-positions[k])*(sel&&dragging?1:gain);
                if(o==PRESET)button(g,start(),cy-9,end()-start(),19,label("preset"+o.value),hot,sel);
                else if(o.max==1)toggle(g,o,cy);
                else if(o==TINT)swatches(g,cy);
                else slider(g,o,cy,mx,hot,sel);
            }
        }
        int x=split()+3,w=right-x;
        panel(g,x,base-4,w,6*h+6,0xff0b1b2c,0xff536f81,0xff040a10,true);
        panel(g,x+5,base+2,w-10,23,0xff142b3e,0xff334d61,0xff06101b,true);
        fit(g,title(row),x+8,base+13,w-16,GOLD,true);
        Text help=warning!=null?warning:keysPage()?label(listening?"listen":"rebind"):label(current().name()+".help");
        g.drawTextWrapped(textRenderer,help,x+9,base+32,w-18,warning==null?0xffc9deea:0xffff9981);
        int foot=base+6*h-17;
        if(!keysPage()&&(current()==TINT||current()==READY||current()==HUD||current()==OFFSET)) {
            String key=AdventureClient.dash.getBoundKeyLocalizedText().getString();
            float scale=Math.min(1f,(w-8f)/Math.max(102,textRenderer.getWidth(key)+textRenderer.getWidth("2.0 s")+36));
            var matrices=g.getMatrices();
            matrices.push();
            matrices.translate(x+w/2,foot,0);
            matrices.scale(scale,scale,1);
            Feedback.meter(g,0,0,40-(clock/50000000%40),40,0,key);
            matrices.pop();
        }
        else for(int i=0;i<PAGES.length;i++){
            int dx=x+w/2-35+i*6;
            g.fill(dx,foot,dx+5,foot+5,i==tab?GOLD:0xff41617a);
        }
        g.fill(0,height-27,width,height,0xa0030810);
        button(g,l,height-24,82,21,label("back"),mx>=l&&mx<l+82&&my>height-26,false);
        button(g,right-116,height-24,116,21,label("reset"),mx>right-116&&mx<right&&my>height-26,false);
    }
}
