package com.marrybye.retromcrenewed.modules.terrain.density;

/**
 * Mutable evaluation position together with the caches of one evaluation session. Density graphs are immutable and may
 * be
 * shared between threads; a point must stay on one thread.
 */
public final class Point {

    public int x;
    public int z;
    /** Height in the coordinates of the original 1.21 terrain. */
    public double y;
    /** Height counted from the original world bottom, for features that follow the bottom of the world. */
    public double bottomY;
    /** Height for the gradient that closes the terrain at the world bottom. */
    public double floorY;

    /** Values of the interpolated nodes at the current block, or null while cell corners are being filled. */
    double[] interpolated;

    final double[] cached;
    final long[] cacheKeys;
    private long columnKey = 1L;
    private long positionKey = 1L;

    private final int quartX;
    private final int quartZ;
    private final int quartSize;
    private final double[][] flat;

    /** @param quartX lowest quart (4-block) coordinate covered by the flat cache */
    public Point(DensityGraph graph, int quartX, int quartZ, int quartSize) {
        this.cached = new double[graph.slots()];
        this.cacheKeys = new long[graph.slots()];
        this.quartX = quartX;
        this.quartZ = quartZ;
        this.quartSize = quartSize;
        this.flat = new double[graph.flatSlots()][];
    }

    public Point at(int blockX, double height, double heightFromBottom, double floorHeight, int blockZ) {
        positionKey++;
        if (blockX != x || blockZ != z) {
            columnKey = positionKey;
        }
        x = blockX;
        z = blockZ;
        y = height;
        bottomY = heightFromBottom;
        floorY = floorHeight;
        return this;
    }

    /** Sets a height where no feature depends on the world bottom. */
    public Point at(int blockX, double height, int blockZ) {
        return at(blockX, height, height, height, blockZ);
    }

    double column(int slot, Density source) {
        if (cacheKeys[slot] == columnKey) {
            return cached[slot];
        }
        double value = source.compute(this);
        cached[slot] = value;
        cacheKeys[slot] = columnKey;
        return value;
    }

    double once(int slot, Density source) {
        if (cacheKeys[slot] == positionKey) {
            return cached[slot];
        }
        double value = source.compute(this);
        cached[slot] = value;
        cacheKeys[slot] = positionKey;
        return value;
    }

    double flat(int slot, Density source) {
        int qx = x >> 2;
        int qz = z >> 2;
        int ix = qx - quartX;
        int iz = qz - quartZ;
        if (ix < 0 || iz < 0 || ix >= quartSize || iz >= quartSize) {
            return atQuart(source, qx, qz);
        }
        double[] values = flat[slot];
        if (values == null) {
            values = new double[quartSize * quartSize];
            java.util.Arrays.fill(values, Double.NaN);
            flat[slot] = values;
        }
        int index = iz * quartSize + ix;
        double value = values[index];
        if (value != value) {
            value = atQuart(source, qx, qz);
            values[index] = value;
        }
        return value;
    }

    private double atQuart(Density source, int qx, int qz) {
        int oldX = x;
        int oldZ = z;
        double oldY = y;
        double oldBottom = bottomY;
        double oldFloor = floorY;
        long oldColumn = columnKey;
        long oldPosition = positionKey;
        double[] oldInterpolated = interpolated;
        interpolated = null;
        if (qx << 2 != oldX || qz << 2 != oldZ || oldY != 0.0) {
            keySource++;
            columnKey = -keySource;
            positionKey = -keySource;
            x = qx << 2;
            z = qz << 2;
            y = 0.0;
            bottomY = 0.0;
            floorY = 0.0;
        }
        double value = source.compute(this);
        x = oldX;
        z = oldZ;
        y = oldY;
        bottomY = oldBottom;
        floorY = oldFloor;
        columnKey = oldColumn;
        positionKey = oldPosition;
        interpolated = oldInterpolated;
        return value;
    }

    private long keySource = 1L;
}
