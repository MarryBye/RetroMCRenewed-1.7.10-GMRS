package com.marrybye.retromcrenewed.modules.terrain.continents;

import com.marrybye.retromcrenewed.modules.terrain.density.Density;
import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.density.Point;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.noise.Xoroshiro;

/**
 * Places continents and islands in an ocean that covers the whole world.
 *
 * <p>
 * The result is a "continentalness" value: below -0.455 is deep ocean, -0.19 is the coast, above 0.3 is far inland.
 * Continents stand on a triangular grid with irregular positions, sizes and coasts, so the next one is never too far
 * away. The first continent is at the world origin. Small islands come from a separate noise and fade out near
 * continents.
 */
public final class ContinentLayout extends Density {

    public static final double COAST = -0.19;

    /** Mean radius of a continent of the default size, in blocks. */
    private static final double RADIUS = 1250.0;
    /** Height of the triangles of a grid with unit sides. */
    private static final double ROW = Math.sqrt(3.0) / 2.0;
    /** How far a continent can be from its place on the grid, relative to the spacing. */
    private static final double SHIFT = 0.24;
    /** Continents further than this from a point, relative to the spacing, are never its nearest two. */
    private static final double REACH = 1.75;
    /** How much the radius of a continent can differ from the mean one. */
    private static final double SIZE_VARIATION = 0.2;
    /** Change of the radius along the coast at a noise value of 1. */
    private static final double COAST_VARIATION = 0.5;
    /** Bends the straits between continents, in blocks at a noise value of 1. */
    private static final double BEND = 260.0;
    /** Depth of the bays that make straits wider in places, in blocks at a noise value of 1. */
    private static final double BAYS = 700.0;
    /** Capes and coves, in blocks at a noise value of 1, and how much closer together they are than the waves. */
    private static final double ROUGHNESS = 150.0;
    private static final double ROUGHNESS_SCALE = 5.0;
    /** The bends and flooded low coasts move the real shore, so the distance limits are stricter by this much. */
    private static final double MARGIN = 40.0;

    /** Distance inland relative to the radius, and distance offshore in blocks, to continentalness. */
    private static final double[] INLAND = { 0.0, 0.1, 0.35, 1.0 };
    private static final double[] INLAND_VALUES = { COAST, -0.05, 0.16, 0.5 };
    private static final double[] OFFSHORE = { 0.0, 260.0, 650.0, 850.0 };
    private static final double[] OFFSHORE_VALUES = { COAST, -0.455, -1.05, -1.2 };

    private final DoubleNoise coast;
    private final DoubleNoise bend;
    private final DoubleNoise bays;
    private final DoubleNoise shelf;
    private final DoubleNoise islands;
    private final DoubleNoise islandGroups;
    private final Xoroshiro.Factory random;
    private final double radius;
    private final double spawnRadius;
    private final double spacing;
    private final double jitter;
    private final double minGap;
    private final double maxGap;
    private final double originX;
    private final double originZ;
    private final double coastScale;
    private final double islandScale;
    private final double islandAmount;
    private final double roughness;

    public ContinentLayout(NoiseSource noises, Options options, boolean large) {
        String prefix = "tectoniccontinents:";
        coast = noises.create(prefix + "coast", -11, 1, 0.9, 0.8, 0.6, 0.5, 0.4);
        bend = noises.create(prefix + "bend", -11, 1, 0.5, 0.25);
        bays = noises.create(prefix + "bays", -10, 1, 0.8, 0.5, 0.3);
        shelf = noises.create(prefix + "shelf", -10, 1, 1);
        islands = noises.create(prefix + "islands", -9, 1, 1, 0.8, 0.6);
        islandGroups = noises.create(prefix + "island_groups", -12, 1, 1);
        random = noises.positional(prefix + "continents");
        double size = large ? 4.0 : 1.0;
        radius = RADIUS * size * Math.sqrt(options.continentScale);
        spawnRadius = RADIUS * size * Math.sqrt(options.spawnIslandSize);
        roughness = options.roughCoasts
            ? ROUGHNESS * Math.max(0.0, Math.min(1.0, (options.maxDistance - options.minDistance) / 1100.0))
            : 0.0;
        // Two capes can stand opposite each other.
        double capes = roughness * 0.7;
        minGap = 1.15 * options.minDistance + MARGIN + capes;
        maxGap = Math.max(minGap, options.maxDistance - 4.0 * MARGIN - capes);
        spacing = 2.0 * radius + minGap + 0.45 * (maxGap - minGap);
        // The second limit keeps wide seas from pushing continents so close that one of them sinks.
        jitter = Math.min(SHIFT * spacing, 0.46 * Math.min(radius, spawnRadius) + 0.3 * (maxGap - minGap));
        // Keeps the centre of the first continent exactly at the origin.
        originX = BEND * bend.sample(0.0, 0.0, 0.0);
        originZ = BEND * bend.sample(0.0, 4096.0, 0.0);
        coastScale = 1.0 / (size * Math.sqrt(options.continentScale));
        islandScale = 1.2 / (size * Math.sqrt(options.islandScale));
        islandAmount = (options.islandAmount - 1.0) * (options.islandAmount > 1.0 ? 0.13 : 0.25);
    }

    @Override
    public double compute(Point p) {
        return sample(p.x, p.z);
    }

    @Override
    protected boolean isFlat() {
        return true;
    }

    public double sample(double x, double z) {
        if (roughness > 0.0) {
            double nx = x * ROUGHNESS_SCALE;
            double nz = z * ROUGHNESS_SCALE;
            x += roughness * coast.sample(nx, 512.0, nz);
            z += roughness * coast.sample(nx, 1536.0, nz);
        }
        double continent = continent(x, z);
        return Math.max(continent, island(x, z, continent));
    }

    private double continent(double worldX, double worldZ) {
        double x = worldX + BEND * bend.sample(worldX, 0.0, worldZ) - originX;
        double z = worldZ + BEND * bend.sample(worldX, 4096.0, worldZ) - originZ;
        // The grid is moved outwards or inwards to make room for a first continent of another size.
        double push = spawnRadius - radius;
        double fromOrigin = Math.sqrt(x * x + z * z);
        double pull = fromOrigin > 0.0 ? Math.max(0.0, fromOrigin - push) / fromOrigin : 0.0;
        double gridX = x * pull / spacing;
        double gridZ = z * pull / spacing;
        int row = (int) Math.round(gridZ / ROW);
        int column = (int) Math.round(gridX - row * 0.5);

        double nearest = Double.MAX_VALUE;
        double second = Double.MAX_VALUE;
        double size = radius;
        for (int r = row - 2; r <= row + 2; r++) {
            for (int c = column - 2; c <= column + 2; c++) {
                double offX = c + r * 0.5 - gridX;
                double offZ = r * ROW - gridZ;
                if (offX * offX + offZ * offZ > REACH * REACH) {
                    continue;
                }
                double cx = 0.0;
                double cz = 0.0;
                double cellSize = spawnRadius;
                if (r != 0 || c != 0) {
                    Xoroshiro cell = random.at(c, 0, r);
                    double angle = cell.nextDouble() * 2.0 * Math.PI;
                    double shift = Math.sqrt(cell.nextDouble()) * jitter;
                    cx = (c + r * 0.5) * spacing + Math.cos(angle) * shift;
                    cz = r * ROW * spacing + Math.sin(angle) * shift;
                    double length = Math.sqrt(cx * cx + cz * cz);
                    cx += cx / length * push;
                    cz += cz / length * push;
                    cellSize = radius * (1.0 + SIZE_VARIATION * (2.0 * cell.nextDouble() - 1.0));
                }
                double dx = x - cx;
                double dz = z - cz;
                double shore = Math.sqrt(dx * dx + dz * dz) - cellSize;
                if (shore < nearest) {
                    second = nearest;
                    nearest = shore;
                    size = cellSize;
                } else if (shore < second) {
                    second = shore;
                }
            }
        }

        // Waves of the coast and bays fade towards the centre, so the centre itself is always land.
        double centre = Math.min(1.0, (nearest + size) / size * 2.0);
        double wave = COAST_VARIATION * radius * centre * coast.sample(x * coastScale, 0.0, z * coastScale);
        double inland = -nearest + wave;
        // Half of the way to the coast of the next continent. By the triangle inequality, points of two continents that
        // both pass the first limit are at least minGap apart. The second limit fills seas that are too wide.
        double border = (second - nearest) * 0.5;
        double bay = BAYS * centre * Math.max(0.0, bays.sample(worldX, 0.0, worldZ));
        inland = Math.min(inland, border - minGap * 0.5) - bay;
        inland = Math.max(inland, border - maxGap * 0.5);
        if (inland >= 0.0) {
            return line(INLAND, INLAND_VALUES, inland / size);
        }
        double steepness = 1.0 + 0.6 * shelf.sample(x, 0.0, z);
        return line(OFFSHORE, OFFSHORE_VALUES, -inland * Math.max(0.4, steepness));
    }

    private double island(double x, double z, double continent) {
        double shore = (COAST - 0.12 - continent) / 0.3;
        if (shore <= 0.0) {
            return -2.0;
        }
        double ix = x * islandScale;
        double iz = z * islandScale;
        double peak = islands.sample(ix, 0.0, iz);
        double group = islandGroups.sample(ix, 0.0, iz);
        // Squaring keeps most of the sea empty and makes the few high spots steep.
        double height = 1.8 * peak * peak + 0.8 * group + islandAmount - 0.82;
        return Math.min(height, 0.1) - 0.5 * (1.0 - Math.min(shore, 1.0));
    }

    private static double line(double[] positions, double[] values, double position) {
        for (int i = 1; i < positions.length; i++) {
            if (position < positions[i]) {
                double t = (position - positions[i - 1]) / (positions[i] - positions[i - 1]);
                return values[i - 1] + t * (values[i] - values[i - 1]);
            }
        }
        return values[values.length - 1];
    }

    /** Multipliers of the default sizes and amounts, 1 being the default, and distances in blocks. */
    public static final class Options {

        public double continentScale = 1.0;
        public double minDistance = 400.0;
        public double maxDistance = 1500.0;
        public double spawnIslandSize = 1.0;
        public double islandScale = 1.0;
        public double islandAmount = 1.0;
        /** Without it, coasts are partly straight. Worlds from before have none. */
        public boolean roughCoasts = true;
    }
}
