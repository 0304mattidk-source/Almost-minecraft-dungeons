package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Veil;
import net.minecraft.client.gl.ShaderStage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ShaderStage.class)
abstract class StageMixin {
    @ModifyVariable(method="load", at=@At("STORE"), index=5)
    private static String amd$terrain(String source, ShaderStage.Type type, String name) {
        if (!Veil.VANILLA || !Veil.terrain(name)) return source;
        String main="void main() {";
        if (type==ShaderStage.Type.VERTEX) {
            if(name.equals("rendertype_translucent"))source=source.replace("gl_Position = ProjMat",Veil.WAVES+"gl_Position = ProjMat");
            return source.replace(main,Veil.VERTEX);
        }
        if (name.equals("rendertype_solid")) Veil.supported=source.contains(main);
        return source.contains(main) ? source.replace(main,Veil.FRAGMENT)+Veil.FINISH : source;
    }
}
