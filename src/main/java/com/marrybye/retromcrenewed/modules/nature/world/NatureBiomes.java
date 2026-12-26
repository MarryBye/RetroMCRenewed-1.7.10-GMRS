package com.marrybye.retromcrenewed.modules.nature.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;

public final class NatureBiomes {

    private static final ModuleLogger LOG = new ModuleLogger("nature", () -> false);
    /** The biomes of 1.7.10 in the same climate have 10. */
    private static final int CHERRY_WEIGHT = 6;
    private static final int DAPPLED_WEIGHT = 7;
    /** On top of the 10 it has beside the 30 of the ice plains. */
    private static final int COLD_TAIGA_WEIGHT = 10;
    /** One of so many climate zones has the jungles, mega taigas and mesas. */
    private static final int RARE_ZONES = 7;
    /** Climate zones of GenLayerEdge. */
    private static final int COOL_ZONE = 3;
    private static final int COLD_ZONE = 4;

    public static BiomeGenBase cherryGrove;
    public static BiomeGenBase bambooJungle;
    public static BiomeGenBase dappledForest;
    private static BiomeManager.BiomeEntry cherryEntry;
    private static BiomeManager.BiomeEntry dappledEntry;
    private static final BiomeManager.BiomeEntry COLD_TAIGA = new BiomeManager.BiomeEntry(
        BiomeGenBase.coldTaiga,
        COLD_TAIGA_WEIGHT);

    private NatureBiomes() {}

    public static void init() {
        initDappledForest();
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

    private static void initDappledForest() {
        int[] ids = BiomeIds.allocate(LOG, NatureConfig.dappledForestId);
        if (ids == null) {
            LOG.error("No free biome id for the dappled forest; it is disabled.");
            return;
        }
        NatureConfig.dappledForestId = ids[0];
        NatureConfig.FILE.save();
        dappledForest = new BiomeGenDappledForest(ids[0]);
        BiomeDictionary.registerBiomeType(dappledForest, BiomeDictionary.Type.FOREST);
        dappledEntry = new BiomeManager.BiomeEntry(dappledForest, DAPPLED_WEIGHT);
        updateForgeList();
    }

    /** At the start and after a change of the options. Worlds keep the biomes that they were loaded with. */
    public static void updateForgeList() {
        list(BiomeManager.BiomeType.WARM, cherryEntry, NatureConfig.generateCherryGroves);
        list(BiomeManager.BiomeType.COOL, dappledEntry, NatureConfig.generateDappledForests);
        list(BiomeManager.BiomeType.ICY, COLD_TAIGA, NatureConfig.evenBiomes);
    }

    /**
     * Neighbouring cold zones became winters of several thousand blocks. A cold zone that touches another
     * one in the west or north is cool instead, like the zones around it.
     *
     * @param zones begins one row and one column before the result and is two columns wider
     */
    public static int[] breakCold(int[] zones, int width, int depth) {
        int[] result = IntCache.getIntCache(width * depth);
        int row = width + 2;
        for (int z = 0; z < depth; z++) {
            for (int x = 0; x < width; x++) {
                int i = x + 1 + (z + 1) * row;
                boolean joined = zones[i - 1] == COLD_ZONE || zones[i - row - 1] == COLD_ZONE
                    || zones[i - row] == COLD_ZONE
                    || zones[i - row + 1] == COLD_ZONE;
                result[x + z * width] = zones[i] == COLD_ZONE && joined ? COOL_ZONE : zones[i];
            }
        }
        return result;
    }

    public static int getRareZones(int vanilla) {
        return NatureConfig.evenBiomes ? Math.min(vanilla, RARE_ZONES) : vanilla;
    }

    private static void list(BiomeManager.BiomeType climate, BiomeManager.BiomeEntry entry, boolean isGenerated) {
        if (entry == null) return;
        BiomeManager.removeBiome(climate, entry);
        if (isGenerated) BiomeManager.addBiome(climate, entry);
    }

    public static void checkIds() {
        if (dappledForest != null) BiomeIds.check(LOG, dappledForest);
        if (cherryGrove == null) return;
        BiomeIds.check(LOG, cherryGrove);
        BiomeIds.check(LOG, bambooJungle);
    }

    /**
     * Every tenth jungle grew bamboo in the layers of 1.14, the last ones that work like those of 1.7.10. That was one
     * in
     * more than 10000 blocks, so here it is every third.
     */
    public static boolean replacesJungle(int biome, int random) {
        return NatureConfig.generateBamboo && bambooJungle != null
            && biome == BiomeGenBase.jungle.biomeID
            && random == 0;
    }
}
