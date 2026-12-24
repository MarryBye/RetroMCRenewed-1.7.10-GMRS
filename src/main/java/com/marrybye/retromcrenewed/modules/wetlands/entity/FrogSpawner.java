package com.marrybye.retromcrenewed.modules.wetlands.entity;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.modules.ocean.entity.ShoreAnimalSpawner;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBlockPlacer;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsConfig;

/** Frogs in swamps. */
public final class FrogSpawner extends ShoreAnimalSpawner {

    public FrogSpawner() {
        super(EntityFrog.class, 7, 70);
    }

    @Override
    protected boolean isEnabled() {
        return WetlandsConfig.spawnFrogs;
    }

    @Override
    protected boolean isHome(World world, int x, int y, int z) {
        // Swamps are full of grass and flowers, frogs sit between them.
        Material place = world.getBlock(x, y, z)
            .getMaterial();
        if (place.blocksMovement() || place.isLiquid()) return false;
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (!AquaBiomes.isMangroveSwamp(biome) && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP)) {
            return false;
        }
        Block ground = world.getBlock(x, y - 1, z);
        return ground == Blocks.grass || ground == biome.topBlock
            || ground == WetlandBlocks.mud
            || ground == WetlandBlocks.mangroveRoots
            || ground == WetlandBlocks.muddyMangroveRoots;
    }

    @Override
    protected EntityLiving create(World world) {
        return new EntityFrog(world);
    }

    /** 26.4 has tadpoles only from frogspawn. A few in the water next to the frogs make the swamp livelier. */
    @Override
    protected void onGroupSpawned(World world, int centerX, int centerZ, Random rand) {
        if (rand.nextInt(3) != 0) return;
        int left = 2 + rand.nextInt(3);
        for (int attempt = 0; attempt < 24 && left > 0; attempt++) {
            int x = centerX + rand.nextInt(17) - 8;
            int z = centerZ + rand.nextInt(17) - 8;
            int y = OceanBlockPlacer.seaLevel(world) - 1;
            if (!world.blockExists(x, y, z) || world.getBlock(x, y, z)
                .getMaterial() != Material.water) continue;
            if (place(world, new EntityTadpole(world), x, y, z, rand)) left--;
        }
    }
}
