package com.marrybye.retromcrenewed.modules.survey;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;

/** How much of one block was found at each height and in each biome of a dimension. */
public final class OreCount {

    public static final int HEIGHTS = 256;

    public final Block block;
    public final int meta;
    /** Blocks at each height. */
    public final int[] byHeight;
    /** Blocks by the number of the biome. */
    public final Map<Integer, Integer> byBiome = new HashMap<>();

    public OreCount(Block block, int meta) {
        this(block, meta, new int[HEIGHTS]);
    }

    OreCount(Block block, int meta, int[] byHeight) {
        this.block = block;
        this.meta = meta;
        this.byHeight = Arrays.copyOf(byHeight, HEIGHTS);
    }

    void add(int y, int biome) {
        this.byHeight[y]++;
        this.byBiome.merge(biome, 1, Integer::sum);
    }

    public int getTotal() {
        return Arrays.stream(this.byHeight)
            .sum();
    }
}
