package com.marrybye.retromcrenewed.modules.wetlands.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsConfig;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsModule;

/** Registers the mangrove swamp. */
public final class WetlandBiomes {

    /** Half the weight of the vanilla warm biomes: the modern mangrove swamp is rarer than the plain one. */
    private static final int WEIGHT = 5;

    public static BiomeGenBase mangroveSwamp;

    private static BiomeManager.BiomeEntry entry;

    private WetlandBiomes() {}

    public static void init() {
        int[] ids = BiomeIds.allocate(WetlandsModule.LOG, WetlandsConfig.mangroveSwampId);
        if (ids == null) {
            WetlandsModule.LOG.error("No free biome id for the mangrove swamp; it is disabled.");
            return;
        }
        WetlandsConfig.mangroveSwampId = ids[0];
        WetlandsConfig.save();
        mangroveSwamp = new BiomeGenMangroveSwamp(ids[0]);
        AquaBiomes.setMangroveSwamp(mangroveSwamp);
        BiomeDictionary.registerBiomeType(
            mangroveSwamp,
            BiomeDictionary.Type.SWAMP,
            BiomeDictionary.Type.WET,
            BiomeDictionary.Type.HOT);
        entry = new BiomeManager.BiomeEntry(mangroveSwamp, WEIGHT);
        updateForgeList();
        WorldFeatures.add(WorldFeatures.Stage.SURFACE, WetlandBiomes::generate);
    }

    private static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (WetlandsConfig.generateMangroveSwamps) WorldGenMangroveTree.generateChunk(world, random, chunkX, chunkZ);
    }

    /**
     * Keeps Forge's list of biomes equal to the config, at startup and after the config screen is saved. Existing
     * worlds keep the layers they were loaded with.
     */
    public static void updateForgeList() {
        if (entry == null) return;
        BiomeManager.removeBiome(BiomeManager.BiomeType.WARM, entry);
        if (WetlandsConfig.generateMangroveSwamps) BiomeManager.addBiome(BiomeManager.BiomeType.WARM, entry);
    }

    public static void checkId() {
        if (mangroveSwamp != null) BiomeIds.check(WetlandsModule.LOG, mangroveSwamp);
    }
}
