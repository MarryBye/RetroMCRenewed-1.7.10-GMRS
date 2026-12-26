package com.marrybye.retromcrenewed.modules.terrain.biome;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

import com.marrybye.retromcrenewed.modules.terrain.density.Point;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.shape.Climate;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;

/** Chooses a biome for every 4x4 column from the same functions that shape the terrain. */
public final class ClimateBiomeLayer extends GenLayer {

    private static final int REGION = 512;
    private static final double BORDER_NOISE = 96.0;

    private final TerrainFunctions functions;
    private final BiomeTable table;
    private final DoubleNoise border;
    private final int regionSize;
    private final long regionSeed;

    /** @param border noise that bends the borders between regions with different biomes of the same climate */
    public ClimateBiomeLayer(TerrainFunctions functions, BiomeTable table, DoubleNoise border, boolean large,
        long seed) {
        super(1L);
        this.functions = functions;
        this.table = table;
        this.border = border;
        this.regionSize = large ? REGION * 4 : REGION;
        this.regionSeed = seed;
    }

    @Override
    public int[] getInts(int areaX, int areaZ, int width, int depth) {
        int[] result = IntCache.getIntCache(width * depth);
        Point p = functions.createPoint(areaX, areaZ, Math.max(width, depth));
        Climate climate = new Climate();
        for (int z = 0; z < depth; z++) {
            for (int x = 0; x < width; x++) {
                int blockX = areaX + x << 2;
                int blockZ = areaZ + z << 2;
                functions.sampleClimate(p, blockX, blockZ, climate);
                result[x + z * width] = table.pick(
                    TerrainKind.of(climate),
                    TerrainKind.temperatureBand(climate),
                    TerrainKind.humidityBand(climate),
                    TerrainKind.isVariant(climate),
                    region(blockX, blockZ)).biomeID;
            }
        }
        return result;
    }

    /** Random number of the region a column belongs to. Regions are the areas nearest to randomly placed centres. */
    private double region(int x, int z) {
        double scale = 0.25;
        double px = (x + BORDER_NOISE * border.sample(x * scale, 0.0, z * scale)) / regionSize;
        double pz = (z + BORDER_NOISE * border.sample(x * scale, 1000.0, z * scale)) / regionSize;
        int cellX = (int) Math.floor(px);
        int cellZ = (int) Math.floor(pz);
        double nearest = Double.MAX_VALUE;
        long chosen = 0L;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long hash = hash(cellX + dx, cellZ + dz);
                double ox = cellX + dx + unit(hash) - px;
                double oz = cellZ + dz + unit(hash * 31L + 17L) - pz;
                double distance = ox * ox + oz * oz;
                if (distance < nearest) {
                    nearest = distance;
                    chosen = hash;
                }
            }
        }
        return unit(chosen * 0x9E3779B97F4A7C15L + 5L);
    }

    private long hash(int x, int z) {
        long h = regionSeed + x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    private static double unit(long hash) {
        long h = (hash ^ hash >>> 32) * 0xD6E8FEB86659FD93L;
        return ((h ^ h >>> 32) >>> 11) * 0x1.0p-53;
    }
}
