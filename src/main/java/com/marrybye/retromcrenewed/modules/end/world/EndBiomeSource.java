package com.marrybye.retromcrenewed.modules.end.world;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.world.PlacedBiomeSource;

/** TheEndBiomeSource of 26.4. Every chunk has one biome. */
public class EndBiomeSource extends PlacedBiomeSource {

    private static final float HIGHLANDS = 40;
    private static final float MIDLANDS = 0;
    private static final float SMALL_ISLANDS = -20;

    private final EndIslands islands;
    private int lastX = Integer.MIN_VALUE;
    private int lastZ;
    private BiomeGenBase last;

    public EndBiomeSource(long seed) {
        this.islands = new EndIslands(seed);
    }

    @Override
    protected synchronized BiomeGenBase find(int x, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        if (chunkX != this.lastX || chunkZ != this.lastZ) {
            this.last = this.findInChunk(chunkX, chunkZ);
            this.lastX = chunkX;
            this.lastZ = chunkZ;
        }
        return this.last;
    }

    private BiomeGenBase findInChunk(int chunkX, int chunkZ) {
        if (EndIslands.isInner(chunkX, chunkZ)) return BiomeGenBase.sky;
        float height = this.islands.getHeight(chunkX * 2 + 1, chunkZ * 2 + 1);
        if (height > HIGHLANDS) return EndBiomes.highlands;
        if (height >= MIDLANDS) return EndBiomes.midlands;
        return height < SMALL_ISLANDS ? EndBiomes.smallIslands : EndBiomes.barrens;
    }
}
