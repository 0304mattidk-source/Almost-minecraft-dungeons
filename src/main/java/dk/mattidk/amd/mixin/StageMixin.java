package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Veil;
import net.minecraft.client.gl.ShaderStage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ShaderStage.class)
abstract class StageMixin {
    @ModifyVariable(method="load", at=@At("STORE"), index=5)
    private static String amd$terrain(String source, ShaderStage.Type type, String name) {
        if (type != ShaderStage.Type.FRAGMENT || !Veil.terrain(name)) return source;
        String patched = source.replace("void main() {", Veil.MAIN);
        if (name.equals("rendertype_solid")) Veil.supported = !patched.equals(source);
        return patched;
    }
}
