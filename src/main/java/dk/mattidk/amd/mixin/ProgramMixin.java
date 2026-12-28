package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Veil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderProgram.class)
abstract class ProgramMixin {
    @Unique private int amd$location = -2;
    @Shadow public abstract int getGlRef();
    @Shadow public abstract String getName();

    @Inject(method="bind", at=@At("TAIL"))
    private void amd$veil(CallbackInfo ci) {
        if (amd$location == -2) amd$location = Veil.terrain(getName())
            ? GL20.glGetUniformLocation(getGlRef(),"amdVeil") : -1;
        if (amd$location < 0) return;
        var window = MinecraftClient.getInstance().getWindow();
        float h = window.getFramebufferHeight();
        GL20.glUniform4f(amd$location, window.getFramebufferWidth()*.5f,
            h*(.5f-.11f*Veil.radius), Veil.depth, h*Veil.radius);
    }
}
