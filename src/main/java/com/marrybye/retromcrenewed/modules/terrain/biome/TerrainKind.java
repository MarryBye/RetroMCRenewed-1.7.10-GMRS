package com.marrybye.retromcrenewed.modules.terrain.biome;

import com.marrybye.retromcrenewed.modules.terrain.shape.Climate;

/** The kinds of surface 1.21 distinguishes when it places biomes. */
public enum TerrainKind {

    MUSHROOM_ISLAND,
    DEEP_OCEAN,
    OCEAN,
    RIVER,
    SWAMP,
    BEACH,
    STONY_SHORE,
    MIDDLE,
    BADLANDS,
    PLATEAU,
    SLOPE,
    PEAK,
    SHATTERED,
    SHATTERED_SAVANNA;

    public static final int BANDS = 5;

    /** It is frozen below this temperature. */
    static final double FROZEN = -0.45;
    private static final double[] TEMPERATURES = { FROZEN, -0.15, 0.2, 0.55 };
    private static final double[] HUMIDITIES = { -0.35, -0.1, 0.1, 0.3 };
    private static final double[] EROSIONS = { -0.78, -0.375, -0.2225, 0.05, 0.45, 0.55 };

    private static final int COAST = 0;
    private static final int NEAR_INLAND = 1;
    private static final int FAR_INLAND = 3;

    /** Temperature band from 0 (frozen) to 4 (hot). */
    public static int temperatureBand(Climate c) {
        return band(TEMPERATURES, c.temperature);
    }

    /** Humidity band from 0 (dry) to 4 (wet). */
    public static int humidityBand(Climate c) {
        return band(HUMIDITIES, c.humidity);
    }

    /** Whether the column is on the side of a ridge or river where 1.21 uses the rarer variant of a biome. */
    public static boolean isVariant(Climate c) {
        return c.ridges >= -0.05;
    }

    public static TerrainKind of(Climate c) {
        if (c.continents < -1.05) {
            return MUSHROOM_ISLAND;
        } else if (c.continents < -0.455) {
            return DEEP_OCEAN;
        } else if (c.continents < -0.19) {
            return OCEAN;
        }
        int inland = c.continents < -0.11 ? COAST
            : c.continents < 0.03 ? NEAR_INLAND : c.continents < 0.3 ? 2 : FAR_INLAND;
        int erosion = band(EROSIONS, c.erosion);
        int t = temperatureBand(c);
        int h = humidityBand(c);
        boolean variant = isVariant(c);
        double ridge = Math.abs(c.ridges);
        if (ridge < 0.05) {
            return valley(inland, erosion, t);
        } else if (ridge < 0.26666668) {
            return low(inland, erosion, t, h, variant);
        } else if (ridge < 0.4 || ridge >= 0.93333334) {
            return mid(inland, erosion, t, h, variant);
        } else if (ridge < 0.56666666 || ridge >= 0.7666667) {
            return high(inland, erosion, t, h, variant);
        }
        return peaks(inland, erosion, t, h, variant);
    }

    private static TerrainKind valley(int inland, int erosion, int t) {
        if (erosion <= 1) {
            return inland <= NEAR_INLAND ? RIVER : middleOrBadlands(t);
        }
        return erosion == 6 && inland != COAST && t > 0 ? SWAMP : RIVER;
    }

    private static TerrainKind low(int inland, int erosion, int t, int h, boolean variant) {
        if (inland == COAST) {
            return erosion <= 2 ? STONY_SHORE : erosion == 5 ? shatteredCoast(t, h, variant) : beach(t);
        }
        switch (erosion) {
            case 0:
            case 1:
                return inland == NEAR_INLAND ? middleOrBadlands(t) : middleBadlandsOrSlope(t);
            case 2:
            case 3:
                return inland == NEAR_INLAND ? MIDDLE : middleOrBadlands(t);
            case 5:
                return inland == NEAR_INLAND ? savannaOr(MIDDLE, t, h, variant) : MIDDLE;
            case 6:
                return t > 0 ? SWAMP : MIDDLE;
            default:
                return MIDDLE;
        }
    }

    private static TerrainKind mid(int inland, int erosion, int t, int h, boolean variant) {
        if (inland == COAST) {
            switch (erosion) {
                case 0:
                case 1:
                case 2:
                    return STONY_SHORE;
                case 3:
                    return MIDDLE;
                case 5:
                    return shatteredCoast(t, h, variant);
                default:
                    return variant ? MIDDLE : beach(t);
            }
        }
        switch (erosion) {
            case 0:
                return slope(t);
            case 1:
                return inland != FAR_INLAND ? middleBadlandsOrSlope(t) : t == 0 ? slope(t) : PLATEAU;
            case 2:
                return inland == NEAR_INLAND ? MIDDLE : inland == FAR_INLAND ? PLATEAU : middleOrBadlands(t);
            case 3:
                return inland == NEAR_INLAND ? MIDDLE : middleOrBadlands(t);
            case 5:
                return inland == NEAR_INLAND ? savannaOr(MIDDLE, t, h, variant) : shattered(t);
            case 6:
                return t > 0 ? SWAMP : MIDDLE;
            default:
                return MIDDLE;
        }
    }

    private static TerrainKind high(int inland, int erosion, int t, int h, boolean variant) {
        if (erosion <= 1) {
            if (inland == COAST) {
                return MIDDLE;
            } else if (inland == NEAR_INLAND) {
                return erosion == 0 ? slope(t) : middleBadlandsOrSlope(t);
            }
            return erosion == 0 ? peak(t) : slope(t);
        }
        return erosion == 5 && inland <= NEAR_INLAND ? savannaOr(MIDDLE, t, h, variant) : upland(inland, erosion, t);
    }

    private static TerrainKind peaks(int inland, int erosion, int t, int h, boolean variant) {
        if (erosion == 0) {
            return peak(t);
        } else if (erosion == 1) {
            return inland <= NEAR_INLAND ? middleBadlandsOrSlope(t) : peak(t);
        }
        return erosion == 5 && inland <= NEAR_INLAND ? savannaOr(shattered(t), t, h, variant)
            : upland(inland, erosion, t);
    }

    private static TerrainKind upland(int inland, int erosion, int t) {
        if (inland <= NEAR_INLAND) {
            return MIDDLE;
        }
        switch (erosion) {
            case 2:
                return PLATEAU;
            case 3:
                return inland == FAR_INLAND ? PLATEAU : middleOrBadlands(t);
            case 5:
                return shattered(t);
            default:
                return MIDDLE;
        }
    }

    private static TerrainKind middleOrBadlands(int t) {
        return t == 4 ? BADLANDS : MIDDLE;
    }

    private static TerrainKind middleBadlandsOrSlope(int t) {
        return t == 0 ? slope(t) : middleOrBadlands(t);
    }

    private static TerrainKind slope(int t) {
        return t >= 3 ? PLATEAU : SLOPE;
    }

    private static TerrainKind peak(int t) {
        return t == 4 ? BADLANDS : PEAK;
    }

    private static TerrainKind shattered(int t) {
        return t <= 2 ? SHATTERED : MIDDLE;
    }

    private static TerrainKind beach(int t) {
        return t == 4 ? MIDDLE : BEACH;
    }

    private static TerrainKind shatteredCoast(int t, int h, boolean variant) {
        return savannaOr(variant ? MIDDLE : beach(t), t, h, variant);
    }

    private static TerrainKind savannaOr(TerrainKind other, int t, int h, boolean variant) {
        return t > 1 && h < 4 && variant ? SHATTERED_SAVANNA : other;
    }

    private static int band(double[] limits, double value) {
        int i = 0;
        while (i < limits.length && value >= limits[i]) {
            i++;
        }
        return i;
    }
}
