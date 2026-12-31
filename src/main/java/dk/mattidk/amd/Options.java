package dk.mattidk.amd;

import java.util.Properties;
import java.nio.file.*;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public enum Options {
    ZOOM(Page.CAMERA,6,2,16,1), ANGLE(Page.CAMERA,48,20,90,2), ROTATION(Page.CAMERA,0,-180,180,15), SENSITIVITY(Page.CAMERA,35,5,150,5), FADE(Page.CAMERA,1), FADE_MS(Page.CAMERA,500,100,1500,50),
    HIGHLIGHT(Page.COMBAT,1), ACTIONS(Page.COMBAT,1), COMBO(Page.COMBAT,1), ROLL(Page.COMBAT,1), PARTICLES(Page.COMBAT,1), DENSITY(Page.COMBAT,2,1,8,1),
    HUD(Page.DISPLAY,1), OFFSET(Page.DISPLAY,68,10,140,2), WIDTH(Page.DISPLAY,3,1,6,1), OPACITY(Page.DISPLAY,15,5,45,5), LEAVES(Page.DISPLAY,1), WATER(Page.DISPLAY,1),
    SHADERS(Page.GRAPHICS,1), LIGHT(Page.GRAPHICS,80,0,100,5), BLOOM(Page.GRAPHICS,65,0,100,5), CONTACT(Page.GRAPHICS,70,0,100,5), VIGNETTE(Page.GRAPHICS,45,0,100,5), HAZE(Page.GRAPHICS,45,0,100,5),
    LAMPS(Page.LIGHTS,90,0,100,5), SHADOW(Page.LIGHTS,85,0,100,5), DUSK(Page.LIGHTS,80,0,100,5), FOOT(Page.LIGHTS,0,0,100,5), QUALITY(Page.LIGHTS,2,1,3,1), SHADE(Page.LIGHTS,45,0,100,5),
    SUN(Page.SUN,85,0,100,5), RAYS(Page.SUN,85,0,100,5), DAPPLE(Page.SUN,95,0,100,5), FOG(Page.SUN,55,0,100,5), SOFT(Page.SUN,65,0,100,5), PROFILES(Page.SUN,85,0,100,5),
    SMOOTH(Page.FX,40,0,100,5), FOV(Page.FX,5,0,12,1), TINT(Page.FX,0,0,5,1), READY(Page.FX,1), PROMPT(Page.FX,1),
    PRESET(Page.WORLD,1,0,3,1), CLOUDS(Page.WORLD,65,0,100,5), WIND(Page.WORLD,65,0,100,5), FLICKER(Page.WORLD,65,0,100,5), GROUND(Page.WORLD,45,0,100,5), DUST(Page.WORLD,1),
    CLEAR(Page.WATER,45,0,85,5), FLOW(Page.WATER,60,0,100,5), CAUSTICS(Page.WATER,75,0,100,5), FOAM(Page.WATER,1), SPLASH(Page.WATER,1), DETAIL(Page.WATER,2,1,4,1),
    JOINTS(Page.MOTION,1), IDLE(Page.MOTION,65,0,100,5), SHAKE(Page.MOTION,35,0,100,5), PULL(Page.MOTION,55,0,100,5), NIGHT(Page.MOTION,1), EMBERS(Page.MOTION,1),
    ENEMIES(Page.HUD,0), BOSS(Page.HUD,1),
    CYCLE(Page.SCENE,75,0,100,5), PATCHES(Page.SCENE,40,0,100,5), DEPTH(Page.SCENE,65,0,100,5), REFLECT(Page.SCENE,55,0,100,5), SPHERE(Page.SCENE,1), DECOR(Page.SCENE,1),
    BUTTONS(Page.MENU,1), CAMP(Page.MENU,1), WINTER_VALLEY(Page.MENU,0), LOADING(Page.MENU,1), EARLY_SKIN(Page.MENU,0),
    COUNTDOWN(Page.MENU,1), ART_FOLDER(Page.MENU,0);

    enum Page { CAMERA, COMBAT, DISPLAY, GRAPHICS, LIGHTS, SUN, FX, WORLD, WATER, MOTION, HUD, SCENE, MENU, KEYS }
    final Page page;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("amd-client.properties");
    final int initial, min, max, step;
    public int value;

    Options(Page page,int initial) { this(page,initial,0,1,1); }
    Options(Page page,int initial, int min, int max, int step) {
        this.page=page;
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
