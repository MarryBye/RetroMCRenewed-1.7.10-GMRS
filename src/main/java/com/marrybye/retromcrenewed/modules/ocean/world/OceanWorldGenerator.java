package com.marrybye.retromcrenewed.modules.ocean.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;

/**
 * Dispatches Minecraft 26.4 ocean features and structures strictly per-biome without cascading chunk generation:
 * <ul>
 * <li>Warm Ocean: {@code warm_ocean_vegetation} (coral tree/claw/mushroom), {@code sea_pickle},
 * {@code seagrass_warm}</li>
 * <li>Lukewarm Ocean: {@code kelp_warm}, {@code seagrass_warm}</li>
 * <li>Ocean / Deep Ocean / Cold Ocean: {@code kelp_cold}, {@code seagrass_normal/deep/cold}</li>
 * <li>Frozen Ocean: {@code iceberg_packed}, {@code iceberg_blue} and {@code blue_ice} (no coral, kelp or seagrass);
 * the ice peaks belong to the terrain, see {@link FrozenOceanSurface}</li>
 * </ul>
 */
public final class OceanWorldGenerator {

    private OceanWorldGenerator() {}

    public static void init() {
        WorldFeatures.add(
            WorldFeatures.Stage.BIOMES,
            (world, random, chunkX, chunkZ) -> OceanBiomeEvents.replaceVanillaBiomes(world, chunkX, chunkZ));
        WorldFeatures.add(WorldFeatures.Stage.OCEAN, OceanWorldGenerator::generate);
        StructurePlaces.add("monument", WorldGenMonument::isAt);
        StructurePlaces.add("ocean_ruin_cold", WorldGenOceanRuins::isColdAt);
        StructurePlaces.add("ocean_ruin_warm", WorldGenOceanRuins::isWarmAt);
        StructurePlaces.add("shipwreck", WorldGenShipwreck::isAt);
        StructurePlaces.add(
            "buried_treasure",
            (world, chunkX, chunkZ) -> OceanConfig.generateOceans
                && WorldGenBuriedTreasure.shouldGenerateAt(world, chunkX, chunkZ));
        WorldFeatures.add(WorldFeatures.Stage.FINISH, (world, random, chunkX, chunkZ) -> {
            OceanBlockPlacer.startFlowIntoCaves(world, chunkX, chunkZ);
            OceanBlockPlacer.flushLight(world);
        });
    }

    private static void generate(World world, Random random, int chunkX, int chunkZ) {
        int centerX = chunkX * 16 + 8;
        int centerZ = chunkZ * 16 + 8;
        long seed = world.getSeed();
        BiomeGenBase biome = world.getBiomeGenForCoords(centerX, centerZ);
        if (!OceanConfig.generateOceans) return;
        boolean isOcean = AquaBiomes.isOcean(biome);
        boolean deepOcean = AquaBiomes.isDeep(biome);

        if (isOcean) {
            // Seal any stray floating air pockets submerged in ocean water before structures generate.
            OceanBlockPlacer.sealSubmergedAirPockets(world, chunkX, chunkZ);
        }

        // Structure methods check the biome at the structure origin themselves. They must also run in non-ocean
        // slices so multi-chunk monuments, wrecks, and ruins never lose slices near coasts.
        if (OceanConfig.generateMonuments) {
            WorldGenMonument.tryGenerate(world, random, chunkX, chunkZ);
        }
        if (OceanConfig.generateOceanRuins) {
            WorldGenOceanRuins.tryGenerate(world, random, chunkX, chunkZ);
            WorldGenShipwreck.tryGenerate(world, chunkX, chunkZ);
        }

        if (OceanConfig.generateOceanRuins && AquaBiomes.isBeach(biome)) {
            WorldGenBuriedTreasure.tryGenerate(world, random, chunkX, chunkZ);
        }

        if (isOcean) {
            if (OceanConfig.generateUnderwaterMagma) {
                WorldGenUnderwaterMagma.generate(world, random, chunkX, chunkZ, deepOcean);
            }

            if (!AquaBiomes.isFrozen(biome, seed, centerX, centerZ)) {
                boolean warmReef = AquaBiomes.isWarmReef(biome, seed, centerX, centerZ);
                boolean lukewarm = !warmReef && AquaBiomes.isLukewarm(biome, seed, centerX, centerZ);

                if (warmReef) {
                    if (OceanConfig.generateSeagrass) {
                        WorldGenSeagrass.generate(world, random, chunkX, chunkZ, 64, 0.3F);
                    }
                } else {
                    if (OceanConfig.generateKelp) {
                        WorldGenKelp.generate(world, random, chunkX, chunkZ, lukewarm);
                    }
                    if (OceanConfig.generateSeagrass) {
                        int sgCount = lukewarm ? 64 : (deepOcean ? 48 : 40);
                        float tallChance = deepOcean ? 0.5F : 0.3F;
                        WorldGenSeagrass.generate(world, random, chunkX, chunkZ, sgCount, tallChance);
                    }
                }
            }
        }

        // Icebergs and corals are wider than a chunk border allows, so they pick their own spots in the middle of the
        // four loaded chunks and check the biome there.
        WorldGenIceberg.generate(world, random, chunkX, chunkZ);
        if (OceanConfig.generateCoral) {
            WorldGenCoral.generate(world, random, chunkX, chunkZ);
        }
    }
}
