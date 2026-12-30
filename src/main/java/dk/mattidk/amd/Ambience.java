package dk.mattidk.amd;

import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.BiomeKeys;
import static org.lwjgl.opengl.GL20.*;

enum Ambience {
    NEUTRAL(1,1,1,1,1),
    PLAINS(1.05f,1.025f,.97f,.65f,.68f),
    FOREST(.96f,1.06f,.94f,1.12f,1.07f),
    SWAMP(.93f,1.045f,.88f,1.65f,.9f),
    CAVE(.92f,.97f,1.09f,.38f,.45f),
    ARID(1.09f,1.02f,.88f,.78f,.73f),
    FROST(.93f,1.01f,1.09f,1.12f,.85f),
    COAST(.93f,1.05f,1.07f,.88f,.62f);

    private final float red,green,blue,mist,rays;
    Ambience(float r,float g,float b,float fog,float shafts) {
        red=r; green=g; blue=b; mist=fog; rays=shafts;
    }
    private static float r=1,g=1,b=1,fog=1,shafts=1;
    private static Ambience target=NEUTRAL;
    static float deep;
    private static boolean fresh=true;

    private static Ambience sample(MinecraftClient c) {
        var world=c.world;
        var pos=BlockPos.ofFloored(c.player.getEyePos());
        var biome=world.getBiome(pos);
        if(!world.getDimension().hasSkyLight() || world.getDimension().hasCeiling()) return NEUTRAL;
        if(world.getLightLevel(LightType.SKY,pos)<5 && !world.isSkyVisible(pos)) return CAVE;
        if(biome.matchesKey(BiomeKeys.SWAMP) || biome.matchesKey(BiomeKeys.MANGROVE_SWAMP)) return SWAMP;
        if(biome.value().isCold(pos)) return FROST;
        if(biome.isIn(BiomeTags.IS_OCEAN) || biome.isIn(BiomeTags.IS_RIVER)) return COAST;
        if(biome.matchesKey(BiomeKeys.DESERT) || biome.isIn(BiomeTags.IS_BADLANDS)
            || biome.isIn(BiomeTags.IS_SAVANNA)) return ARID;
        if(biome.isIn(BiomeTags.IS_FOREST) || biome.isIn(BiomeTags.IS_JUNGLE)
            || biome.isIn(BiomeTags.IS_TAIGA)) return FOREST;
        // A grove planted on a plain can create its own patch of forest lighting.
        int leaves=0;
        var scan=pos.mutableCopy();
        for(int x=-2;x<=2;x+=2) for(int z=-2;z<=2;z+=2) for(int y=1;y<=12;y++) {
            scan.set(pos.getX()+x,pos.getY()+y,pos.getZ()+z);
            if(world.getBlockState(scan).isIn(BlockTags.LEAVES)) {
                if(++leaves>=4) return FOREST;
                break;
            }
        }
        return PLAINS;
    }

    static void reset() { fresh=true; }
    static void tick(MinecraftClient c) {
        if(!Veil.lighting()) { fresh=true; return; }
        if(fresh || AdventureClient.tick%4==0) target=sample(c);
        float a=fresh?1:.095f;
        deep+=a*((c.world.getBiome(c.player.getBlockPos()).matchesKey(BiomeKeys.DEEP_DARK)?1:0)-deep);
        fresh=false;
        r+=a*(target.red-r);
        g+=a*(target.green-g);
        b+=a*(target.blue-b);
        fog+=a*(target.mist-fog);
        shafts+=a*(target.rays-shafts);
    }

    private static float mix(float v) { return 1+(v-1)*Options.PROFILES.value*.01f; }
    static float fog() { return mix(fog); }
    static float rays() { return mix(shafts); }
    static void bind(int id) {
        glUniform3f(glGetUniformLocation(id,"areaTint"),mix(r),mix(g),mix(b));
    }
}
