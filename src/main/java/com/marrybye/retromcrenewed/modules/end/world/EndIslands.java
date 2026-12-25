package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.util.MathHelper;
import net.minecraft.world.gen.NoiseGeneratorSimplex;

/** Where the islands of the End are and how high they reach: DensityFunctions.EndIslandDensityFunction of 26.4. */
public final class EndIslands {

    /** Radius in chunks around the middle in which there is only the island of the dragon. */
    public static final int EMPTY_RADIUS = 64;
    private static final int SKIPPED_NUMBERS = 17292;
    private static final int RANGE = 12;
    private static final double THRESHOLD = -0.9D;

    private final NoiseGeneratorSimplex noise;

    public EndIslands(long seed) {
        Random random = new Random(seed);
        for (int i = 0; i < SKIPPED_NUMBERS; i++) random.nextInt();
        this.noise = new NoiseGeneratorSimplex(random);
    }

    public static boolean isInner(int chunkX, int chunkZ) {
        return (long) chunkX * chunkX + (long) chunkZ * chunkZ <= EMPTY_RADIUS * EMPTY_RADIUS;
    }

    /** From -100 in the void to 80 in the middle of an island. The coordinates are in steps of eight blocks. */
    public float getHeight(int x, int z) {
        int chunkX = x >> 1;
        int chunkZ = z >> 1;
        int restX = x & 1;
        int restZ = z & 1;
        float height = slope((long) x * x + (long) z * z, 8);
        for (int i = -RANGE; i <= RANGE; i++) {
            for (int j = -RANGE; j <= RANGE; j++) {
                long atX = chunkX + i;
                long atZ = chunkZ + j;
                if (isInner((int) atX, (int) atZ) || this.noise.func_151605_a(atX, atZ) >= THRESHOLD) continue;
                float size = (Math.abs((float) atX) * 3439 + Math.abs((float) atZ) * 147) % 13 + 9;
                int wayX = restX - i * 2;
                int wayZ = restZ - j * 2;
                height = Math.max(height, slope(wayX * wayX + wayZ * wayZ, size));
            }
        }
        return height;
    }

    private static float slope(long distance, float size) {
        return MathHelper.clamp_float(100 - MathHelper.sqrt_double(distance) * size, -100, 80);
    }
}
