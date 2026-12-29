package com.marrybye.retromcrenewed.modules.caves.entity;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.spawn.SpawnRules;
import com.marrybye.retromcrenewed.modules.caves.CavesConfig;
import com.marrybye.retromcrenewed.modules.caves.world.CaveBiomes;

/** MobCategory.AXOLOTLS: five of them around a player, in water above the clay of lush caves. */
public final class AxolotlSpawns implements SpawnRules.OwnCategory {

    private static final int CAP = 5;
    private static final BiomeGenBase.SpawnListEntry ENTRY = new BiomeGenBase.SpawnListEntry(
        EntityAxolotl.class,
        10,
        4,
        6);

    public static void init() {
        SpawnRules.add(
            EntityAxolotl.class,
            SpawnRules.Place.WATER,
            (world, x, y, z, random) -> world.getBlock(x, y - 1, z) == Blocks.clay);
        SpawnRules.addCategory(new AxolotlSpawns());
    }

    @Override
    public int getCap() {
        return CavesConfig.spawnAxolotls ? CAP : 0;
    }

    @Override
    public boolean contains(Entity mob) {
        return mob instanceof EntityAxolotl;
    }

    @Override
    public BiomeGenBase.SpawnListEntry pick(World world, int x, int y, int z, Random random) {
        return world.provider.dimensionId == 0 && CaveBiomes.get(world, x, y, z) == CaveBiomes.Kind.LUSH ? ENTRY : null;
    }
}
