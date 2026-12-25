package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

/** A block whose sounds depend on the place. */
public interface IPlacedSound {

    Block.SoundType getSound(IBlockAccess world, int x, int y, int z);

    /** The sound of any block. */
    static Block.SoundType of(Block block, IBlockAccess world, int x, int y, int z) {
        return block instanceof IPlacedSound placed ? placed.getSound(world, x, y, z) : block.stepSound;
    }
}
