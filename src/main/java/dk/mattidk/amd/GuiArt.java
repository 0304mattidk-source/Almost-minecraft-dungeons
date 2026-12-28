package dk.mattidk.amd;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import java.util.HashMap;

public final class GuiArt {
    private static final HashMap<String,Identifier> ART = new HashMap<>();

    static void art(DrawContext g, String part, int x, int y, int w, int h) {
        var id = ART.computeIfAbsent(part, key ->
            Identifier.of("almost_minecraft_dungeons","textures/gui/"+key+".png"));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.drawTexture(id,x,y,0,0,w,h,w,h);
        RenderSystem.disableBlend();
    }

}
