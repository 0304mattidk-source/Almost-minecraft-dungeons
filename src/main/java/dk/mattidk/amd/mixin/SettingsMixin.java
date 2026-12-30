package dk.mattidk.amd.mixin;

import dk.mattidk.amd.SettingsIndex;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static org.lwjgl.glfw.GLFW.*;

@Mixin(OptionsScreen.class)
abstract class SettingsMixin extends Screen {
    protected SettingsMixin(Text title){super(title);}
    @Unique private TextFieldWidget amd$query;
    @Unique private ButtonWidget amd$mod;
    @Unique private SettingsIndex amd$index;
    @Unique private int amd$page;
    @Unique private final List<ClickableWidget> amd$original=new ArrayList<>();
    @Unique private final List<ClickableWidget> amd$results=new ArrayList<>();

    @Inject(method="init",at=@At("TAIL"))
    private void amd$init(CallbackInfo ci){
        String old=amd$query==null?"":amd$query.getText();
        amd$original.clear();
        amd$results.clear();
        for(var child:children()){
            if(child instanceof TextWidget t && t.getMessage().equals(getTitle()))t.visible=false;
            else if(child instanceof ClickableWidget widget && widget.visible)amd$original.add(widget);
        }
        amd$index=new SettingsIndex(this,amd$original);
        Text hint=Text.translatable("amd.searchAll");
        amd$query=addDrawableChild(new TextFieldWidget(textRenderer,0,5,190,20,hint));
        amd$query.setPlaceholder(hint);
        amd$query.setMaxLength(60);
        amd$query.setChangedListener(q->{amd$page=0;amd$updateResults();});
        amd$mod=addDrawableChild(ButtonWidget.builder(Text.translatable("amd.modSettings"),
            b->client.setScreen(new dk.mattidk.amd.OptionsScreen(this,null))).dimensions(0,5,112,20).build());
        amd$query.setText(old);
        amd$position();
    }

    @Inject(method="initTabNavigation",at=@At("TAIL"))
    private void amd$resize(CallbackInfo ci){
        if(amd$query!=null && children().contains(amd$query))amd$position();
    }

    @Unique private void amd$position(){
        amd$query.setX(width/2-154);
        amd$mod.setX(width/2+42);
        amd$updateResults();
    }

    @Unique private boolean amd$filtering(){return amd$query!=null && !amd$query.getText().isBlank();}
    @Unique private void amd$updateResults(){
        if(amd$results.contains(getFocused()))setFocused(amd$query);
        for(var w:amd$results)remove(w);
        amd$results.clear();
        boolean show=amd$filtering();
        for(var w:amd$original)w.visible=!show;
        if(!show)return;
        var found=amd$index.find(amd$query.getText());
        int rows=Math.max(1,(height-66)/24),perPage=2*rows;
        int pages=Math.max(1,(found.size()+perPage-1)/perPage);
        amd$page=Math.clamp(amd$page,0,pages-1);
        int start=amd$page*perPage;
        for(int i=0;i<perPage && start+i<found.size();i++){
            var w=found.get(start+i).make().get();
            w.setDimensionsAndPosition(150,20,width/2-154+(i%2)*158,34+(i/2)*24);
            amd$results.add(addDrawableChild(w));
        }
        if(found.isEmpty())amd$results.add(addDrawableChild(new TextWidget(width/2-150,46,300,17,Text.translatable("amd.empty"),textRenderer)));
        int y=height-27;
        amd$results.add(addDrawableChild(ButtonWidget.builder(Text.translatable("amd.clear"),
            b->{amd$query.setText("");setFocused(amd$query);}).dimensions(width/2-154,y,136,20).build()));
        amd$results.add(addDrawableChild(new TextWidget(width/2+32,y,88,20,Text.literal((amd$page+1)+" / "+pages),textRenderer)));
        for(int dir:new int[]{-1,1}){
            var nav=ButtonWidget.builder(Text.literal(dir<0?"<":">"),b->{amd$page+=dir;amd$updateResults();})
                .dimensions(width/2+(dir<0?0:124),y,30,20).build();
            nav.active=amd$page+dir>=0 && amd$page+dir<pages;
            amd$results.add(addDrawableChild(nav));
        }
    }

    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(!amd$filtering())return super.mouseScrolled(x,y,dx,dy);
        amd$page-=(int)Math.signum(dy);
        amd$updateResults();
        return true;
    }

    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==GLFW_KEY_F && hasControlDown()){setFocused(amd$query);return true;}
        if(key==GLFW_KEY_ESCAPE && amd$filtering()){amd$query.setText("");return true;}
        return super.keyPressed(key,scan,mods);
    }
}
