package com.marrybye.retromcrenewed.modules.terrain.shape;

import com.marrybye.retromcrenewed.modules.terrain.density.DensityGraph;
import com.marrybye.retromcrenewed.modules.terrain.density.Point;
import com.marrybye.retromcrenewed.modules.terrain.noise.Xoroshiro;

/**
 * Decides which fluid fills an open block. Space is divided between randomly placed centres, each with its own fluid
 * level; stone barriers separate neighbours whose levels differ, so water never hangs in the air.
 */
final class Aquifer {

    /** Range of 4-block columns read around a chunk: three chunks before it to two chunks after it. */
    static final int QUARTS_BEFORE = 16;
    static final int QUARTS = 32;

    private static final int GRID_XZ = 16;
    private static final int GRID_Y = 12;
    private static final int GRID_SIZE = 3;
    private static final int FLOOR_HOLLOWS = 4;
    private static final int NO_FLUID = Integer.MIN_VALUE / 2;
    private static final int NO_SURFACE = Integer.MAX_VALUE;
    /** Chunk offsets where the terrain height is compared, the centre first. */
    private static final int[] OFFSET_X = { 0, -2, -1, 0, 1, -3, -2, -1, 1, -2, -1, 0, 1 };
    private static final int[] OFFSET_Z = { 0, -1, -1, -1, -1, 0, 0, 0, 0, 1, 1, 1, 1 };

    private final TerrainFunctions functions;
    private final WorldShape shape;
    private final Point sampler;
    private final int minGridX;
    private final int minGridY;
    private final int minGridZ;
    private final int[] centreX;
    private final int[] centreY;
    private final int[] centreZ;
    private final boolean[] placed;
    private final int[] levels;
    private final byte[] fluids;
    private final int quartX;
    private final int quartZ;
    private final int[] surfaces = new int[QUARTS * QUARTS];
    private final double[] heights = new double[QUARTS * QUARTS];
    private final boolean[] surfaceKnown = new boolean[QUARTS * QUARTS];
    private double barrier;

    Aquifer(TerrainFunctions functions, WorldShape shape, int chunkX, int chunkZ) {
        this.functions = functions;
        this.shape = shape;
        // A second point keeps the caches of the block being filled intact.
        this.sampler = functions.createPoint((chunkX << 2) - QUARTS_BEFORE, (chunkZ << 2) - QUARTS_BEFORE, QUARTS);
        this.quartX = (chunkX << 2) - QUARTS_BEFORE;
        this.quartZ = (chunkZ << 2) - QUARTS_BEFORE;
        this.minGridX = chunkX - 1;
        this.minGridZ = chunkZ - 1;
        this.minGridY = Math.floorDiv(shape.minY, GRID_Y) - 1;
        int layers = Math.floorDiv(shape.minY + shape.height, GRID_Y) + 2 - minGridY;
        int size = GRID_SIZE * GRID_SIZE * layers;
        centreX = new int[size];
        centreY = new int[size];
        centreZ = new int[size];
        placed = new boolean[size];
        levels = new int[size];
        fluids = new byte[size];
    }

    /** Approximate terrain height rounded down to a cell, or a very large value where there is none. */
    int surfaceLevel(int x, int z) {
        int ix = (x >> 2) - quartX;
        int iz = (z >> 2) - quartZ;
        int index = iz * QUARTS + ix;
        if (!surfaceKnown[index]) {
            sampler.at(x >> 2 << 2, 0.0, z >> 2 << 2);
            double surface = functions.surfaceHeight(sampler);
            int level = NO_SURFACE;
            for (int y = shape.minY + shape.height; y >= shape.minY; y -= WorldShape.CELL_HEIGHT) {
                if (shape.toOriginal(y) < surface) {
                    level = y;
                    break;
                }
            }
            surfaces[index] = level;
            heights[index] = surface;
            surfaceKnown[index] = true;
        }
        return surfaces[index];
    }

    /**
     * True for the water between the ocean floor and the sea level. The floor of the 256-block world is close to the
     * lava level, and without this check lava and stone barriers would cover it.
     */
    private boolean isOpenSea(int x, int y, int z) {
        if (!shape.isCompact() || y >= WorldShape.SEA_LEVEL || surfaceLevel(x, z) == NO_SURFACE) {
            return false;
        }
        // The real floor is uneven. Where lava would start, hollows just below the smooth floor are sea too.
        int hollow = y < shape.lavaLevel ? FLOOR_HOLLOWS : 0;
        return shape.toOriginal(y + hollow) > surfaceHeight(x, z);
    }

    /** Exact original height of the terrain, see {@link #surfaceLevel}. */
    private double surfaceHeight(int x, int z) {
        surfaceLevel(x, z);
        return heights[((z >> 2) - quartZ) * QUARTS + (x >> 2) - quartX];
    }

    void place(Point p, int x, int y, int z) {
        double fromBottom = shape.toOriginalFromBottom(y, surfaceHeight(x, z));
        p.at(x, shape.toOriginal(y), fromBottom, shape.toOriginalFloor(y), z);
    }

    byte fluidAt(Point p, int y, double density) {
        if (isOpenSea(p.x, y, p.z)) {
            return ChunkTerrain.WATER;
        }
        if (y < shape.lavaLevel) {
            return ChunkTerrain.LAVA;
        }
        int x = p.x;
        int z = p.z;
        int gx = Math.floorDiv(x - 5, GRID_XZ);
        int gy = Math.floorDiv(y + 1, GRID_Y);
        int gz = Math.floorDiv(z - 5, GRID_XZ);
        int d1 = Integer.MAX_VALUE;
        int d2 = Integer.MAX_VALUE;
        int d3 = Integer.MAX_VALUE;
        int c1 = 0;
        int c2 = 0;
        int c3 = 0;
        for (int ox = 0; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                for (int oz = 0; oz <= 1; oz++) {
                    int c = centre(gx + ox, gy + oy, gz + oz);
                    int dx = centreX[c] - x;
                    int dy = centreY[c] - y;
                    int dz = centreZ[c] - z;
                    int d = dx * dx + dy * dy + dz * dz;
                    if (d1 >= d) {
                        c3 = c2;
                        c2 = c1;
                        c1 = c;
                        d3 = d2;
                        d2 = d1;
                        d1 = d;
                    } else if (d2 >= d) {
                        c3 = c2;
                        c2 = c;
                        d3 = d2;
                        d2 = d;
                    } else if (d3 >= d) {
                        c3 = c;
                        d3 = d;
                    }
                }
            }
        }

        ensureStatus(c1);
        byte fluid = fluidIn(c1, y);
        double near = similarity(d1, d2);
        if (near <= 0.0 || fluid == ChunkTerrain.WATER && y - 1 < shape.lavaLevel) {
            return fluid;
        }
        barrier = Double.NaN;
        ensureStatus(c2);
        if (density + near * pressure(p, y, c1, c2) > 0.0) {
            return ChunkTerrain.STONE;
        }
        ensureStatus(c3);
        double far = similarity(d1, d3);
        if (far > 0.0 && density + near * far * pressure(p, y, c1, c3) > 0.0) {
            return ChunkTerrain.STONE;
        }
        double between = similarity(d2, d3);
        if (between > 0.0 && density + near * between * pressure(p, y, c2, c3) > 0.0) {
            return ChunkTerrain.STONE;
        }
        return fluid;
    }

    private int centre(int gx, int gy, int gz) {
        int index = ((gy - minGridY) * GRID_SIZE + gz - minGridZ) * GRID_SIZE + gx - minGridX;
        if (!placed[index]) {
            Xoroshiro random = functions.aquiferRandom.at(gx, gy, gz);
            centreX[index] = gx * GRID_XZ + random.nextInt(10);
            centreY[index] = gy * GRID_Y + random.nextInt(9);
            centreZ[index] = gz * GRID_XZ + random.nextInt(10);
            placed[index] = true;
        }
        return index;
    }

    private static double similarity(int near, int far) {
        return 1.0 - Math.abs(far - near) / 25.0;
    }

    private byte fluidIn(int centre, int y) {
        return y < levels[centre] ? fluids[centre] : ChunkTerrain.AIR;
    }

    private double pressure(Point p, int y, int a, int b) {
        byte fluidA = fluidIn(a, y);
        byte fluidB = fluidIn(b, y);
        if (fluidA == ChunkTerrain.LAVA && fluidB == ChunkTerrain.WATER
            || fluidA == ChunkTerrain.WATER && fluidB == ChunkTerrain.LAVA) {
            return 2.0;
        }
        int difference = Math.abs(levels[a] - levels[b]);
        if (difference == 0) {
            return 0.0;
        }
        double aboveMiddle = y + 0.5 - 0.5 * ((double) levels[a] + levels[b]);
        double inside = difference / 2.0 - Math.abs(aboveMiddle);
        double wall;
        if (aboveMiddle > 0.0) {
            wall = inside > 0.0 ? inside / 1.5 : inside / 2.5;
        } else {
            double shifted = 3.0 + inside;
            wall = shifted > 0.0 ? shifted / 3.0 : shifted / 10.0;
        }
        double noise = 0.0;
        if (wall >= -2.0 && wall <= 2.0) {
            if (Double.isNaN(barrier)) {
                barrier = functions.barrier.compute(p);
            }
            noise = barrier;
        }
        return 2.0 * (noise + wall);
    }

    private void ensureStatus(int centre) {
        if (fluids[centre] != 0) {
            return;
        }
        int x = centreX[centre];
        int y = centreY[centre];
        int z = centreZ[centre];
        int level = globalLevel(y);
        byte fluid = globalFluid(y);
        int lowest = Integer.MAX_VALUE;
        boolean underWater = false;
        for (int i = 0; i < OFFSET_X.length; i++) {
            int sx = x + (OFFSET_X[i] << 4);
            int sz = z + (OFFSET_Z[i] << 4);
            int surface = surfaceLevel(sx, sz);
            // Wraps around for a missing surface, like the original.
            int above = surface + 8;
            boolean own = i == 0;
            if (own && y - 12 > above) {
                store(centre, level, fluid);
                return;
            }
            boolean reaches = y + 12 > above;
            if ((reaches || own) && above < WorldShape.SEA_LEVEL) {
                if (own) {
                    underWater = true;
                }
                if (reaches) {
                    store(centre, WorldShape.SEA_LEVEL, ChunkTerrain.WATER);
                    return;
                }
            }
            lowest = Math.min(lowest, surface);
        }

        place(sampler, x, y, z);
        DensityGraph.useInterpolated(sampler, null);
        level = localLevel(x, y, z, level, lowest, underWater);
        if (level <= shape.deepFluidLevel && level != NO_FLUID && fluid != ChunkTerrain.LAVA) {
            sampler.at(Math.floorDiv(x, 64), Math.floorDiv(y, 40), Math.floorDiv(z, 64));
            if (Math.abs(functions.lava.compute(sampler)) > 0.3) {
                fluid = ChunkTerrain.LAVA;
            }
        }
        store(centre, level, fluid);
    }

    private void store(int centre, int level, byte fluid) {
        levels[centre] = level;
        fluids[centre] = fluid;
    }

    private int globalLevel(int y) {
        return y < shape.lavaLevel ? shape.lavaLevel : WorldShape.SEA_LEVEL;
    }

    private byte globalFluid(int y) {
        return y < shape.lavaLevel ? ChunkTerrain.LAVA : ChunkTerrain.WATER;
    }

    private int localLevel(int x, int y, int z, int globalLevel, int lowestSurface, boolean underWater) {
        if (functions.biomeErosion.compute(sampler) < -0.225F && functions.biomeDepth.compute(sampler) > 0.9F) {
            return NO_FLUID;
        }
        double exposure = 0.0;
        if (underWater) {
            double cover = (lowestSurface + 8 - y) / 64.0;
            exposure = 1.0 - Math.max(0.0, Math.min(1.0, cover));
        }
        double flooded = Math.max(-1.0, Math.min(1.0, functions.floodedness.compute(sampler)));
        if (flooded > 0.8 + exposure * (-0.3 - 0.8)) {
            return globalLevel;
        }
        if (flooded > 0.4 + exposure * (-0.8 - 0.4)) {
            int band = Math.floorDiv(y, 40);
            sampler.at(Math.floorDiv(x, 16), band, Math.floorDiv(z, 16));
            double spread = functions.fluidSpread.compute(sampler) * 10.0;
            int level = band * 40 + 20 + (int) Math.floor(spread / 3.0) * 3;
            return Math.min(lowestSurface, level);
        }
        return NO_FLUID;
    }
}
