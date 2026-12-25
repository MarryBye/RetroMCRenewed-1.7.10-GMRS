package com.marrybye.retromcrenewed.modules.tweaks.chest;

import net.minecraft.tileentity.TileEntityChest;

/**
 * Blocks and tile entities of chests that form pairs as in 26.4, whether or not the option for the chests of 1.7.10 is
 * on.
 */
public interface IPairedChest {

    /** Asked for tile entities of blocks that may be neighbours of a pair. */
    default boolean canPairWith(TileEntityChest other) {
        return true;
    }
}
