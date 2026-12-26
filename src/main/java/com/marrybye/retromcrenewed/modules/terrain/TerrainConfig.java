package com.marrybye.retromcrenewed.modules.terrain;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Settings for new worlds of our world types. Every world keeps the settings that it was created with. */
public final class TerrainConfig {

    public static final OptionFile FILE = new OptionFile("terrain", TerrainConfig.class).legacy("tectoniccontinents");

    @Option(category = "tectonic", comment = "Terrain of Tectonic.", legacy = "tectonic.enabled")
    public static boolean tectonicEnabled = true;
    @Option(
        category = "tectonic",
        comment = "Higher values stretch the terrain vertically.",
        min = 0.25D,
        max = 2.0D,
        step = 0.025D,
        legacy = "tectonic.vertical_multiplier")
    public static double verticalMultiplier = 1.125D;
    @Option(
        category = "tectonic",
        comment = "Lower values make mountain ranges thicker and the space between them wider.",
        min = 0.05D,
        max = 1.0D,
        legacy = "tectonic.erosion_scale")
    public static double erosionScale = 0.25D;
    @Option(
        category = "tectonic",
        comment = "The vanilla 1.21 value is -0.12.",
        min = -0.6D,
        max = -0.05D,
        legacy = "tectonic.ocean_depth")
    public static double oceanDepth = -0.15D;
    @Option(
        category = "tectonic",
        comment = "The vanilla 1.21 value is -0.22.",
        min = -0.6D,
        max = -0.05D,
        legacy = "tectonic.deep_ocean_depth")
    public static double deepOceanDepth = -0.45D;
    @Option(category = "tectonic", comment = "Dunes in deserts.", legacy = "tectonic.desert_dunes")
    public static boolean desertDunes = true;
    @Option(
        category = "tectonic",
        comment = "Rivers that continue through mountains in caves.",
        legacy = "tectonic.underground_rivers")
    public static boolean undergroundRivers = true;
    @Option(category = "tectonic", comment = "Rivers of lava deep underground.", legacy = "tectonic.lava_rivers")
    public static boolean lavaRivers = true;
    @Option(
        category = "tectonic",
        comment = "How many blocks higher snow starts to cover mountains.",
        max = 256,
        legacy = "tectonic.snow_start_offset")
    public static int snowStartOffset = 128;

    @Option(
        category = "continents",
        comment = "Surround continents and islands with oceans.",
        legacy = "continents.enabled")
    public static boolean continentsEnabled = true;
    @Option(
        category = "continents",
        comment = "Size of continents in percent.",
        min = 25,
        max = 400,
        legacy = "continents.continent_scale")
    public static int continentScale = 100;
    @Option(
        category = "continents",
        comment = "Least width of the sea between neighbouring continents in blocks.",
        min = 200,
        max = 10000,
        legacy = "continents.min_distance")
    public static int minDistance = 400;
    @Option(
        category = "continents",
        comment = "Greatest width of the sea between neighbouring continents in blocks.",
        min = 200,
        max = 10000,
        legacy = "continents.max_distance")
    public static int maxDistance = 1500;
    @Option(
        category = "continents",
        comment = "Size of the continent at the world origin in percent.",
        min = 25,
        max = 400,
        legacy = "continents.spawn_island_size")
    public static int spawnIslandSize = 100;
    @Option(
        category = "continents",
        comment = "Size of islands away from continents in percent.",
        min = 25,
        max = 400,
        legacy = "continents.island_scale")
    public static int islandScale = 100;
    @Option(
        category = "continents",
        comment = "Amount of islands away from continents in percent.",
        min = 25,
        max = 200,
        legacy = "continents.island_amount")
    public static int islandAmount = 100;

    @Option(
        category = "largeBiomes",
        comment = "Size of continents in percent.",
        min = 25,
        max = 400,
        legacy = "continents_large_biomes.continent_scale")
    public static int largeContinentScale = 100;
    @Option(
        category = "largeBiomes",
        comment = "Least width of the sea between neighbouring continents in blocks.",
        min = 200,
        max = 10000,
        legacy = "continents_large_biomes.min_distance")
    public static int largeMinDistance = 400;
    @Option(
        category = "largeBiomes",
        comment = "Greatest width of the sea between neighbouring continents in blocks.",
        min = 200,
        max = 10000,
        legacy = "continents_large_biomes.max_distance")
    public static int largeMaxDistance = 1500;
    @Option(
        category = "largeBiomes",
        comment = "Size of the continent at the world origin in percent.",
        min = 25,
        max = 400,
        legacy = "continents_large_biomes.spawn_island_size")
    public static int largeSpawnIslandSize = 100;
    @Option(
        category = "largeBiomes",
        comment = "Size of islands away from continents in percent.",
        min = 25,
        max = 400,
        legacy = "continents_large_biomes.island_scale")
    public static int largeIslandScale = 100;
    @Option(
        category = "largeBiomes",
        comment = "Amount of islands away from continents in percent.",
        min = 25,
        max = 200,
        legacy = "continents_large_biomes.island_amount")
    public static int largeIslandAmount = 100;

    @Option(
        category = "biomes",
        comment = "Biomes to add when they do not appear on their own. Names or ids separated by commas.",
        legacy = "biomes.included")
    public static String includedBiomes = "";
    @Option(
        category = "biomes",
        comment = "Biomes that must not appear. Names or ids separated by commas.",
        legacy = "biomes.excluded")
    public static String excludedBiomes = "";

    private TerrainConfig() {}

    public static List<String> split(String names) {
        return Arrays.stream(names.split(","))
            .map(String::trim)
            .filter(name -> !name.isEmpty())
            .collect(Collectors.toList());
    }
}
