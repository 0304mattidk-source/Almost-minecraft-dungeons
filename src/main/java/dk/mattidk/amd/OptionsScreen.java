package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import static dk.mattidk.amd.Options.*;
import static org.lwjgl.glfw.GLFW.*;

public final class OptionsScreen extends Screen {
    private final Screen parent;
    OptionsScreen(){this(null,null);}
    public OptionsScreen(Screen parent,Options target){
        super(Text.literal("Almost Minecraft Dungeons"));
        this.parent=parent;
        if(target!=null){
            tab=target.page.ordinal();
            row=java.util.Arrays.asList(PAGES[tab]).indexOf(target);
        }
    }
    @Override public void close(){client.setScreen(parent);}
    private static final Options[][] PAGES=java.util.Arrays.stream(Options.Page.values())
        .map(page->java.util.Arrays.stream(values()).filter(o->o.page==page).toArray(Options[]::new))
        .toArray(Options[][]::new);
    private final KeyBinding[] keys=java.util.Arrays.stream(net.minecraft.client.MinecraftClient.getInstance().options.allKeys)
        .filter(key->key.getTranslationKey().startsWith("key.amd.")).toArray(KeyBinding[]::new);
    private final float[] positions=new float[values().length];
    private final float[] hover=new float[Math.max(keys.length,values().length)];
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
    private int nav(){return Math.min(115,span()/4);}
    private int content(){return left()+nav()+9;}
    private int navStep(){return Math.min(23,(height-60)/PAGES.length);}
    private int base(){return (height-navStep()*PAGES.length)/2;}
    private int step(){return Math.min(34,(navStep()*PAGES.length-44)/(filtering()?6:Math.max(6,count())));}
    private int top(){return base()+2;}
    private int end(){return left()+span()-6;}
    private int start(){return end()-Math.min(190,(end()-content())/2+12);}
    private TextFieldWidget search;
    private record Match(int page,int index,Text name){}
    private final ArrayList<Match> matches=new ArrayList<>();
    private int first,selected;
    private boolean filtering(){return !search.getText().isBlank();}
    private void find(String query){
        matches.clear();
        selected=first=0;
        String q=query.strip().toLowerCase(Locale.ROOT);
        if(q.isEmpty())return;
        for(int i=0;i<PAGES.length;i++){
            boolean key=i==PAGES.length-1;
            for(int j=0;j<(key?keys.length:PAGES[i].length);j++){
                var title=key?Text.translatable(keys[j].getTranslationKey()):label(PAGES[i][j].name());
                String words=title.getString()+" "+label("tab"+i).getString()+" "+
                    (key?keys[j].getBoundKeyLocalizedText().getString():PAGES[i][j].name());
                if(words.toLowerCase(Locale.ROOT).contains(q)) matches.add(new Match(i,j,title));
            }
        }
        if(matches.isEmpty()&&q.length()>=2)for(int i=0;i<PAGES.length-1;i++)for(int j=0;j<PAGES[i].length;j++){
            var o=PAGES[i][j];
            if(label(o.name()+".help").getString().toLowerCase(Locale.ROOT).contains(q))
                matches.add(new Match(i,j,label(o.name())));
        }
    }
    void showKey(KeyBinding key){
        select(PAGES.length-1);
        row=Math.max(0,java.util.Arrays.asList(keys).indexOf(key));
    }
    private void openResult(int index){
        if(index<0||index>=matches.size())return;
        var match=matches.get(index);
        select(match.page);
        row=match.index;
    }
    private int track(){return start()+21;}
    private int stop(){return end()-57;}
    private Options current(){return PAGES[tab][row];}
    private Text label(String id){return Text.translatable("amd."+id);}
    private Text title(int i){return keysPage()?Text.translatable(keys[i].getTranslationKey()):label(PAGES[tab][i].name());}
    private float fraction(Options o){return (float)(o.value-o.min)/(o.max-o.min);}
    @Override protected void init(){
        String old=search==null?"":search.getText();
        search=new TextFieldWidget(textRenderer,content()+22,base()-20,end()-content()-41,14,label("search"));
        search.setDrawsBackground(false);
        search.setMaxLength(48);
        search.setPlaceholder(label("search"));
        search.setChangedListener(this::find);
        search.setText(old);
        addSelectableChild(search);
        for(var o:values()) positions[o.ordinal()]=fraction(o);
    }
    private void select(int page){
        search.setText("");setFocused(null);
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
        if(o==ART_FOLDER){
            CampLoading.ensureFolder();
            net.minecraft.util.Util.getOperatingSystem().open(CampLoading.FOLDER);
            return;
        }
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
        if(key==GLFW_KEY_F&&hasControlDown()){setFocused(search);return true;}
        if(search.isFocused()||filtering()){
            if(key==GLFW_KEY_ESCAPE){select(tab);return true;}
            if(key==GLFW_KEY_ENTER||key==GLFW_KEY_KP_ENTER){openResult(selected);return true;}
            if((key==GLFW_KEY_DOWN||key==GLFW_KEY_UP)&&!matches.isEmpty()){
                selected=Math.floorMod(selected+(key==GLFW_KEY_DOWN?1:-1),matches.size());
                first=Math.clamp(first,Math.max(0,selected-5),selected);
                return true;
            }
            if(key!=GLFW_KEY_TAB)return search.keyPressed(key,scan,mods);
        }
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
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(!filtering())return false;
        first=Math.clamp(first-(int)Math.signum(dy),0,Math.max(0,matches.size()-6));
        selected=first;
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
        if(y>=base()-26&&y<base()-5&&x>=content()&&x<right){
            setFocused(search);
            if(x>end()-13||button==1)search.setText("");
            else search.mouseClicked(x,y,button);
            return true;
        }
        setFocused(null);
        int bottom=base()+navStep()*PAGES.length;
        if(x>=left()&&x<left()+nav()&&y>=base()&&y<bottom)
            select((int)((y-base())/navStep()));
        else if(y>=bottom+4 && y<bottom+26){
            if(x>=left()&&x<left()+73)close();
            else if(filtering())select(tab);
            else if(x>right-116&&x<=right)reset();
        }else if(filtering()){
            if(x>=content()&&x<right&&y>=top()&&y<top()+step()*6)
                openResult(first+(int)((y-top())/step()));
        }else if(x>=content()&&x<right&&y>=top()&&y<top()+count()*step()){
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
        if(BUTTONS.on())CampTheme.face(g,x,y,w,h,hot,down,false);
        else g.drawGuiTexture(net.minecraft.util.Identifier.ofVanilla(hot?"widget/button_highlighted":"widget/button"),x,y,w,h);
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
        int l=left(),right=l+span(),h=step(),y0=base(),bottom=y0+navStep()*PAGES.length;
        int x=content(),w=right-x;
        if(client.world==null)renderPanoramaBackground(g,delta);
        else GuiArt.art(g,"sky",0,0,width,height);
        g.fill(0,0,width,height,0xab07121c);
        fit(g,label("settings"),l+4,y0-16,nav()-7,WHITE,false);
        CampTheme.inset(g,x,y0-26,w,20,search.isFocused());
        g.fill(x,y0-7,right,y0-6,search.isFocused()?GOLD:0xff537082);
        g.drawBorder(x+7,y0-21,7,7,0xffa6c8cf);
        for(int i=0;i<4;i++)g.fill(x+13+i,y0-15+i,x+15+i,y0-14+i,0xffa6c8cf);
        search.render(g,mx,my,delta);
        if(filtering())fit(g,Text.literal("×"),end()-10,y0-16,10,WHITE,true);
        g.fill(l,y0,l+nav(),bottom,0xd90b1926);
        for(int i=0;i<PAGES.length;i++){
            int y=y0+i*navStep();
            boolean hot=mx>=l&&mx<l+nav()&&my>=y&&my<y+navStep();
            boolean active=!filtering()&&i==tab;
            if(active||hot)g.fill(l,y,l+nav(),y+navStep(),active?0xff293c49:0xff192e40);
            if(active)g.fill(l,y,l+3,y+navStep(),GOLD);
            fit(g,label("tab"+i),l+9,y+navStep()/2,nav()-13,active?GOLD:hot?WHITE:0xffadbfcb,false);
        }
        g.fill(x,y0,right,bottom,0xd5102231);
        int size=filtering()?Math.min(6,matches.size()-first):count();
        for(int i=0;i<size;i++){
            int y=top()+h*i,cy=y+h/2;
            boolean hot=mx>=x&&mx<right&&my>=y&&my<y+h,sel=filtering()?selected==first+i:row==i;
            hover[i]+=((hot||sel?1:0)-hover[i])*gain;
            if(sel||hot)g.fill(x,y,right,y+h,sel?0xff263c49:0xff1a3245);
            if(sel)g.fill(x,y+3,x+2,y+h-3,GOLD);
            int tx=x+6+Math.round(2*hover[i]);
            if(filtering()){
                var result=matches.get(first+i);
                fit(g,result.name,tx,cy,w-92,WHITE,false);
                fit(g,label("tab"+result.page),right-79,cy,75,0xff74cabc,true);
                continue;
            }
            var o=keysPage()?null:PAGES[tab][i];
            int limit=keysPage()?end()-85:o.max==1?end()-76:start();
            fit(g,title(i),tx,cy,limit-tx-3,sel?WHITE:0xffccdde6,false);
            if(keysPage()){
                button(g,end()-83,cy-9,83,19,listening&&sel?Text.literal("..."):keys[i].getBoundKeyLocalizedText(),hot,listening&&sel);
            }else{
                int k=o.ordinal();
                positions[k]+=(fraction(o)-positions[k])*(sel&&dragging?1:gain);
                if(o==ART_FOLDER)button(g,end()-72,cy-9,72,18,label("openFolder"),hot,sel);
                else if(o==PRESET)button(g,start(),cy-9,end()-start(),19,label("preset"+o.value),hot,sel);
                else if(o.max==1)toggle(g,o,cy);
                else if(o==TINT)swatches(g,cy);
                else slider(g,o,cy,mx,hot,sel);
            }
        }
        int foot=bottom-39;
        g.fill(x+6,foot,right-6,foot+1,0xff344a59);
        if(filtering()){
            if(matches.isEmpty())fit(g,label("empty"),x+8,top()+16,w-16,WHITE,false);
            else fit(g,Text.literal((first+1)+"–"+(first+size)+" / "+matches.size()),x+9,foot+18,w-16,WHITE,false);
        }else{
            Text help=warning!=null?warning:keysPage()?label(listening?"listen":"rebind"):label(current().name()+".help");
            boolean preview=!keysPage()&&(current()==TINT||current()==READY||current()==HUD||current()==OFFSET);
            int helpWidth=w-16;
            if(preview&&w>312){
                String key=AdventureClient.dash.getBoundKeyLocalizedText().getString();
                int mw=Math.max(102,textRenderer.getWidth(key)+textRenderer.getWidth("2.0 s")+36);
                if(w-mw>205){
                    helpWidth-=mw+9;
                    Feedback.meter(g,right-8-mw/2,foot+24,40-(clock/50000000%40),40,0,key);
                }
            }
            g.drawTextWrapped(textRenderer,help,x+8,foot+7,helpWidth,warning==null?0xffabc3d2:0xffff9981);
        }
        button(g,l,bottom+5,73,20,label("back"),mx>=l&&mx<l+73&&my>=bottom+5,false);
        button(g,right-116,bottom+5,116,20,label(filtering()?"clear":"reset"),mx>right-116&&mx<right&&my>=bottom+5,false);
    }
}
