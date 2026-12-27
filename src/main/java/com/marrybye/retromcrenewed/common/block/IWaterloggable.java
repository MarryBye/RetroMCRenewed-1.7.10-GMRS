package com.marrybye.retromcrenewed.common.block;

import net.minecraft.world.World;

/** Marks an own block that can hold water. Vanilla blocks are listed in the module waterlogging. */
public interface IWaterloggable {

    /** Water has come, gone or changed its level. Only on the server. */
    default void onWaterChanged(World world, int x, int y, int z) {}
}
