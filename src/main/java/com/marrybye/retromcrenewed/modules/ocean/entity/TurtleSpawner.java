package com.marrybye.retromcrenewed.modules.ocean.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBlockPlacer;

/** Turtles on the sand of beaches. */
public final class TurtleSpawner extends ShoreAnimalSpawner {

    public TurtleSpawner() {
        super(EntityTurtle.class, 5, 30);
    }

    @Override
    protected boolean isEnabled() {
        return OceanConfig.spawnTurtles;
    }

    @Override
    protected boolean isHome(World world, int x, int y, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        return world.isAirBlock(x, y, z) && Math.abs(y - OceanBlockPlacer.seaLevel(world)) <= 4
            && EntityTurtle.isSand(world, x, y - 1, z)
            && (AquaBiomes.isBeach(biome) || AquaBiomes.isOcean(biome) && AquaBiomes.isOpenWater(biome));
    }

    @Override
    protected EntityLiving create(World world) {
        return new EntityTurtle(world);
    }
}
