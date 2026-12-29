package com.marrybye.retromcrenewed.modules.wetlands.entity;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.spawn.SpawnRules;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsConfig;

import cpw.mods.fml.common.registry.EntityRegistry;

/** Frogs in swamps. Tadpoles only come from frogspawn, as in 26.4. */
public final class FrogSpawns {

    public static void init() {
        MobSpawns.setPlace(EntityFrog.class, "spawn.retromcrenewed.swamp_ground");
        SpawnRules.add(EntityFrog.class, SpawnRules.Place.GROUND, FrogSpawns::canSpawn);
    }

    /** Runs when all biomes are there. */
    public static void addToBiomes() {
        if (!WetlandsConfig.spawnFrogs) return;
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome != null && (AquaBiomes.isMangroveSwamp(biome)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP)))
                EntityRegistry.addSpawn(EntityFrog.class, 10, 2, 5, EnumCreatureType.creature, biome);
        }
    }

    /** Frog.checkFrogSpawnRules and #frogs_spawnable_on, with the ground of swamps of other mods. */
    private static boolean canSpawn(World world, int x, int y, int z, Random random) {
        Block ground = world.getBlock(x, y - 1, z);
        return (ground == Blocks.grass || ground == world.getBiomeGenForCoords(x, z).topBlock
            || ground == WetlandBlocks.mud
            || ground == WetlandBlocks.mangroveRoots
            || ground == WetlandBlocks.muddyMangroveRoots) && SpawnRules.isBright(world, x, y, z);
    }
}
