package com.marrybye.retromcrenewed.common.world;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;

/** Biome ids are global in 1.7.10 and only go up to 255. */
public final class BiomeIds {

    /** 255 is reserved as a sentinel by 1.7.10 and 128 to 167 hold the vanilla mutated biomes. */
    private static final int[][] FREE_RANGES = { { 200, 255 }, { 40, 128 }, { 168, 200 } };

    private BiomeIds() {}

    /**
     * @param requested the ids from the config, -1 for any free one
     * @return an id for each of them, or null when there are not enough
     */
    public static int[] allocate(ModuleLogger log, int... requested) {
        int count = requested.length;
        int[] ids = new int[count];
        boolean[] used = new boolean[256];
        for (int i = 0; i < count; i++) {
            ids[i] = -1;
            int candidate = requested[i];
            if (candidate >= 0) {
                if (candidate < 255 && BiomeGenBase.getBiome(candidate) == null && !used[candidate]) {
                    ids[i] = candidate;
                    used[candidate] = true;
                } else {
                    log.warn(
                        "Configured biome id {} is invalid or already used; allocating a free id instead.",
                        candidate);
                }
            }
        }
        int found = 0;
        for (int i = 0; i < count; i++) {
            if (ids[i] >= 0) {
                found++;
                continue;
            }
            int free = findFreeId(used);
            if (free < 0) return null;
            ids[i] = free;
            used[free] = true;
            found++;
        }
        return found == count ? ids : null;
    }

    private static int findFreeId(boolean[] used) {
        for (int[] range : FREE_RANGES) {
            for (int id = range[0]; id < range[1]; id++) {
                if (id < 255 && !used[id] && BiomeGenBase.getBiome(id) == null) return id;
            }
        }
        return -1;
    }

    /** Reports a mod that took the id of a biome after it was registered. */
    public static void check(ModuleLogger log, BiomeGenBase biome) {
        BiomeGenBase actual = BiomeGenBase.getBiome(biome.biomeID);
        if (actual == biome) return;
        log.error(
            "Biome id {} of \"{}\" was taken by \"{}\". Set another id in the config.",
            biome.biomeID,
            biome.biomeName,
            actual == null ? null : actual.biomeName);
    }
}
