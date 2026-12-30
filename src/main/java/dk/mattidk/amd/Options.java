package dk.mattidk.amd;

import java.util.Properties;
import java.nio.file.*;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public enum Options {
    CYCLE(75,0,100,5), PATCHES(40,0,100,5), DEPTH(65,0,100,5), REFLECT(55,0,100,5), SPHERE(1), DECOR(1),
    ENEMIES(0), BOSS(1), PRESET(1,0,3,1), CLOUDS(65,0,100,5), WIND(65,0,100,5), FLICKER(65,0,100,5), GROUND(45,0,100,5), DUST(1),
    CLEAR(45,0,85,5), FLOW(60,0,100,5), CAUSTICS(75,0,100,5), FOAM(1), SPLASH(1), DETAIL(2,1,4,1),
    JOINTS(1), IDLE(65,0,100,5), SHAKE(35,0,100,5), PULL(55,0,100,5), NIGHT(1), EMBERS(1),
    SMOOTH(40,0,100,5), FOV(5,0,12,1), PROFILES(85,0,100,5), TINT(0,0,5,1), COUNTDOWN(1), PROMPT(1), COMBO(1), READY(1),
    SHADERS(1), SUN(85,0,100,5), RAYS(85,0,100,5), DAPPLE(95,0,100,5), FOG(55,0,100,5),
    SOFT(65,0,100,5), QUALITY(2,1,3,1),
    LAMPS(90,0,100,5), SHADOW(85,0,100,5), DUSK(80,0,100,5), FOOT(0,0,100,5),
    LIGHT(80,0,100,5), HAZE(45,0,100,5), SHADE(45,0,100,5), WIDTH(3,1,6,1), OPACITY(15,5,45,5), FADE(1), FADE_MS(500,100,1500,50), LEAVES(1), WATER(1), ZOOM(6,2,16,1), ANGLE(48,20,80,2), ROTATION(0,-180,180,15),
    SENSITIVITY(35,5,150,5), HIGHLIGHT(1), ACTIONS(1), BLOOM(65,0,100,5), CONTACT(70,0,100,5), VIGNETTE(45,0,100,5),
    ROLL(1), PARTICLES(1), DENSITY(2,1,8,1), HUD(1), OFFSET(68,10,140,2);

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("amd-client.properties");
    final int initial, min, max, step;
    public int value;

    Options(int initial) { this(initial,0,1,1); }
    Options(int initial, int min, int max, int step) {
        this.initial = value = initial;
        this.min = min;
        this.max = max;
        this.step = step;
    }
    public boolean on() { return value != 0; }

    void adjust(int direction) {
        value = Math.clamp(value + step * direction, min, max);
        save();
    }
    static void load() {
        if (!Files.exists(FILE)) return;
        try (var in = Files.newInputStream(FILE)) {
            var props = new Properties();
            props.load(in);
            for (var option : values()) {
                try {
                    option.value = Math.clamp(Integer.parseInt(props.getProperty(option.name())), option.min, option.max);
                } catch (NumberFormatException ignored) { option.value = option.initial; }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Cannot read AMD settings: " + e);
        }
    }
    static void profile(int level) {
        PRESET.value=level;
        QUALITY.value=Math.min(3,level+1);
        DETAIL.value=level+1;
        RAYS.value=new int[]{0,85,90,100}[level];
        SHADOW.value=new int[]{0,85,95,100}[level];
        BLOOM.value=new int[]{0,65,75,90}[level];
        CAUSTICS.value=new int[]{0,75,90,100}[level];
        PATCHES.value=new int[]{0,40,55,70}[level];
        GROUND.value=new int[]{0,45,55,65}[level];
        CLOUDS.value=new int[]{0,65,75,85}[level];
        FOAM.value=DUST.value=EMBERS.value=SPLASH.value=level==0?0:1;
        save();
    }
    static void save() {
        var props = new Properties();
        for (var option : values()) props.setProperty(option.name(), Integer.toString(option.value));
        try (var out = Files.newOutputStream(FILE)) {
            props.store(out, "Almost Minecraft Dungeons");
        } catch (IOException e) { System.err.println("Cannot save AMD settings: " + e); }
    }
}
