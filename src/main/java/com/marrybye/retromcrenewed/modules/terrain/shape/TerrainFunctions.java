package com.marrybye.retromcrenewed.modules.terrain.shape;

import java.util.HashMap;
import java.util.Map;

import com.marrybye.retromcrenewed.modules.terrain.density.Density;
import com.marrybye.retromcrenewed.modules.terrain.density.DensityGraph;
import com.marrybye.retromcrenewed.modules.terrain.density.GraphLoader;
import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.density.Point;
import com.marrybye.retromcrenewed.modules.terrain.noise.Xoroshiro;

/** Every density function the generator needs for one world. Immutable and safe to share between threads. */
public final class TerrainFunctions {

    /** Depth at which the density without jagged peaks counts as the surface: (0.390625 + 0.7) / 4 / 6. */
    private static final double SURFACE_DEPTH = 1.090625 / 24.0;

    final DensityGraph graph;
    final Density finalDensity;
    final Density offset;
    final Density barrier;
    final Density floodedness;
    final Density fluidSpread;
    final Density lava;
    final Density biomeErosion;
    final Density biomeDepth;
    final Xoroshiro.Factory aquiferRandom;

    private final Density temperature;
    private final Density humidity;
    private final Density continents;
    private final Density ridges;

    /** @param continentLayout replacement for the Tectonic continents function, or null to keep it */
    public TerrainFunctions(NoiseSource noises, TectonicOptions options, boolean large, Density continentLayout) {
        GraphLoader loader = new GraphLoader(noises, options.toMap());
        graph = loader.graph();
        String size = large ? "overworld_large_biomes" : "overworld";
        if (continentLayout != null) {
            loader.replace("tectonic:overworld/continents", continentLayout);
            loader.replace("tectonic:overworld_large_biomes/continents", continentLayout);
        }
        String router = "minecraft:" + size + "/noise_router/";
        String shared = "minecraft:overworld/noise_router/";
        finalDensity = loader.load(router + "final_density");
        floodedness = loader.load(router + "fluid_level_floodedness");
        temperature = loader.load(router + "temperature");
        humidity = loader.load(router + "vegetation");
        biomeDepth = loader.load(router + "depth");
        biomeErosion = loader.load(shared + "erosion");
        ridges = loader.load(shared + "ridges");
        barrier = loader.load(shared + "barrier");
        fluidSpread = loader.load(shared + "fluid_level_spread");
        lava = loader.load(shared + "lava");
        offset = loader.load("tectonic:" + size + "/spline/offset");
        continents = loader.load(shared + "continents");
        aquiferRandom = noises.positional("minecraft:aquifer");
    }

    public Point createPoint(int quartX, int quartZ, int quartSize) {
        return new Point(graph, quartX, quartZ, quartSize);
    }

    /** Samples the climate at the surface of a column. Coordinates should be multiples of 4. */
    public void sampleClimate(Point p, int x, int z, Climate out) {
        p.at(x, 0.0, z);
        out.temperature = temperature.compute(p);
        out.humidity = humidity.compute(p);
        out.continents = continents.compute(p);
        out.erosion = biomeErosion.compute(p);
        out.ridges = ridges.compute(p);
        out.surface = surfaceHeight(p);
    }

    /** Original height of the terrain without jagged peaks at the column the point is on. */
    double surfaceHeight(Point p) {
        return 128.0 * (1.0 + offset.compute(p) - SURFACE_DEPTH);
    }

    /** Values of the Tectonic options. The names are the ones used by the bundled data. */
    public static final class TectonicOptions {

        public double verticalMultiplier = 1.125;
        public double erosionScale = 0.25;
        public double oceanDepth = -0.15;
        public double deepOceanDepth = -0.45;
        public boolean desertDunes = true;
        public boolean undergroundRivers = true;
        public boolean lavaRivers = true;

        Map<String, Double> toMap() {
            Map<String, Double> map = new HashMap<>();
            map.put("final_multiplier", verticalMultiplier);
            map.put("erosion_scale", erosionScale);
            map.put("ocean_depth", oceanDepth);
            map.put("deep_ocean_depth", deepOceanDepth);
            map.put("desert_dunes", desertDunes ? 1.0 : 0.0);
            map.put("underground_rivers", undergroundRivers ? 1.0 : 0.0);
            map.put("lava_rivers", lavaRivers ? 1.0 : 0.0);
            return map;
        }
    }
}
