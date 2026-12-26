package com.marrybye.retromcrenewed.modules.terrain.shape;

import com.marrybye.retromcrenewed.modules.terrain.density.DensityGraph;
import com.marrybye.retromcrenewed.modules.terrain.density.Point;

/** Fills one chunk with stone, fluids and air. */
public final class ChunkTerrain {

    public static final byte AIR = 0;
    public static final byte STONE = 1;
    public static final byte WATER = 2;
    public static final byte LAVA = 3;

    private static final int CELL = 4;
    private static final int CORNERS = 5;
    /** No local fluid level can reach a block this far above the terrain. */
    private static final int OPEN_SKY = 40;

    private final TerrainFunctions functions;
    private final WorldShape shape;
    private final int layers;
    private final int leading;

    public ChunkTerrain(TerrainFunctions functions, WorldShape shape) {
        this.functions = functions;
        this.shape = shape;
        this.layers = shape.height / WorldShape.CELL_HEIGHT;
        this.leading = DensityGraph.leadingInterpolated(functions.finalDensity);
    }

    /** @return materials indexed by {@code (x * 16 + z) * height + (y - minY)} */
    public byte[] generate(int chunkX, int chunkZ) {
        int height = shape.height;
        byte[] result = new byte[256 * height];
        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        Point p = functions
            .createPoint((chunkX << 2) - Aquifer.QUARTS_BEFORE, (chunkZ << 2) - Aquifer.QUARTS_BEFORE, Aquifer.QUARTS);
        Aquifer aquifer = new Aquifer(functions, shape, chunkX, chunkZ);

        int count = functions.graph.interpolatedCount();
        int cornerLayers = layers + 1;
        double[][] corners = new double[count][CORNERS * CORNERS * cornerLayers];
        int highest = Integer.MIN_VALUE;
        for (int cx = 0; cx < CORNERS; cx++) {
            for (int cz = 0; cz < CORNERS; cz++) {
                int x = startX + cx * CELL;
                int z = startZ + cz * CELL;
                highest = Math.max(highest, aquifer.surfaceLevel(x, z));
                for (int cy = 0; cy < cornerLayers; cy++) {
                    aquifer.place(p, x, shape.minY + cy * WorldShape.CELL_HEIGHT, z);
                    functions.graph.computeCorner(p, corners, (cx * CORNERS + cz) * cornerLayers + cy);
                }
            }
        }

        int openSky = Math.max(highest + OPEN_SKY, WorldShape.SEA_LEVEL);
        double[] values = new double[count];
        for (int cy = 0; cy < layers; cy++) {
            int cellY = shape.minY + cy * WorldShape.CELL_HEIGHT;
            for (int cx = 0; cx < CELL; cx++) {
                for (int cz = 0; cz < CELL; cz++) {
                    int index = (cx * CORNERS + cz) * cornerLayers + cy;
                    if (cellY >= openSky && isOpen(corners[leading], index, cornerLayers)) {
                        continue;
                    }
                    fillCell(result, p, aquifer, corners, values, index, startX, startZ, cx, cellY, cz);
                }
            }
        }
        DensityGraph.useInterpolated(p, null);
        return result;
    }

    private void fillCell(byte[] result, Point p, Aquifer aquifer, double[][] corners, double[] values, int index,
        int startX, int startZ, int cx, int cellY, int cz) {
        int cornerLayers = layers + 1;
        int nextZ = index + cornerLayers;
        int nextX = index + CORNERS * cornerLayers;
        int nextXZ = nextX + cornerLayers;
        for (int dx = 0; dx < CELL; dx++) {
            double tx = dx / (double) CELL;
            for (int dz = 0; dz < CELL; dz++) {
                double tz = dz / (double) CELL;
                int localX = cx * CELL + dx;
                int localZ = cz * CELL + dz;
                int column = (localX * 16 + localZ) * shape.height;
                for (int dy = 0; dy < WorldShape.CELL_HEIGHT; dy++) {
                    double ty = dy / (double) WorldShape.CELL_HEIGHT;
                    for (int i = 0; i < values.length; i++) {
                        double[] c = corners[i];
                        double a = lerp(ty, c[index], c[index + 1]);
                        double b = lerp(ty, c[nextX], c[nextX + 1]);
                        double d = lerp(ty, c[nextZ], c[nextZ + 1]);
                        double e = lerp(ty, c[nextXZ], c[nextXZ + 1]);
                        values[i] = lerp(tz, lerp(tx, a, b), lerp(tx, d, e));
                    }
                    int y = cellY + dy;
                    aquifer.place(p, startX + localX, y, startZ + localZ);
                    DensityGraph.useInterpolated(p, values);
                    double density = functions.finalDensity.compute(p);
                    result[column + y - shape.minY] = density > 0.0 ? STONE : aquifer.fluidAt(p, y, density);
                }
            }
        }
    }

    private static boolean isOpen(double[] c, int index, int cornerLayers) {
        int nextX = index + CORNERS * cornerLayers;
        for (int up = 0; up <= 1; up++) {
            if (c[index + up] > 0.0 || c[index + cornerLayers + up] > 0.0
                || c[nextX + up] > 0.0
                || c[nextX + cornerLayers + up] > 0.0) {
                return false;
            }
        }
        return true;
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }
}
