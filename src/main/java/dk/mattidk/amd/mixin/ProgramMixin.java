package dk.mattidk.amd.mixin;

import dk.mattidk.amd.Veil;
import dk.mattidk.amd.LocalLight;
import net.minecraft.client.gl.ShaderProgram;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderProgram.class)
abstract class ProgramMixin {
    @Unique private int amd$location=-2, amd$grid, amd$light, amd$center;
    @Unique private int amd$volume, amd$solids, amd$lamps, amd$mood;
    @Shadow public abstract int getGlRef();
    @Shadow public abstract String getName();

    @Inject(method="bind", at=@At("TAIL"))
    private void amd$veil(CallbackInfo ci) {
        if (amd$location==-2) {
            amd$location=Veil.terrain(getName())?GL20.glGetUniformLocation(getGlRef(),"amdVeil"):-1;
            if(amd$location>=0) {
                amd$volume=GL20.glGetUniformLocation(getGlRef(),"amdVolume");
                amd$solids=GL20.glGetUniformLocation(getGlRef(),"amdSolids");
                amd$lamps=GL20.glGetUniformLocation(getGlRef(),"amdLamps[0]");
                amd$mood=GL20.glGetUniformLocation(getGlRef(),"amdMood");
                amd$center=GL20.glGetUniformLocation(getGlRef(),"amdFocus");
                amd$grid=GL20.glGetUniformLocation(getGlRef(),"amdGrid");
                amd$light=GL20.glGetUniformLocation(getGlRef(),"amdLight");
            }
        }
        if(amd$location>=0) dk.mattidk.amd.Sun.bind(getGlRef(),false);
        if(amd$location>=0) LocalLight.bind(amd$volume,amd$solids,amd$lamps,amd$mood);
        if(amd$location>=0) Veil.bind(amd$location,amd$grid,amd$light,amd$center,getName().equals("rendertype_translucent"));
    }
}
