package com.marrybye.retromcrenewed.common.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.world.ChunkPosition;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

/** Biomes of a dimension without rain that are found by a formula instead of the layers of the overworld. */
public abstract class PlacedBiomeSource extends WorldChunkManager {

    /** The biome of a block. */
    protected abstract BiomeGenBase find(int x, int z);

    private BiomeGenBase[] fill(BiomeGenBase[] biomes, int x, int z, int width, int length, int step) {
        if (biomes == null || biomes.length < width * length) biomes = new BiomeGenBase[width * length];
        for (int atZ = 0; atZ < length; ++atZ) {
            for (int atX = 0; atX < width; ++atX) {
                biomes[atX + atZ * width] = this.find((x + atX) * step, (z + atZ) * step);
            }
        }
        return biomes;
    }

    /** In steps of four blocks. */
    @Override
    public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] biomes, int x, int z, int width, int length) {
        return this.fill(biomes, x, z, width, length, 4);
    }

    @Override
    public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] biomes, int x, int z, int width, int length) {
        return this.fill(biomes, x, z, width, length, 1);
    }

    @Override
    public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] biomes, int x, int z, int width, int length, boolean cached) {
        return this.fill(biomes, x, z, width, length, 1);
    }

    @Override
    public float[] getRainfall(float[] rainfall, int x, int z, int width, int length) {
        if (rainfall == null || rainfall.length < width * length) rainfall = new float[width * length];
        Arrays.fill(rainfall, 0);
        return rainfall;
    }

    @Override
    public boolean areBiomesViable(int x, int z, int radius, List<BiomeGenBase> allowed) {
        for (int atX = x - radius; atX <= x + radius; atX += 4) {
            for (int atZ = z - radius; atZ <= z + radius; atZ += 4) {
                if (!allowed.contains(this.find(atX, atZ))) return false;
            }
        }
        return true;
    }

    @Override
    public ChunkPosition findBiomePosition(int x, int z, int radius, List<BiomeGenBase> wanted, Random random) {
        List<ChunkPosition> found = new ArrayList<>();
        for (int atX = x - radius; atX <= x + radius; atX += 4) {
            for (int atZ = z - radius; atZ <= z + radius; atZ += 4) {
                if (wanted.contains(this.find(atX, atZ))) found.add(new ChunkPosition(atX, 0, atZ));
            }
        }
        return found.isEmpty() ? null : found.get(random.nextInt(found.size()));
    }
}
