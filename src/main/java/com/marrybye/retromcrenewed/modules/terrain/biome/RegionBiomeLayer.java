package com.marrybye.retromcrenewed.modules.terrain.biome;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

import com.marrybye.retromcrenewed.modules.terrain.density.Point;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.shape.Climate;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;

/**
 * Biomes in regions of similar size, at a resolution of four blocks. {@link ClimateBiomeLayer}, which worlds created
 * earlier keep, reads the biome of every column from five noises like 26.4. Continents of this size leave the noises no
 * room, so their borders cut each other into scraps.
 *
 * <p>
 * Here a region has one climate and one biome for each of its heights: low land, hills and summits. Regions consist of
 * cells, the smallest piece of a biome, and a cell alone among others joins them. Only the sea, rivers and shores
 * follow the terrain column by column.
 */
public final class RegionBiomeLayer extends GenLayer {

    private static final int REGION = 640;
    private static final int CELL = 128;
    private static final double BORDER_NOISE = 64.0;
    /** Limits of the climates, which have similar shares of the land. */
    private static final double[] TEMPERATURES = { -0.36, -0.12, 0.13, 0.3 };
    private static final double[] HUMIDITIES = { -0.18, -0.05, 0.07, 0.2 };
    private static final int HOT = 4;
    /** Heights of the original terrain, before it is squeezed into 256 blocks. */
    private static final double HILLS = 104.0;
    private static final double SUMMITS = 158.0;
    /** Only low and flat regions can become a swamp. */
    private static final double SWAMPS = 76.0;
    /** A climate in which the shores do not depend on the temperature. */
    private static final double MILD = -0.3;
    private static final int MAX_CACHED = 16384;

    private final TerrainFunctions functions;
    private final BiomeTable table;
    private final DoubleNoise border;
    private final int regionSize;
    private final int cellSize;
    private final long seed;
    /** They depend only on the seed, so dropping them is safe. */
    private final Map<Long, Region> regions = new HashMap<>();
    private final Map<Long, Cell> cells = new HashMap<>();

    public RegionBiomeLayer(TerrainFunctions functions, BiomeTable table, DoubleNoise border, boolean large,
        long seed) {
        super(1L);
        this.functions = functions;
        this.table = table;
        this.border = border;
        this.regionSize = large ? REGION * 4 : REGION;
        this.cellSize = large ? CELL * 2 : CELL;
        this.seed = seed;
    }

    @Override
    public int[] getInts(int areaX, int areaZ, int width, int depth) {
        int[] result = IntCache.getIntCache(width * depth);
        Point point = functions.createPoint(areaX, areaZ, Math.max(width, depth));
        Climate climate = new Climate();
        for (int z = 0; z < depth; z++) {
            for (int x = 0; x < width; x++) {
                int blockX = areaX + x << 2;
                int blockZ = areaZ + z << 2;
                functions.sampleClimate(point, blockX, blockZ, climate);
                result[x + z * width] = biome(climate, cellAt(blockX, blockZ)).biomeID;
            }
        }
        return result;
    }

    private BiomeGenBase biome(Climate climate, Cell cell) {
        climate.temperature = MILD;
        TerrainKind kind = TerrainKind.of(climate);
        Region region = cell.region;
        switch (kind) {
            case MUSHROOM_ISLAND:
            case DEEP_OCEAN:
            case OCEAN:
            case RIVER:
            case STONY_SHORE:
                return region.pick(kind);
            case SWAMP:
                // It is where 26.4 lets a river end in a swamp. Swamps are regions here, and the river goes on.
                return Math.abs(climate.ridges) < 0.05 ? region.pick(TerrainKind.RIVER) : cell.joined();
            case BEACH:
                // Deserts and swamps reach the sea.
                return region.temperature == HOT || region.low == TerrainKind.SWAMP ? cell.joined() : region.pick(kind);
            default:
                return cell.joined();
        }
    }

    private Cell cellAt(int x, int z) {
        double scale = 0.25;
        double px = x + BORDER_NOISE * border.sample(x * scale, 0.0, z * scale);
        double pz = z + BORDER_NOISE * border.sample(x * scale, 1000.0, z * scale);
        int cellX = (int) Math.floor(px / cellSize);
        int cellZ = (int) Math.floor(pz / cellSize);
        Cell nearest = null;
        double distance = Double.MAX_VALUE;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Cell cell = cell(cellX + dx, cellZ + dz);
                double other = square(cell.x - px) + square(cell.z - pz);
                if (other < distance) {
                    distance = other;
                    nearest = cell;
                }
            }
        }
        return nearest;
    }

    private Region regionAt(double x, double z) {
        int regionX = (int) Math.floor(x / regionSize);
        int regionZ = (int) Math.floor(z / regionSize);
        Region nearest = null;
        double distance = Double.MAX_VALUE;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Region region = region(regionX + dx, regionZ + dz);
                double other = square(region.x - x) + square(region.z - z);
                if (other < distance) {
                    distance = other;
                    nearest = region;
                }
            }
        }
        nearest.settle();
        return nearest;
    }

    private Cell cell(int x, int z) {
        long key = (long) x << 32 | z & 0xFFFFFFFFL;
        Cell cell = cells.get(key);
        if (cell == null) {
            if (cells.size() >= MAX_CACHED) cells.clear();
            cells.put(key, cell = new Cell(x, z));
        }
        return cell;
    }

    private Region region(int x, int z) {
        long key = (long) x << 32 | z & 0xFFFFFFFFL;
        Region region = regions.get(key);
        if (region == null) {
            if (regions.size() >= MAX_CACHED) regions.clear();
            regions.put(key, region = new Region(x, z));
        }
        return region;
    }

    private void sample(double x, double z, Climate climate) {
        int quartX = (int) Math.floor(x) >> 2;
        int quartZ = (int) Math.floor(z) >> 2;
        functions.sampleClimate(functions.createPoint(quartX, quartZ, 1), quartX << 2, quartZ << 2, climate);
    }

    /** Somewhere in the middle part of the square, so that no two places are too close. */
    private static double place(int square, double random, int size) {
        return (square + 0.15 + 0.7 * random) * size;
    }

    private static double square(double value) {
        return value * value;
    }

    private long hash(int x, int z, int salt) {
        long h = seed + salt * 0xD6E8FEB86659FD93L + x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    private double random(int x, int z, int salt) {
        return (hash(x, z, salt) >>> 11) * 0x1.0p-53;
    }

    private static int band(double[] limits, double value) {
        int band = 0;
        while (band < limits.length && value >= limits[band]) band++;
        return band;
    }

    private final class Region {

        final int gridX;
        final int gridZ;
        final double x;
        final double z;
        private final int measured;
        private final double humidityValue;
        private final double height;
        private boolean settled;
        int temperature;
        private int humidity;
        TerrainKind low;
        private TerrainKind hills;

        Region(int gridX, int gridZ) {
            this.gridX = gridX;
            this.gridZ = gridZ;
            this.x = place(gridX, random(gridX, gridZ, 1), regionSize);
            this.z = place(gridZ, random(gridX, gridZ, 2), regionSize);
            Climate climate = new Climate();
            double t = 0.0;
            double h = 0.0;
            double surface = 0.0;
            for (int i = 0; i < 5; i++) {
                double reach = i == 0 ? 0.0 : regionSize * 0.3;
                sample(x + (i % 2 == 1 ? i - 2 : 0) * reach, z + (i % 2 == 0 ? i - 3 : 0) * reach, climate);
                t += climate.temperature / 5.0;
                h += climate.humidity / 5.0;
                surface += climate.surface / 5.0;
            }
            this.measured = band(TEMPERATURES, t);
            this.humidityValue = h;
            this.height = surface;
        }

        /** Neighbours are never more than one step apart, or snow would lie beside a savanna. */
        void settle() {
            if (settled) return;
            settled = true;
            temperature = measured;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                int steps = Math.max(Math.abs(dx), Math.abs(dz));
                if (steps > 0) temperature = Math.max(temperature, region(gridX + dx, gridZ + dz).measured - steps);
            }
            humidity = band(HUMIDITIES, humidityValue);
            double kind = random(gridX, gridZ, 3);
            low = TerrainKind.MIDDLE;
            hills = kind < 0.25 ? TerrainKind.SHATTERED : TerrainKind.PLATEAU;
            if (temperature == HOT) {
                boolean badlands = humidity <= 2 && kind < 0.4;
                if (badlands) low = TerrainKind.BADLANDS;
                hills = badlands ? TerrainKind.PLATEAU : TerrainKind.SHATTERED;
            }
            if (temperature > 0 && humidity >= 2 && height < SWAMPS && kind > 0.8) low = TerrainKind.SWAMP;
        }

        BiomeGenBase pick(TerrainKind kind) {
            return table.pick(kind, temperature, humidity, false, random(gridX, gridZ, 4 + kind.ordinal()));
        }

        BiomeGenBase at(double surface) {
            if (surface < HILLS || low == TerrainKind.SWAMP) return pick(low);
            return pick(surface >= SUMMITS && temperature <= 2 ? TerrainKind.PEAK : hills);
        }
    }

    private final class Cell {

        final int gridX;
        final int gridZ;
        final double x;
        final double z;
        final Region region;
        private final BiomeGenBase own;
        private BiomeGenBase joined;

        Cell(int gridX, int gridZ) {
            this.gridX = gridX;
            this.gridZ = gridZ;
            this.x = place(gridX, random(gridX, gridZ, 1001), cellSize);
            this.z = place(gridZ, random(gridX, gridZ, 1002), cellSize);
            this.region = regionAt(x, z);
            Climate climate = new Climate();
            double surface = 0.0;
            for (int i = 0; i < 5; i++) {
                double reach = i == 0 ? 0.0 : cellSize * 0.75;
                sample(x + (i % 2 == 1 ? i - 2 : 0) * reach, z + (i % 2 == 0 ? i - 3 : 0) * reach, climate);
                surface += climate.surface / 5.0;
            }
            this.own = region.at(surface);
        }

        /** The biome of the cell, or the one around it if fewer than three cells here have the same. */
        BiomeGenBase joined() {
            if (joined != null) return joined;
            BiomeGenBase[] around = new BiomeGenBase[9];
            for (int i = 0; i < 9; i++) around[i] = cell(gridX + i / 3 - 1, gridZ + i % 3 - 1).own;
            joined = own;
            if (count(around, own) >= 3) return joined;
            for (BiomeGenBase biome : around) {
                if (count(around, biome) > count(around, joined)) joined = biome;
            }
            return joined;
        }
    }

    private static int count(BiomeGenBase[] biomes, BiomeGenBase wanted) {
        int count = 0;
        for (BiomeGenBase biome : biomes) if (biome == wanted) count++;
        return count;
    }
}
