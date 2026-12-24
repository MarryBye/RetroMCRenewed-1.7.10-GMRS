package com.marrybye.retromcrenewed.modules.ocean.world;

import net.minecraft.world.World;

/**
 * A block whose shape depends on its neighbours. Structure files only know its default state, so it gets its shape when
 * all blocks are in place, from the top downwards.
 */
public interface IStructureShaped {

    void shapeInStructure(World world, int x, int y, int z);
}
