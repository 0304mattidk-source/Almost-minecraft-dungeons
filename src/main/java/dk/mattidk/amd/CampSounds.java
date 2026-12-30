package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.random.Random;

/** One soundscape shared by screens displaying the same camp. */
final class CampSounds {
    private static final Random random=Random.create();
    private static PositionedSoundInstance fire;
    private static long lastFrame, nextCrackle;
    private static int cue;
    // Alternating foot contact on the entrance path, then the seat and clothing.
    private static final int[] times={110,330,545,755,970,1185,1400,1615,1835,2055,2280,2510,2760,3030,4370,4470};

    private static PositionedSoundInstance play(SoundEvent event,float volume,float pitch){
        var sound=new PositionedSoundInstance(event.getId(),SoundCategory.AMBIENT,volume,pitch,
            random,false,0,SoundInstance.AttenuationType.NONE,0,0,0,true);
        MinecraftClient.getInstance().getSoundManager().play(sound);
        return sound;
    }

    static void frame(long now,long arrival){
        var client=MinecraftClient.getInstance();
        if(client.world!=null || client.getOverlay()!=null ||
            client.currentScreen instanceof net.minecraft.client.gui.screen.world.LevelLoadingScreen ||
            client.currentScreen instanceof net.minecraft.client.gui.screen.DownloadingTerrainScreen ||
            client.currentScreen instanceof net.minecraft.client.gui.screen.MessageScreen)return;
        lastFrame=now;
        if(now>=nextCrackle && (fire==null || !client.getSoundManager().isPlaying(fire))){
            fire=play(SoundEvents.BLOCK_CAMPFIRE_CRACKLE,.28f,.91f+random.nextFloat()*.16f);
            nextCrackle=now+1950;
        }
        if(arrival<0)return;
        long age=now-arrival;
        while(cue<times.length && age>=times[cue]){
            int i=cue++;
            if(age-times[i]>140)continue;
            if(i==times.length-2)play(SoundEvents.BLOCK_WOOD_STEP,.055f,.68f);
            else if(i==times.length-1)play(SoundEvents.BLOCK_WOOL_FALL,.048f,.8f);
            else play(SoundEvents.BLOCK_GRASS_STEP,.075f+(i%2)*.012f,.92f+random.nextFloat()*.16f);
        }
    }

    static void tick(MinecraftClient client){
        if(fire!=null && (client.world!=null || !Options.CAMP.on() || Util.getMeasuringTimeMs()-lastFrame>300)){
            client.getSoundManager().stop(fire);
            fire=null;
            nextCrackle=0;
        }
    }
}
