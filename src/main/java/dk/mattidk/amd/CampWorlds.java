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

    private void rebuild(){
        setFocused(null); clearChildren();
        if(choice!=null){
            action(left,height-40,pane,20,Text.translatable("amd.camp.cancel"),null,this::close,true);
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
    @Override public void close(){choice=null;client.setScreen(camp);}
    @Override public void renderBackground(DrawContext g,int mx,int my,float dt){}
    @Override public void render(DrawContext g,int mx,int my,float dt){
        camp.backdrop(g);
        int edge=left+pane+12;
        for(int x=0;x<edge;x+=2)g.fill(x,0,x+2,height,((int)(220*(1-Math.pow((double)x/edge,4)))<<24)|0x050b1a);
        int y=choice==null?top-20:height-78;
        if(Options.BUTTONS.on()){
            g.fill(left-10,y,left-9,CampScreen.railEnd(width,height),0x997e828e);
            CampScreen.diamond(g,left-10,CampScreen.railEnd(width,height),2,0xffbd945a);
        }
        if(choice==null){
            g.drawTextWithShadow(textRenderer,title.copy().formatted(Formatting.BOLD),left,y,0xffffc55b);
            if(status!=null||pending!=null)g.drawTextWithShadow(textRenderer,status==null?Text.literal("..."):Text.translatable(status),left,top+6,0xffeee6da);
        }else{
            long ms=Math.max(0,deadline-Util.getMeasuringTimeMs());
            g.drawTextWithShadow(textRenderer,(ms==0?Text.literal("LOADING..."):Text.translatable("amd.camp.wait",(ms+999)/1000)).formatted(Formatting.BOLD),left,y,0xffffc55b);
            g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(choice.getDisplayName(),pane),left,y+14,0xffffffff);
            g.fill(left,y+29,left+(int)(pane*ms/5000),y+31,0xffffbf49);
        }
        super.render(g,mx,my,dt);
    }
}
