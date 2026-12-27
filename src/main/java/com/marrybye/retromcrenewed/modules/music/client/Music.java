package com.marrybye.retromcrenewed.modules.music.client;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.marrybye.retromcrenewed.common.item.ModernItems;

/** Musics of 26.4 and the background_music of its biomes. */
final class Music {

    private static final int GAME_MIN = 12000;
    private static final int GAME_MAX = 24000;

    private static final Music MENU = new Music("menu", 20, 600, true);
    private static final Music CREATIVE = game("creative");
    private static final Music CREDITS = new Music("credits", 0, 0, true);
    private static final Music END_BOSS = new Music("dragon", 0, 0, true);
    private static final Music END = new Music("end", 6000, 24000, true);
    private static final Music UNDER_WATER = game("under_water");
    private static final Music GAME = game("game");

    /** By the names of the biomes in 1.7.10 and of ours. */
    private static final Map<String, Music> BIOMES = new HashMap<>();

    private static final int CAVE_DEPTH = 8;
    private static final int CAVE_RANGE = 8;
    private static final int CAVE_BLOCKS = 12;
    private static final int PEAK = 100;
    private static final Music LUSH_CAVES = overworld("lush_caves");
    private static final Music DRIPSTONE_CAVES = overworld("dripstone_caves");
    /** The ice caves of 26.4 have it as well. */
    private static final Music SULFUR_CAVES = overworld("sulfur_caves");
    private static final Music STONY_PEAKS = overworld("stony_peaks");
    private static final Music JAGGED_PEAKS = overworld("jagged_peaks");

    static {
        add("badlands", "Mesa", "Mesa (Bryce)", "Mesa Plateau", "Mesa Plateau F");
        add("forest", "Forest", "ForestHills", "Birch Forest", "Birch Forest Hills", "Roofed Forest", "Dappled Forest");
        add("flower_forest", "Flower Forest");
        add("jungle", "Jungle", "JungleHills");
        add("sparse_jungle", "JungleEdge");
        add("bamboo_jungle", "Bamboo Jungle");
        add("cherry_grove", "Cherry Grove");
        add("desert", "Desert", "DesertHills");
        add("old_growth_taiga", "Mega Taiga", "Mega Taiga Hills", "Mega Spruce Taiga", "Redwood Taiga Hills");
        add("swamp", "Swampland", "Mangrove Swamp");
        // 26.4 has other mountains; these are the ones that are most like them.
        add("meadow", "Extreme Hills Edge");
        add("grove", "Cold Taiga Hills");
        add("snowy_slopes", "Ice Mountains");
        add("frozen_peaks", "Ice Plains Spikes");
        for (String name : new String[] { "Crimson Forest", "Soul Sand Valley", "Basalt Deltas" }) BIOMES.put(
            name,
            game(
                "nether." + name.toLowerCase(Locale.ROOT)
                    .replace(' ', '_')));
    }

    private static final Music NETHER = game("nether.nether_wastes");

    final ResourceLocation sound;
    final int minDelay;
    final int maxDelay;
    /** Whether other music stops for it. */
    final boolean replacesOthers;

    private Music(String name, int minDelay, int maxDelay, boolean replacesOthers) {
        this.sound = new ResourceLocation("retromcrenewed", "music." + name);
        this.minDelay = minDelay;
        this.maxDelay = maxDelay;
        this.replacesOthers = replacesOthers;
    }

    private static Music game(String name) {
        return new Music(name, GAME_MIN, GAME_MAX, false);
    }

    private static Music overworld(String name) {
        return game("overworld." + name);
    }

    private static void add(String music, String... biomes) {
        for (String biome : biomes) BIOMES.put(biome, overworld(music));
    }

    static boolean isUnderWater(ResourceLocation sound) {
        return UNDER_WATER.sound.equals(sound);
    }

    /** Minecraft.getSituationalMusic. Null for silence. */
    static Music find() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof GuiWinGame) return CREDITS;
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null || mc.theWorld == null) return MENU;
        World world = mc.theWorld;
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY);
        int z = MathHelper.floor_double(player.posZ);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        int dimension = world.provider.dimensionId;
        if (dimension == 1) return BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? END_BOSS : END;
        // The warped forest is silent.
        if (dimension == -1)
            return biome.biomeName.equals("Warped Forest") ? null : BIOMES.getOrDefault(biome.biomeName, NETHER);

        Music cave = findCave(world, x, y, z);
        if (cave != null) return cave;
        // So is the pale garden.
        if (biome.biomeName.equals("Pale Garden")) return null;
        boolean isWater = BiomeDictionary.isBiomeOfType(biome, Type.OCEAN)
            || BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
        if (isWater && player.isInsideOfMaterial(Material.water)) return UNDER_WATER;
        Music music = isWater ? null : findSurface(biome, y);
        if (music != null) return music;
        return player.capabilities.isCreativeMode && player.capabilities.allowFlying ? CREATIVE : GAME;
    }

    private static Music findSurface(BiomeGenBase biome, int y) {
        if (y > PEAK && BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN))
            return biome.getEnableSnow() ? JAGGED_PEAKS : STONY_PEAKS;
        String name = biome.biomeName;
        // The rare kinds of a biome have an M at the end.
        if (name.endsWith(" M")) name = name.substring(0, name.length() - 2);
        Music music = BIOMES.get(name);
        // Biomes of other mods.
        if (music == null && biome.getClass()
            .getName()
            .startsWith("net.minecraft.")) return null;
        if (music != null) return music;
        if (is(biome, Type.MESA)) return BIOMES.get("Mesa");
        if (is(biome, Type.SWAMP)) return BIOMES.get("Swampland");
        if (is(biome, Type.JUNGLE)) return BIOMES.get("Jungle");
        if (is(biome, Type.FOREST) && !is(biome, Type.CONIFEROUS)) return BIOMES.get("Forest");
        return is(biome, Type.SANDY) && is(biome, Type.HOT) && is(biome, Type.DRY) ? BIOMES.get("Desert") : null;
    }

    private static boolean is(BiomeGenBase biome, Type type) {
        return BiomeDictionary.isBiomeOfType(biome, type);
    }

    private static World lastWorld;
    private static int lastX;
    private static int lastY;
    private static int lastZ;
    private static Music lastCave;

    /** Which cave it is only knows the server. The client sees it from the blocks. */
    private static Music findCave(World world, int x, int y, int z) {
        if (y > world.getHeightValue(x, z) - CAVE_DEPTH) return null;
        if (world == lastWorld && x >> 2 == lastX && y >> 2 == lastY && z >> 2 == lastZ) return lastCave;
        lastWorld = world;
        lastX = x >> 2;
        lastY = y >> 2;
        lastZ = z >> 2;
        Block moss = ModernItems.getBlock("moss_block");
        Block dripstoneBlock = ModernItems.getBlock("dripstone_block");
        Block sulfurBlock = ModernItems.getBlock("sulfur");
        int lush = 0;
        int dripstone = 0;
        int sulfur = 0;
        for (int dx = -CAVE_RANGE; dx <= CAVE_RANGE; dx++) for (int dz = -CAVE_RANGE; dz <= CAVE_RANGE; dz++)
            for (int dy = -CAVE_RANGE / 2; dy <= CAVE_RANGE / 2; dy++) {
                Block block = world.getBlock(x + dx, y + dy, z + dz);
                if (block == moss) lush++;
                else if (block == dripstoneBlock) dripstone++;
                else if (block == sulfurBlock || block == Blocks.packed_ice) sulfur++;
            }
        int most = Math.max(lush, Math.max(dripstone, sulfur));
        if (most < CAVE_BLOCKS) lastCave = null;
        else lastCave = most == lush ? LUSH_CAVES : most == dripstone ? DRIPSTONE_CAVES : SULFUR_CAVES;
        return lastCave;
    }
}
