package com.marrybye.retromcrenewed.modules.terrain.world;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

import com.marrybye.retromcrenewed.modules.terrain.TerrainConfig;
import com.marrybye.retromcrenewed.modules.terrain.TerrainModule;
import com.marrybye.retromcrenewed.modules.terrain.continents.ContinentLayout;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;

/** Generation settings of one world. They are copied from the config once, so a world never changes halfway. */
public final class WorldOptions {

    /** The name is that of the mod before it became a part of this one. */
    private static final String FILE = "tectoniccontinents.properties";

    /** The layout of biomes, which changed once: worlds from before keep {@link #COLUMNS}. */
    private static final String LAYOUT = "biomes.layout";
    private static final int COLUMNS = 1;
    private static final int REGIONS = 2;

    private int layout = REGIONS;
    public boolean tectonicEnabled = TerrainConfig.tectonicEnabled;
    public boolean continentsEnabled = TerrainConfig.continentsEnabled;
    public int snowStartOffset = TerrainConfig.snowStartOffset;
    public final TerrainFunctions.TectonicOptions tectonic = new TerrainFunctions.TectonicOptions();
    public final ContinentLayout.Options continents = new ContinentLayout.Options();

    private WorldOptions(boolean large) {
        tectonic.verticalMultiplier = exact(TerrainConfig.verticalMultiplier);
        tectonic.erosionScale = exact(TerrainConfig.erosionScale);
        tectonic.oceanDepth = exact(TerrainConfig.oceanDepth);
        tectonic.deepOceanDepth = exact(TerrainConfig.deepOceanDepth);
        tectonic.desertDunes = TerrainConfig.desertDunes;
        tectonic.undergroundRivers = TerrainConfig.undergroundRivers;
        tectonic.lavaRivers = TerrainConfig.lavaRivers;
        continents.continentScale = (large ? TerrainConfig.largeContinentScale : TerrainConfig.continentScale) / 100.0;
        continents.minDistance = large ? TerrainConfig.largeMinDistance : TerrainConfig.minDistance;
        continents.maxDistance = large ? TerrainConfig.largeMaxDistance : TerrainConfig.maxDistance;
        continents.spawnIslandSize = (large ? TerrainConfig.largeSpawnIslandSize : TerrainConfig.spawnIslandSize)
            / 100.0;
        continents.islandScale = (large ? TerrainConfig.largeIslandScale : TerrainConfig.islandScale) / 100.0;
        continents.islandAmount = (large ? TerrainConfig.largeIslandAmount : TerrainConfig.islandAmount) / 100.0;
    }

    /** Whether the world has regions of biomes and rough coasts. */
    public boolean hasBiomeRegions() {
        return layout >= REGIONS;
    }

    /** Keeps the decimal value the player sees, although sliders only have the precision of a float. */
    private static double exact(double value) {
        return Double.parseDouble(Float.toString((float) value));
    }

    /** Reads the options saved in a world, or saves the current config there when the world is new. */
    public static WorldOptions forWorld(File directory, boolean large) {
        WorldOptions options = new WorldOptions(large);
        if (directory == null) {
            return options;
        }
        File file = new File(directory, FILE);
        if (file.exists()) {
            Properties saved = new Properties();
            try (InputStream in = new FileInputStream(file)) {
                saved.load(in);
                options.layout = COLUMNS;
                options.exchange(new Reader(saved));
            } catch (IOException | IllegalArgumentException e) {
                // Generating with other settings would leave permanent seams in the terrain.
                throw new IllegalStateException("Cannot read the world generation settings " + file, e);
            }
        } else {
            Properties saved = new Properties();
            options.exchange(new Writer(saved));
            directory.mkdirs();
            try (OutputStream out = new FileOutputStream(file)) {
                saved.store(out, "Generation settings of this world. Changing them creates seams between chunks.");
            } catch (IOException e) {
                TerrainModule.LOG.error("Cannot save the world generation settings {}", file, e);
            }
        }
        return options;
    }

    private void exchange(Access a) {
        layout = (int) a.number(LAYOUT, layout);
        continents.roughCoasts = hasBiomeRegions();
        tectonicEnabled = a.flag("tectonic.enabled", tectonicEnabled);
        tectonic.verticalMultiplier = a.number("tectonic.vertical_multiplier", tectonic.verticalMultiplier);
        tectonic.erosionScale = a.number("tectonic.erosion_scale", tectonic.erosionScale);
        tectonic.oceanDepth = a.number("tectonic.ocean_depth", tectonic.oceanDepth);
        tectonic.deepOceanDepth = a.number("tectonic.deep_ocean_depth", tectonic.deepOceanDepth);
        tectonic.desertDunes = a.flag("tectonic.desert_dunes", tectonic.desertDunes);
        tectonic.undergroundRivers = a.flag("tectonic.underground_rivers", tectonic.undergroundRivers);
        tectonic.lavaRivers = a.flag("tectonic.lava_rivers", tectonic.lavaRivers);
        snowStartOffset = (int) a.number("tectonic.snow_start_offset", snowStartOffset);
        continentsEnabled = a.flag("continents.enabled", continentsEnabled);
        continents.continentScale = a.number("continents.continent_scale", continents.continentScale);
        continents.minDistance = a.number("continents.min_distance", continents.minDistance);
        continents.maxDistance = a.number("continents.max_distance", continents.maxDistance);
        continents.spawnIslandSize = a.number("continents.spawn_island_size", continents.spawnIslandSize);
        continents.islandScale = a.number("continents.island_scale", continents.islandScale);
        continents.islandAmount = a.number("continents.island_amount", continents.islandAmount);
    }

    private interface Access {

        boolean flag(String key, boolean value);

        double number(String key, double value);
    }

    private static final class Reader implements Access {

        private final Properties saved;

        Reader(Properties saved) {
            this.saved = saved;
        }

        @Override
        public boolean flag(String key, boolean value) {
            return Boolean.parseBoolean(saved.getProperty(key, Boolean.toString(value)));
        }

        @Override
        public double number(String key, double value) {
            return Double.parseDouble(saved.getProperty(key, Double.toString(value)));
        }
    }

    private static final class Writer implements Access {

        private final Properties saved;

        Writer(Properties saved) {
            this.saved = saved;
        }

        @Override
        public boolean flag(String key, boolean value) {
            saved.setProperty(key, Boolean.toString(value));
            return value;
        }

        @Override
        public double number(String key, double value) {
            saved.setProperty(key, Double.toString(value));
            return value;
        }
    }
}
