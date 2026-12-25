package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.world.ChunkPosition;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

import com.marrybye.retromcrenewed.common.world.NormalNoise;

/** Places the biomes of the Nether by temperature and vegetation: MultiNoiseBiomeSourceParameterList of 26.4. */
public class NetherBiomeSource extends WorldChunkManager {

    private static final double SCALE = 0.25D;
    private static final double AMPLITUDE = 0.9494731054427981D;
    private static final int OCTAVE = -7;

    private final NormalNoise temperature;
    private final NormalNoise vegetation;

    public NetherBiomeSource(long seed) {
        this.temperature = new NormalNoise(seed, "nether/temperature", OCTAVE, AMPLITUDE, 1, 1);
        this.vegetation = new NormalNoise(seed, "nether/vegetation", OCTAVE, AMPLITUDE, 1, 1);
    }

    private BiomeGenBase find(int x, int z) {
        double heat = this.temperature.get(x * SCALE, 0, z * SCALE);
        double plants = this.vegetation.get(x * SCALE, 0, z * SCALE);
        BiomeGenBase biome = BiomeGenBase.hell;
        double best = distance(heat, plants, 0, 0, 0);
        double valley = distance(heat, plants, 0, -0.5D, 0);
        if (valley < best) {
            best = valley;
            biome = NetherBiomes.soulSandValley;
        }
        double crimson = distance(heat, plants, 0.4D, 0, 0);
        if (crimson < best) {
            best = crimson;
            biome = NetherBiomes.crimsonForest;
        }
        double warped = distance(heat, plants, 0, 0.5D, 0.375D);
        if (warped < best) {
            best = warped;
            biome = NetherBiomes.warpedForest;
        }
        return distance(heat, plants, -0.5D, 0, 0.175D) < best ? NetherBiomes.basaltDeltas : biome;
    }

    private static double distance(double heat, double plants, double atHeat, double atPlants, double offset) {
        double x = heat - atHeat;
        double z = plants - atPlants;
        return x * x + z * z + offset * offset;
    }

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
