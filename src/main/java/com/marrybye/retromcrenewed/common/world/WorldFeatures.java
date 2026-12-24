package com.marrybye.retromcrenewed.common.world;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Everything the modules add to a new chunk of the overworld. The stages keep the order between the modules, so that
 * none of them has to know what the others generate. Features share one random and must not load more chunks.
 */
public final class WorldFeatures implements IWorldGenerator {

    public enum Stage {
        /** Biomes of the chunk, before anything looks at them. */
        BIOMES,
        /** Changes to the stone below the surface. */
        UNDERGROUND,
        /** Trees and plants on land and in swamps. */
        SURFACE,
        /** Structures and plants of the oceans. */
        OCEAN,
        /** Liquids and light, when all blocks are in place. */
        FINISH
    }

    @FunctionalInterface
    public interface Feature {

        void generate(World world, Random random, int chunkX, int chunkZ);
    }

    private static final Map<Stage, List<Feature>> FEATURES = new EnumMap<>(Stage.class);

    private WorldFeatures() {}

    /** Features of one stage run in the order in which they were added. */
    public static void add(Stage stage, Feature feature) {
        if (FEATURES.isEmpty()) GameRegistry.registerWorldGenerator(new WorldFeatures(), 0);
        FEATURES.computeIfAbsent(stage, key -> new ArrayList<>())
            .add(feature);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
        IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) return;
        for (List<Feature> stage : FEATURES.values()) {
            for (Feature feature : stage) feature.generate(world, random, chunkX, chunkZ);
        }
    }
}
