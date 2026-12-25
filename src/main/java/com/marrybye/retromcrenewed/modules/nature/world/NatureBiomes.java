package com.marrybye.retromcrenewed.modules.nature.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;

public final class NatureBiomes {

    private static final ModuleLogger LOG = new ModuleLogger("nature", () -> false);
    /** The biomes of 1.7.10 in the same climate have 10. */
    private static final int CHERRY_WEIGHT = 3;

    public static BiomeGenBase cherryGrove;
    public static BiomeGenBase bambooJungle;
    private static BiomeManager.BiomeEntry cherryEntry;

    private NatureBiomes() {}

    public static void init() {
        int[] ids = BiomeIds.allocate(LOG, NatureConfig.cherryGroveId, NatureConfig.bambooJungleId);
        if (ids == null) {
            LOG.error("No free biome ids for the cherry grove and the bamboo jungle; they are disabled.");
            return;
        }
        NatureConfig.cherryGroveId = ids[0];
        NatureConfig.bambooJungleId = ids[1];
        NatureConfig.FILE.save();
        cherryGrove = new BiomeGenCherryGrove(ids[0]);
        bambooJungle = new BiomeGenBambooJungle(ids[1]);
        BiomeDictionary.registerBiomeType(
            cherryGrove,
            BiomeDictionary.Type.FOREST,
            BiomeDictionary.Type.HILLS,
            BiomeDictionary.Type.MAGICAL);
        BiomeDictionary.registerBiomeType(
            bambooJungle,
            BiomeDictionary.Type.JUNGLE,
            BiomeDictionary.Type.HOT,
            BiomeDictionary.Type.WET,
            BiomeDictionary.Type.DENSE);
        cherryEntry = new BiomeManager.BiomeEntry(cherryGrove, CHERRY_WEIGHT);
        updateForgeList();
    }

    /** At the start and after a change of the options. Worlds keep the biomes that they were loaded with. */
    public static void updateForgeList() {
        if (cherryEntry == null) return;
        BiomeManager.removeBiome(BiomeManager.BiomeType.WARM, cherryEntry);
        if (NatureConfig.generateCherryGroves) BiomeManager.addBiome(BiomeManager.BiomeType.WARM, cherryEntry);
    }

    public static void checkIds() {
        if (cherryGrove == null) return;
        BiomeIds.check(LOG, cherryGrove);
        BiomeIds.check(LOG, bambooJungle);
    }

    /** Every tenth jungle grew bamboo in the layers of 1.14, the last ones that work like those of 1.7.10. */
    public static boolean replacesJungle(int biome, int random) {
        return NatureConfig.generateBamboo && bambooJungle != null
            && biome == BiomeGenBase.jungle.biomeID
            && random == 0;
    }
}
