package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Veil;
import net.minecraft.client.gl.ShaderProgram;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderProgram.class)
abstract class ProgramMixin {
    @Unique private int amd$location=-2, amd$grid, amd$light, amd$center;
    @Shadow public abstract int getGlRef();
    @Shadow public abstract String getName();

    @Inject(method="bind", at=@At("TAIL"))
    private void amd$veil(CallbackInfo ci) {
        if (amd$location==-2) {
            amd$location=Veil.terrain(getName())?GL20.glGetUniformLocation(getGlRef(),"amdVeil"):-1;
            if(amd$location>=0) {
                amd$center=GL20.glGetUniformLocation(getGlRef(),"amdFocus");
                amd$grid=GL20.glGetUniformLocation(getGlRef(),"amdGrid");
                amd$light=GL20.glGetUniformLocation(getGlRef(),"amdLight");
            }
        }
        if(amd$location>=0) Veil.bind(amd$location,amd$grid,amd$light,amd$center,getName().equals("rendertype_translucent"));
    }
}
