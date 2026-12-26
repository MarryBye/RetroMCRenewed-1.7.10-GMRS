package com.marrybye.retromcrenewed.modules.terrain.shape;

/**
 * Maps world heights to the heights the original terrain functions expect.
 *
 * <p>
 * The middle of the world is unchanged. Near the top and the bottom the original height advances faster than the block
 * height, which squeezes the highest peaks and the deepest ocean floors into 256 blocks.
 */
public final class WorldShape {

    public static final int CELL_HEIGHT = 8;
    public static final int SEA_LEVEL = 63;

    /** The world of 1.21, used to compare results with the original. */
    public static final WorldShape MODERN = new WorldShape(-64, 384, -64.0, -64.0, 320.0, 320.0, 0, 1.0, -54, -10);

    public final int minY;
    public final int height;
    /** Blocks below this height are lava instead of air or water. */
    public final int lavaLevel;
    /** Local fluid levels at or below this height may be lava. */
    public final int deepFluidLevel;

    private static final double DEFAULT_MULTIPLIER = 1.125;
    /** Highest value of the Tectonic terrain spline. */
    private static final double HIGHEST_SPLINE = 1.1;

    /** Lowest ocean floor in the 256-block world, above the bedrock. */
    private static final double LOWEST_FLOOR = 7.0;
    /** The height where the squeeze of the ocean depths begins. */
    private static final double DEPTHS = 40.0;
    /** Noise lowers the ocean floor by up to this much. */
    private static final double FLOOR_NOISE = 16.0;

    /** Lowest ocean floor that leaves enough ground above lava rivers, which reach up to height 22. */
    private static final double RIVER_COVER = 30.0;

    private final int bottomShift;
    private final double floorScale;
    private final double lowerBend;
    private final double upperBend;
    private final double lowerCurve;
    private final double upperCurve;

    private WorldShape(int minY, int height, double lowerBend, double originalBottom, double upperBend,
        double originalTop, int bottomShift, double floorScale, int lavaLevel, int deepFluidLevel) {
        this.minY = minY;
        this.height = height;
        this.lowerBend = lowerBend;
        this.upperBend = upperBend;
        this.bottomShift = bottomShift;
        this.floorScale = floorScale;
        this.lavaLevel = lavaLevel;
        this.deepFluidLevel = deepFluidLevel;
        double below = lowerBend - minY;
        double above = minY + height - upperBend;
        lowerCurve = below == 0.0 ? 0.0 : (minY - originalBottom) / (below * below);
        upperCurve = above == 0.0 ? 0.0 : (originalTop - minY - height) / (above * above);
    }

    /** The world of 1.7.10, with room for the highest peaks and the deepest ocean the options allow. */
    public static WorldShape classic(TerrainFunctions.TectonicOptions options) {
        double extraHeight = Math.max(0.0, options.verticalMultiplier - DEFAULT_MULTIPLIER) * HIGHEST_SPLINE * 128.0;
        double ocean = Math
            .max(-0.75, options.verticalMultiplier * Math.min(options.oceanDepth, options.deepOceanDepth));
        double oceanFloor = 128.0 * (0.49625 + ocean);
        double squeeze = DEPTHS / (DEPTHS - LOWEST_FLOOR);
        double bottom = -Math.max(0.0, LOWEST_FLOOR - oceanFloor + FLOOR_NOISE) * squeeze * squeeze;
        return new WorldShape(0, 256, DEPTHS, bottom, 176.0, 380.0 + extraHeight, 64, 3.0, 11, 24);
    }

    /** True when the ocean floor is close to the bottom of the world, unlike in 1.21. */
    public boolean isCompact() {
        return bottomShift != 0;
    }

    /** Original terrain height for a block height. Continuous, with slope 1 in the unchanged part. */
    public double toOriginal(double y) {
        if (y < lowerBend) {
            double d = lowerBend - y;
            return y - lowerCurve * d * d;
        } else if (y > upperBend) {
            double d = y - upperBend;
            return y + upperCurve * d * d;
        }
        return y;
    }

    /**
     * Original height for the gradient that closes the terrain over the lowest 24 blocks. In the 256-block world the
     * ocean floor is that low, so the gradient takes only 8 blocks there and leaves the shape of the floor alone.
     */
    public double toOriginalFloor(double y) {
        return -64.0 + (y - minY) * floorScale;
    }

    /**
     * Height above the original world bottom for a block height, for the lava rivers. Under a deep ocean of the
     * 256-block world the rivers sink with the floor, so they never cut into it.
     *
     * @param surface original height of the terrain in this column
     */
    public double toOriginalFromBottom(double y, double surface) {
        if (!isCompact()) {
            return y;
        }
        double floor = surface >= lowerBend ? surface
            : lowerBend + (1.0 - Math.sqrt(1.0 + 4.0 * lowerCurve * (lowerBend - surface))) / (2.0 * lowerCurve);
        return y - bottomShift + Math.max(0.0, RIVER_COVER - floor);
    }
}
