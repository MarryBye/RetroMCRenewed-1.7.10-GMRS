package com.marrybye.retromcrenewed.common.block;

import net.minecraft.world.World;

/** Plants whose tip grows until shears cut it: GrowingPlantHeadBlock of 26.4. */
public interface IGrowingTip {

    /** Makes the tip as old as it can get. Returns whether there was one that still grew. */
    boolean cutTip(World world, int x, int y, int z);
}
