package dk.mattidk.amd;

import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.option.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Rebuilt for each screen so localized titles and registered settings are current. */
public final class SettingsIndex {
    public record Entry(String words, Supplier<ClickableWidget> make) {}
    private final List<Entry> all=new ArrayList<>();
    private final Screen parent;
    private final MinecraftClient client=MinecraftClient.getInstance();

    public SettingsIndex(Screen parent,List<ClickableWidget> original){
        this.parent=parent;
        for(var widget:original)if(widget instanceof ButtonWidget b && b.active && b.getWidth()==150){
            add(b.getMessage(),"",()->ButtonWidget.builder(b.getMessage(),ignored->b.onPress()).build());
        }
        var game=client.options;
        // Discover public option getters by type, independent of mapped method names.
        var seen=new LinkedHashSet<SimpleOption<?>>();
        for(var method:GameOptions.class.getMethods()){
            if(method.getParameterCount()!=0 || method.getReturnType()!=SimpleOption.class ||
                Modifier.isStatic(method.getModifiers()))continue;
            try {
                var option=(SimpleOption<?>)method.invoke(game);
                if(option!=null)seen.add(option);
            }catch(ReflectiveOperationException ignored){ /* A mod may expose a conditional option. */ }
        }
        for(var category:SoundCategory.values())seen.add(game.getSoundVolumeOption(category));
        for(var option:seen){
            Text name=Text.literal(option.toString());
            // These have screen-specific confirmation, restart or resolution handling.
            if(option==game.getGuiScale() || option==game.getGraphicsMode() || option==game.getMipmapLevels()){
                add(name,"",()->ButtonWidget.builder(name.copy().append("…"),b->
                    client.setScreen(new VideoOptionsScreen(parent,client,game))).build());
            }else if(option!=game.getTelemetryOptInExtra() && option!=game.getNarrator()){
                add(name,"",()->option.createWidget(game));
            }
        }
        for(var option:Options.values()){
            Text name=Text.translatable("amd."+option.name());
            String group=Text.translatable("amd.tab"+option.page.ordinal()).getString();
            add(name,group+" "+option.name()+" amd",()->ButtonWidget.builder(
                Text.literal("◆ ").formatted(Formatting.GOLD).append(name.copy().formatted(Formatting.WHITE)),
                b->client.setScreen(new OptionsScreen(parent,option))).build());
        }
        for(var key:game.allKeys)if(key.getTranslationKey().startsWith("key.amd.")){
            Text name=Text.translatable(key.getTranslationKey());
            add(name,Text.translatable("amd.tab"+Options.Page.KEYS.ordinal()).getString()+" "+key.getBoundKeyLocalizedText().getString(),
                ()->ButtonWidget.builder(name.copy().append("…"),b->{
                    var page=new OptionsScreen(parent,null);
                    client.setScreen(page);
                    page.showKey(key);
                }).build());
        }
        all.sort(Comparator.comparing(Entry::words));
    }

    private void add(Text name,String tags,Supplier<ClickableWidget> factory){
        all.add(new Entry((name.getString()+" "+tags).toLowerCase(Locale.ROOT),factory));
    }

    public List<Entry> find(String query){
        String q=query.strip().toLowerCase(Locale.ROOT);
        return all.stream().filter(e->e.words().contains(q))
            .sorted(Comparator.comparing(e->!e.words().startsWith(q))).toList();
    }
}
