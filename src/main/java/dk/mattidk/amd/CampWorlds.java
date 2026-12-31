package dk.mattidk.amd;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.LevelStorageException;

final class CampWorlds extends Screen {
    private final CampScreen camp;
    private CompletableFuture<List<LevelSummary>> pending;
    private List<LevelSummary> worlds=List.of();
    private int first, slots, left, pane, top;
    private String status;
    private LevelSummary choice;
    private long deadline;
    private CompletableFuture<LoadingArt> artwork;

    CampWorlds(CampScreen camp){
        super(Text.translatable("amd.camp.worlds"));
        this.camp=camp;
    }

    @Override protected void init(){
        left=CampScreen.left(width);
        pane=Math.min(235,width*38/100);
        int bottom=CampScreen.menuTop(width,height)+CampLayout.menuRow(1,4)*CampScreen.spacing(width,height);
        slots=Math.max(1,(bottom-32)/30);
        top=bottom-30*slots;
        if(pending==null && status==null && worlds.isEmpty()){
            var storage=client.getLevelStorage();
            try { pending=storage.loadSummaries(storage.getLevelList()); }
            catch(LevelStorageException e){status="amd.camp.error";}
        }
        rebuild();
    }

    @Override public void tick(){
        if(pending!=null && pending.isDone()){
            try {
                worlds=pending.join();
                if(worlds.isEmpty())status="amd.camp.empty";
            } catch(java.util.concurrent.CompletionException e){status="amd.camp.error";}
            pending=null;
            rebuild();
        }
    }

    // Integrated startup can pump nested ticks. Run outside Screen.tick so Fabric retains its screen.
    void checkDeparture(){
        if(choice!=null && artwork.isDone() && Util.getMeasuringTimeMs()>=deadline)start();
    }

    private void start(){
        String id=choice.getName();
        choice=null;
        if(Options.LOADING.on())CampLoading.begin(artwork.join());
        else CampLoading.finish();
        artwork=null;
        client.createIntegratedServerLoader().start(id,()->client.setScreen(camp));
    }

    private void select(LevelSummary level){
        if(choice!=null)return;
        choice=level;
        String previous=CampLoading.previous;
        artwork=!Options.LOADING.on()?CompletableFuture.completedFuture(null):CompletableFuture.supplyAsync(()->LoadingArt.choose(CampLoading.FOLDER,previous),Util.getIoWorkerExecutor())
            .exceptionally(error->new LoadingArt("valley",null));
        if(!Options.COUNTDOWN.on()){deadline=0;rebuild();return;}
        deadline=Util.getMeasuringTimeMs()+5000;
        rebuild();
    }

    private void action(int x,int y,int w,int h,Text name,String info,Runnable press,boolean enabled){
        var b=new ButtonWidget(x,y,w,h,name,b0->press.run(),s->s.get()){
            @Override protected void renderWidget(DrawContext g,int mx,int my,float dt){
                if(!Options.BUTTONS.on()){
                    super.renderWidget(g,mx,my,dt);
                    return;
                }
                boolean hot=active&&isSelected();
                if(hot){
                    g.fill(x-4,y,x+w,y+h-1,0x684d321f);
                    CampScreen.diamond(g,x-8,y+h/2,2,0xffffbf49);
                }
                int color=!active?0xff9b9daf:hot?0xffffc55b:0xfff6ecda;
                var text=name.copy().formatted(Formatting.BOLD);
                g.drawTextWithShadow(textRenderer,net.minecraft.text.Text.literal(textRenderer.trimToWidth(text,w-4).getString()).formatted(Formatting.BOLD),x+1,y+(info==null?(h-8)/2:4),color);
                if(info!=null)g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(info,w-4),x+1,y+16,0xffacb9ce);
            }
        };
        if(info!=null && !Options.BUTTONS.on())
            b.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal(info)));
        b.active=enabled;
        addDrawableChild(b);
    }

    private int cancelHeight(){return Math.clamp(height/19,16,28);}
    private int cancelY(){return height-height/8-cancelHeight();}
    private void cancelButton(){
        Text label=Text.translatable("amd.camp.cancel").formatted(Formatting.BOLD);
        int h=cancelHeight(),y=cancelY();
        int w=Math.max(h*4,Math.round(textRenderer.getWidth(label)*.72f)+28);
        if(!Options.BUTTONS.on()){
            action(left,y,w,h,label,null,this::close,true);
            return;
        }
        addDrawableChild(new ButtonWidget(left,y,w,h,label,b->close(),s->s.get()){
            @Override protected void renderWidget(DrawContext g,int mx,int my,float dt){
                int x=getX(),top=getY(),right=x+w,bottom=top+h;
                boolean hot=isSelected();
                int outline=hot?0xffffda8a:0xff240f1a;
                g.fill(x-1,top+2,right+1,bottom+2,0x9103050b);
                g.fill(x,top-1,right,bottom+1,outline);
                g.fill(x-1,top,right+1,bottom,outline);
                g.fill(x,top,right,bottom,0xff682022);
                g.fill(x,top,right,bottom-2,hot?0xffdb5445:0xffae3934);
                g.fill(x+1,top,right-1,top+1,hot?0xffffa587:0xffe87d66);
                g.fill(x,top+1,x+1,bottom-2,0xffcd5a4a);
                int cy=top+(h-2)/2;
                int keyWidth=Math.max(15,h);
                int key=right-keyWidth-4;
                float scale=Math.min(h/19f,(key-x-8f)/textRenderer.getWidth(label));
                var m=g.getMatrices();
                m.push();
                m.translate((x+key-scale*textRenderer.getWidth(label))*.5f,cy-scale*4,0);
                m.scale(scale,scale,1);
                g.drawTextWithShadow(textRenderer,label,0,0,0xfffff9ee);
                m.pop();
                int half=Math.max(5,h/3);
                g.fill(key,cy-half,key+keyWidth,cy+half+1,0xff35171e);
                g.fill(key+1,cy-half+1,key+keyWidth-1,cy+half,0xffa7a5a7);
                g.fill(key+1,cy-half+1,key+keyWidth-1,cy+half-1,0xfff0ece9);
                float esc=(keyWidth-4f)/textRenderer.getWidth("ESC");
                m.push();
                m.translate(key+2,cy-4*esc,0);
                m.scale(esc,esc,1);
                g.drawText(textRenderer,"ESC",0,0,0xff211c25,false);
                m.pop();
            }
        });
    }

    private void rebuild(){
        setFocused(null); clearChildren();
        if(choice!=null){
            cancelButton();
            return;
        }

        for(int i=first;i<Math.min(worlds.size(),first+slots);i++){
            var level=worlds.get(i);
            String details=level.getDetails().getString();
            action(left,top+(i-first)*30,pane,29,Text.literal(level.getDisplayName()),
                level.getName()+" · "+details,()->select(level),level.isSelectable());
        }
        if(worlds.size()>slots){
            action(left+pane-44,top-21,18,18,Text.literal("▲"),null,()->scroll(-slots),first>0);
            action(left+pane-21,top-21,18,18,Text.literal("▼"),null,()->scroll(slots),first+slots<worlds.size());
        }
        footer(1,"new",()->CreateWorldScreen.create(client,camp));
        footer(2,"manage",()->client.setScreen(new SelectWorldScreen(camp)));
        footer(3,"back",this::close);
    }
    private void footer(int index,String key,Runnable press){
        Text label=Text.translatable("amd.camp."+key).formatted(Formatting.BOLD);
        if(Options.BUTTONS.on()){
            addDrawableChild(CampScreen.menuButton(textRenderer,width,height,4,index,label,b->press.run()));
        }else{
            int row=CampScreen.spacing(width,height);
            action(left,CampScreen.menuTop(width,height)+index*row,pane,row,label,null,press,true);
        }
    }
    private void scroll(int by){
        first=Math.clamp(first+by,0,Math.max(0,worlds.size()-slots));
        rebuild();
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(choice==null && dy!=0)scroll(dy>0?-1:1);
        return true;
    }
    @Override public void close(){
        choice=null;
        if(artwork!=null)artwork.cancel(false);
        artwork=null;
        client.setScreen(camp);
    }
    @Override public void renderBackground(DrawContext g,int mx,int my,float dt){}
    @Override public void render(DrawContext g,int mx,int my,float dt){
        camp.backdrop(g);
        if(choice==null){
            int edge=left+pane+12;
            for(int x=0;x<edge;x+=2)g.fill(x,0,x+2,height,((int)(220*(1-Math.pow((double)x/edge,4)))<<24)|0x050b1a);
            int y=top-20;
            if(Options.BUTTONS.on()){
                g.fill(left-10,y,left-9,CampScreen.railEnd(width,height),0x997e828e);
                CampScreen.diamond(g,left-10,CampScreen.railEnd(width,height),2,0xffbd945a);
            }
            g.drawTextWithShadow(textRenderer,title.copy().formatted(Formatting.BOLD),left,y,0xffffc55b);
            if(status!=null||pending!=null)g.drawTextWithShadow(textRenderer,status==null?Text.literal("..."):Text.translatable(status),left,top+6,0xffeee6da);
        }else{
            int h=cancelHeight(),y=cancelY(),end=y+h+h/2;
            long ms=Math.max(0,deadline-Util.getMeasuringTimeMs());
            Text wait=(ms==0?Text.literal("LOADING..."):Text.translatable("amd.camp.wait",(ms+999)/1000)).formatted(Formatting.BOLD);
            float scale=Math.min(h/12f,(float)pane/textRenderer.getWidth(wait));
            if(Options.BUTTONS.on()){
                int rail=left-10;
                g.fill(rail,y-h,rail+1,end-2,0x997e828e);
                g.fill(rail+2,end,left+4*h,end+1,0x997e828e);
                CampScreen.diamond(g,rail,end,2,0xff858085);
                CampScreen.diamond(g,rail,end,1,0xff24232b);
            }
            var m=g.getMatrices();
            m.push();
            m.translate(left,y-h,0);
            m.scale(scale,scale,1);
            g.drawTextWithShadow(textRenderer,wait,0,0,0xfffffbef);
            m.pop();
            g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(choice.getDisplayName(),pane),left,y-h-18,0xffdad6d1);
        }
        super.render(g,mx,my,dt);
    }
}
