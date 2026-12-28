package com.marrybye.retromcrenewed.modules.survey;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;

/** What was found in the chunks of one dimension. */
public final class DimensionSurvey {

    /** More chunks do not make the numbers better, only the file larger. */
    static final int MOST_CHUNKS = 4096;
    /** Fewer chunks say little about ores that are rare. */
    public static final int LEAST_CHUNKS = 64;
    private static final int COLUMNS = 256;
    /** A biome has none of an ore if it has less than this part of what the richest one has: veins cross borders. */
    private static final double SPILLED = 0.05D;
    private static final double LEAST_EXPECTED = 10;

    public final int dimension;
    int chunks;
    /** Columns of blocks by the number of the biome. */
    final Map<Integer, Integer> columns = new HashMap<>();
    /** By block and metadata. */
    private final Map<Object, OreCount> ores = new LinkedHashMap<>();
    /** All other blocks that generate, by block and damage value of the item. */
    private final Map<Object, BlockCount> blocks = new LinkedHashMap<>();
    /** The chunks that are counted already. */
    final Set<Long> seen = new HashSet<>();

    public DimensionSurvey(int dimension) {
        this.dimension = dimension;
    }

    public int getChunks() {
        return this.chunks;
    }

    public boolean isEnough() {
        return this.chunks >= LEAST_CHUNKS;
    }

    /** The numbers of all biomes that were seen. */
    public Set<Integer> getBiomes() {
        return Collections.unmodifiableSet(this.columns.keySet());
    }

    public Collection<OreCount> getOres() {
        return this.ores.values();
    }

    OreCount getOre(Block block, int meta) {
        return this.ores.computeIfAbsent(java.util.Arrays.asList(block, meta), key -> new OreCount(block, meta));
    }

    void put(OreCount count) {
        this.ores.put(java.util.Arrays.asList(count.block, count.meta), count);
    }

    public Collection<BlockCount> getBlocks() {
        return this.blocks.values();
    }

    BlockCount getBlock(Block block, int damage) {
        return this.blocks
            .computeIfAbsent(java.util.Arrays.asList(block, damage), key -> new BlockCount(block, damage));
    }

    public Set<Integer> findBiomes(BlockCount count) {
        return this.findBiomes(count.byBiome);
    }

    /** Biomes where the ores with these counts are, empty if they are everywhere. */
    public Set<Integer> findBiomes(Collection<OreCount> counts) {
        Map<Integer, Integer> found = new HashMap<>();
        for (OreCount count : counts)
            count.byBiome.forEach((biome, number) -> found.merge(biome, number, Integer::sum));
        return this.findBiomes(found);
    }

    private Set<Integer> findBiomes(Map<Integer, Integer> found) {
        double richest = 0;
        for (Map.Entry<Integer, Integer> entry : found.entrySet()) {
            int area = this.columns.getOrDefault(entry.getKey(), 0);
            // A few columns with one vein would look like the richest land of all.
            if (area >= COLUMNS * 4) richest = Math.max(richest, (double) entry.getValue() / area);
        }
        Set<Integer> without = new HashSet<>();
        for (Map.Entry<Integer, Integer> entry : this.columns.entrySet()) {
            int here = found.getOrDefault(entry.getKey(), 0);
            double expected = richest * entry.getValue();
            if (expected >= LEAST_EXPECTED && here < expected * SPILLED) without.add(entry.getKey());
        }
        if (without.isEmpty()) return new HashSet<>();
        Set<Integer> with = new HashSet<>(found.keySet());
        with.removeAll(without);
        return with;
    }
}
