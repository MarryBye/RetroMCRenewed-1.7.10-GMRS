package com.marrybye.retromcrenewed.modules.pale.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.modules.pale.PaleConfig;

public final class PaleBiomes {

    private static final ModuleLogger LOG = new ModuleLogger("pale", () -> false);

    public static BiomeGenBase paleGarden;

    private PaleBiomes() {}

    public static void init() {
        int[] ids = BiomeIds.allocate(LOG, PaleConfig.paleGardenId);
        if (ids == null) {
            LOG.error("No free biome id for the pale garden; it is disabled.");
            return;
        }
        PaleConfig.paleGardenId = ids[0];
        PaleConfig.FILE.save();
        paleGarden = new BiomeGenPaleGarden(ids[0]);
        // Woodland mansions are built in dense, spooky forests.
        BiomeDictionary.registerBiomeType(
            paleGarden,
            BiomeDictionary.Type.FOREST,
            BiomeDictionary.Type.DENSE,
            BiomeDictionary.Type.SPOOKY,
            BiomeDictionary.Type.DEAD);
    }

    public static void checkId() {
        if (paleGarden != null) BiomeIds.check(LOG, paleGarden);
    }

    public static boolean isGenerated() {
        return PaleConfig.generatePaleGardens && paleGarden != null;
    }

    /** In 26.4 it takes the places of the dark forest in the mountains, which 1.7.10 does not have: every fourth. */
    public static boolean replacesDarkForest(int biome, int random) {
        return isGenerated() && biome == BiomeGenBase.roofedForest.biomeID && random == 0;
    }
}
