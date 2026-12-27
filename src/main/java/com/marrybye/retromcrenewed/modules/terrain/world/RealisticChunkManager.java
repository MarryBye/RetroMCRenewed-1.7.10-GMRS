package com.marrybye.retromcrenewed.modules.terrain.world;

import java.util.List;
import java.util.Random;

import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;

import com.marrybye.retromcrenewed.modules.terrain.TerrainConfig;
import com.marrybye.retromcrenewed.modules.terrain.biome.BiomeTable;
import com.marrybye.retromcrenewed.modules.terrain.biome.ClimateBiomeLayer;
import com.marrybye.retromcrenewed.modules.terrain.biome.ContinentBiomeLayer;
import com.marrybye.retromcrenewed.modules.terrain.biome.RegionBiomeLayer;
import com.marrybye.retromcrenewed.modules.terrain.continents.ContinentLayout;
import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.shape.ChunkTerrain;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;
import com.marrybye.retromcrenewed.modules.terrain.shape.WorldShape;

/** Vanilla biome lookup working on the biome layers of this mod. */
public final class RealisticChunkManager extends WorldChunkManager {

    /** The parent constructor asks for the layers before any field of this class can be set. */
    private static final ThreadLocal<Setup> SETUP = new ThreadLocal<>();

    private static final int SPAWN_STEP = 128;
    private static final int SPAWN_RADIUS = 8192;
    private static final int SPAWN_CLEARANCE = 32;

    private final WorldOptions options;
    private final ChunkTerrain terrain;

    private RealisticChunkManager(Setup setup, long seed) {
        super(seed, setup.type.vanilla());
        this.options = setup.options;
        this.terrain = setup.terrain;
    }

    static RealisticChunkManager create(World world, RealisticWorldType type) {
        WorldOptions options = WorldOptions.forWorld(
            world.getSaveHandler()
                .getWorldDirectory(),
            type.large);
        Setup setup = new Setup(type, options, world.getSeed());
        SETUP.set(setup);
        try {
            return new RealisticChunkManager(setup, world.getSeed());
        } finally {
            SETUP.remove();
        }
    }

    public WorldOptions options() {
        return options;
    }

    /** The Tectonic terrain, or null when this world has vanilla terrain. */
    ChunkTerrain terrain() {
        return terrain;
    }

    @Override
    public GenLayer[] getModdedBiomeGenerators(WorldType worldType, long seed, GenLayer[] original) {
        Setup setup = SETUP.get();
        GenLayer biomes = setup.biomes;
        if (biomes != null) {
            GenLayer zoomed = new GenLayerVoronoiZoom(10L, biomes);
            zoomed.initWorldGenSeed(seed);
            original = new GenLayer[] { biomes, zoomed, biomes };
        }
        return super.getModdedBiomeGenerators(setup.type, seed, original);
    }

    /** Looks further away for the spawn point when there is no land near the origin, as 1.21 does. */
    @Override
    public ChunkPosition findBiomePosition(int x, int z, int radius, List<BiomeGenBase> allowed, Random random) {
        ChunkPosition near = super.findBiomePosition(x, z, radius, allowed, random);
        if (near != null || allowed != getBiomesToSpawnIn()) {
            return near;
        }
        for (int ring = radius + SPAWN_STEP; ring <= SPAWN_RADIUS; ring += SPAWN_STEP) {
            for (int along = -ring; along < ring; along += SPAWN_STEP) {
                int[][] sides = { { along, -ring }, { ring, along }, { -along, ring }, { -ring, -along } };
                for (int[] side : sides) {
                    if (areBiomesViable(x + side[0], z + side[1], SPAWN_CLEARANCE, allowed)) {
                        return new ChunkPosition(x + side[0], 0, z + side[1]);
                    }
                }
            }
        }
        return null;
    }

    private static final class Setup {

        final RealisticWorldType type;
        final WorldOptions options;
        final ChunkTerrain terrain;
        /** Replacement for the vanilla biome layers, or null to keep them. */
        final GenLayer biomes;

        Setup(RealisticWorldType type, WorldOptions options, long seed) {
            this.type = type;
            this.options = options;
            NoiseSource noises = new NoiseSource(seed);
            ContinentLayout layout = options.continentsEnabled
                ? new ContinentLayout(noises, options.continents, type.large)
                : null;
            if (options.tectonicEnabled) {
                TerrainFunctions functions = new TerrainFunctions(noises, options.tectonic, type.large, layout);
                terrain = new ChunkTerrain(functions, WorldShape.classic(options.tectonic));
                List<String> included = TerrainConfig.split(TerrainConfig.includedBiomes);
                List<String> excluded = TerrainConfig.split(TerrainConfig.excludedBiomes);
                DoubleNoise border = noises.create("tectoniccontinents:biome_border", -5, 1.0, 1.0);
                biomes = options.hasBiomeRegions()
                    ? new RegionBiomeLayer(
                        functions,
                        BiomeTable.ofRegions(included, excluded),
                        border,
                        type.large,
                        seed)
                    : new ClimateBiomeLayer(
                        functions,
                        BiomeTable.ofColumns(included, excluded),
                        border,
                        type.large,
                        seed);
            } else {
                terrain = null;
                biomes = layout == null ? null : new ContinentBiomeLayer(layout, seed, type.vanilla());
            }
        }
    }
}
