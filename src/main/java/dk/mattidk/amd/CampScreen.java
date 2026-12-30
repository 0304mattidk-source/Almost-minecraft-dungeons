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
        drawCamp(g,width,height,-1);
    }
    private static void drawCamp(DrawContext g,int width,int height,float actorTime){
        scene.render(g,width,height,(Util.getMeasuringTimeMs()-dawn)*.001f,actorTime);
        g.fillGradient(0,height/2,width,height,0x0002020e,0x65040512);
    }
    static int railEnd(int width,int height){
        return height-Math.max(16,Math.min(height/15,width/23))+4;
    }
    private final long arrival = Util.getMeasuringTimeMs();
    public static int spacing(int width,int height){return Math.max(16,Math.min(height/15,width/23));}
    public static void rail(DrawContext g,int width,int height,int count){
        int x=Math.max(18,width/20)-10,row=spacing(width,height);
        int end=railEnd(width,height);
        g.fill(x,height-(count+1)*row-row/3,x+1,end,0x997e828e);
        diamond(g,x,end,2,0xffbd945a);
    }

    public CampScreen(Screen parent) {
        super(Text.translatable("amd.camp.title"));
        this.parent=parent;
    }

    @Override protected void init(){
        option(0,"play",b->client.setScreen(new CampWorlds(this)));
        option(1,"new",b->CreateWorldScreen.create(client,this));
        option(2,"options",b->client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(this,client.options)));
        option(3,"back",b->close());
    }
    private void option(int i,String key,ButtonWidget.PressAction action){
        Text label=Text.translatable("amd.camp."+key).formatted(Formatting.BOLD);
        addDrawableChild(menuButton(textRenderer,width,height,4,i,label,action));
    }
    public static ButtonWidget menuButton(net.minecraft.client.font.TextRenderer textRenderer,int w,int h,
                                          int count,int i,Text label,ButtonWidget.PressAction action){
        int row=spacing(w,h),x=Math.max(18,w/20),y=h-(count+1)*row;
        int top=y+i*row+(i==0?-row/4:0);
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
        float seconds=(Util.getMeasuringTimeMs()-arrival)*.001f;
        drawCamp(g,width,height,seconds);
    }
    private void menu(DrawContext g,int mx,int my,float delta){
        rail(g,width,height,4);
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
