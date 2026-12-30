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
        left=Math.max(16,width/24);
        pane=Math.min(235,width*38/100);
        slots=Math.max(1,(height-102)/30);
        top=(height-30*slots-52)/2;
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
        CampLoading.begin(artwork.join());
        artwork=null;
        client.createIntegratedServerLoader().start(id,()->client.setScreen(camp));
    }

    private void select(LevelSummary level){
        if(choice!=null)return;
        choice=level;
        String previous=CampLoading.previous;
        artwork=CompletableFuture.supplyAsync(()->LoadingArt.choose(CampLoading.FOLDER,previous),Util.getIoWorkerExecutor())
            .exceptionally(error->new LoadingArt("valley",null));
        if(!Options.COUNTDOWN.on()){deadline=0;rebuild();return;}
        deadline=Util.getMeasuringTimeMs()+5000;
        rebuild();
    }

    private void action(int x,int y,int w,int h,Text name,String info,Runnable press,boolean enabled){
        var b=new ButtonWidget(x,y,w,h,name,b0->press.run(),s->s.get()){
            @Override protected void renderWidget(DrawContext g,int mx,int my,float dt){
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
        b.active=enabled;
        addDrawableChild(b);
    }

    private void rebuild(){
        setFocused(null); clearChildren();
        if(choice!=null){
            action(left,height-40,pane,20,Text.translatable("amd.camp.cancel"),null,this::close,true);
            return;
        }
        int base=top+slots*30;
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
        action(left,base+3,pane,17,Text.translatable("amd.camp.new"),null,()->CreateWorldScreen.create(client,camp),true);
        action(left,base+20,pane,17,Text.translatable("amd.camp.manage"),null,()->client.setScreen(new SelectWorldScreen(camp)),true);
        action(left,base+37,pane,17,Text.translatable("amd.camp.back"),null,this::close,true);
        action(width-91,height-46,84,17,Text.translatable("amd.camp.art"),null,()->{
            CampLoading.ensureFolder();
            Util.getOperatingSystem().open(CampLoading.FOLDER);
        },true);
        action(width-91,height-28,84,17,timer(),null,()->{
            Options.COUNTDOWN.adjust(Options.COUNTDOWN.on()?-1:1);
            rebuild();
        },true);
    }
    private Text timer(){
        return Text.translatable("amd.camp.timer").append("  ").append(Text.translatable(Options.COUNTDOWN.on()?"options.on":"options.off"));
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
        g.fill(left-9,y,left-8,CampScreen.railEnd(width,height),0x99828c9a);
        CampScreen.diamond(g,left-9,CampScreen.railEnd(width,height),2,0xffbd945a);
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
