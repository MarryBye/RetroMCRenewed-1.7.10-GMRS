package com.marrybye.retromcrenewed.modules.survey;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;

/** Where one block that is no ore was found in the chunks of a dimension. */
public final class BlockCount {

    /** Fewer chunks with a block can be somebody's house. */
    private static final int LEAST_CHUNKS = 3;

    public final Block block;
    /** The damage value of its item. */
    public final int damage;
    /** How many chunks have it. */
    int chunks;
    int minY = 255;
    int maxY;
    final Map<Integer, Integer> byBiome = new HashMap<>();

    BlockCount(Block block, int damage) {
        this.block = block;
        this.damage = damage;
    }

    void add(int y, int biome) {
        this.minY = Math.min(this.minY, y);
        this.maxY = Math.max(this.maxY, y);
        this.byBiome.merge(biome, 1, Integer::sum);
    }

    public boolean isNatural() {
        return this.chunks >= LEAST_CHUNKS;
    }

    public int getChunks() {
        return this.chunks;
    }

    public int getMinY() {
        return this.minY;
    }

    public int getMaxY() {
        return this.maxY;
    }
}
