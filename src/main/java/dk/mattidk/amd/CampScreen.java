package dk.mattidk.amd;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.Formatting;

public final class CampScreen extends Screen {
    private final Screen parent;
    private static final CampScene scene = new CampScene();
    private static final long dawn = Util.getMeasuringTimeMs();

    public static void panorama(DrawContext g,int width,int height){
        long now=Util.getMeasuringTimeMs();
        if(arrival<0 && (entered || Options.EARLY_SKIN.on()))arrival=now;
        CampSounds.frame(now,arrival);
        drawCamp(g,width,height,arrival<0?-1:(now-arrival)*.001f);
    }
    private static void drawCamp(DrawContext g,int width,int height,float actorTime){
        scene.render(g,width,height,(Util.getMeasuringTimeMs()-dawn)*.001f,actorTime);
        g.fillGradient(0,height/2,width,height,0x0002020e,0x65040512);
    }
    static int cancelHeight(int height){return Math.clamp(height/19,16,28);}
    static int railEnd(int height){
        int h=cancelHeight(height);
        return height-height/8+h/2;
    }
    private static long arrival=-1;
    private static boolean entered;
    static int left(int width){return Math.max(18,width/20);}
    static int menuTop(int width,int height){return railEnd(height)-5*spacing(width,height)-4;}
    public static int spacing(int width,int height){return Math.max(15,Math.min(height/16,width/24));}
    public static void rail(DrawContext g,int width,int height){
        rail(g,width,height,menuTop(width,height)-spacing(width,height)/2,width/3);
    }
    // Keep the countdown corner fixed, extending only the arms for longer lists.
    static void rail(DrawContext g,int width,int height,int top,int length){
        int x=left(width)-10,end=railEnd(height);
        int right=Math.min(width-1,left(width)+length);
        int fade=Math.max(9,spacing(width,height)*2);
        int start=Math.max(0,top-fade/2);
        int solid=Math.min(end-3,start+fade);
        g.fillGradient(x,start,x+1,solid,0x007e828e,0x997e828e);
        g.fill(x,solid,x+1,end-2,0x997e828e);
        int last=right-Math.min(fade,(right-x)/2);
        g.fill(x+3,end,last,end+1,0x997e828e);
        for(int i=last;i<right;i++){
            int alpha=153*(right-i)/(right-last);
            g.fill(i,end,i+1,end+1,(alpha<<24)|0x7e828e);
        }
        diamond(g,x,end,2,0xff858085);
        diamond(g,x,end,1,0xff24232b);
    }
    private static final net.minecraft.util.Identifier FONT=net.minecraft.util.Identifier.of("almost_minecraft_dungeons","camp");
    static Text heading(Text label){
        if(!Options.BUTTONS.on())return label;
        return label.copy().styled(style->style.withFont(FONT).withBold(false));
    }

    public CampScreen(Screen parent) {
        super(Text.translatable("amd.camp.title"));
        this.parent=parent;
        entered=true;
    }

    @Override protected void init(){
        option(0,"play",b->client.setScreen(new CampWorlds(this)));
        option(1,"new",b->CreateWorldScreen.create(client,this));
        option(2,"options",b->client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(this,client.options)));
        option(3,"back",b->close());
    }
    private void option(int i,String key,ButtonWidget.PressAction action){
        Text label=Text.translatable("amd.camp."+key).formatted(Formatting.BOLD);
        if(!Options.BUTTONS.on()){
            addDrawableChild(ButtonWidget.builder(label,action).dimensions(width/2-100,height/2-48+i*24,200,20).build());
            return;
        }
        addDrawableChild(menuButton(textRenderer,width,height,4,i,label,action));
    }
    public static ButtonWidget menuButton(net.minecraft.client.font.TextRenderer textRenderer,int w,int h,
                                          int count,int i,Text message,ButtonWidget.PressAction action){
        Text label=heading(message);
        int row=spacing(w,h),x=left(w),y=menuTop(w,h);
        int top=CampLayout.menuY(y+(5-count)*row,row,i);
        return new ButtonWidget(x-5,top,count==4?w/4:w/3,row,label,action,supplier->supplier.get()){
            @Override protected void renderWidget(DrawContext g,int mx,int my,float delta){
                boolean hot=active && isSelected();
                float size=Math.min((float)(width-10)/textRenderer.getWidth(label),row*(i==0?.096f:.066f));
                int cy=getY()+row/2;
                int left=getX()+5;
                if(hot) {
                    for(int j=0;j<width;j+=2)g.fill(getX()+j,getY(),getX()+j+2,getY()+row-1,
                        ((width-j)*100/width<<24)|0x77431b);
                    diamond(g,left-10,cy,3,0xffffbf49);
                }
                var m=g.getMatrices();
                m.push();
                m.translate(left+(hot?2:0),cy-size*4,0);
                m.scale(size,size,1);
                g.drawTextWithShadow(textRenderer,label,0,0,!active?0xff848896:hot?0xffffca65:i==0?0xfffff2da:0xffd5dbe7);
                m.pop();
            }
        };
    }
    static void diamond(DrawContext g,int x,int y,int r,int color){
        for(int i=-r;i<=r;i++){
            int h=r-Math.abs(i);
            g.fill(x-h,y+i,x+h+1,y+i+1,color);
        }
    }
    @Override public void close(){ client.setScreen(parent); }
    @Override public void renderBackground(DrawContext g,int mx,int my,float delta){}
    @Override public void render(DrawContext g,int mx,int my,float delta){
        backdrop(g);
        menu(g,mx,my,delta);
    }
    void backdrop(DrawContext g){
        if(Options.CAMP.on())panorama(g,width,height);
        else renderPanoramaBackground(g,0);
    }
    private void menu(DrawContext g,int mx,int my,float delta){
        if(Options.BUTTONS.on())rail(g,width,height);
        String name=client.getSession().getUsername();
        int w=textRenderer.getWidth(name);
        int badge=width-w-26;
        g.fill(badge-6,9,width-10,27,0xc0080e24);
        g.fill(badge-6,26,width-10,27,0xff997039);
        diamond(g,badge+1,17,3,0xffffc452);
        g.drawTextWithShadow(textRenderer,name,badge+9,14,0xfffceccc);
        super.render(g,mx,my,delta);
    }
}
