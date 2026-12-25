package com.marrybye.retromcrenewed.modules.nether.world;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.world.NormalNoise;
import com.marrybye.retromcrenewed.common.world.PlacedBiomeSource;

/** Places the biomes of the Nether by temperature and vegetation: MultiNoiseBiomeSourceParameterList of 26.4. */
public class NetherBiomeSource extends PlacedBiomeSource {

    private static final double SCALE = 0.25D;
    private static final double AMPLITUDE = 0.9494731054427981D;
    private static final int OCTAVE = -7;

    private final NormalNoise temperature;
    private final NormalNoise vegetation;

    public NetherBiomeSource(long seed) {
        this.temperature = new NormalNoise(seed, "nether/temperature", OCTAVE, AMPLITUDE, 1, 1);
        this.vegetation = new NormalNoise(seed, "nether/vegetation", OCTAVE, AMPLITUDE, 1, 1);
    }

    @Override
    protected BiomeGenBase find(int x, int z) {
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
}
