package com.marrybye.retromcrenewed.modules.waterlogging;

import net.minecraft.world.World;

/** Marks an own block that can hold water. Vanilla blocks are listed in {@link FluidlogManager}. */
public interface IWaterloggable {

    /** Water has come, gone or changed its level. Only on the server. */
    default void onWaterChanged(World world, int x, int y, int z) {}
}
