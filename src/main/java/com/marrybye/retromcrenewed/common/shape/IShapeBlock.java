package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.common.block.IPlacedLook;

/**
 * A block that exists once for all materials of its kind, because 1.7.10 only has 4096 block ids. The material is in
 * the
 * tile entity. The classes extend those of 1.7.10, so that everything that looks for stairs or doors finds them; what
 * they have in common is added by {@code mixins.early.common.ShapeBlockMixin}.
 */
public interface IShapeBlock extends IPlacedSound, IPlacedLook {

    ShapeKind getKind();

    Shape getShape();

    @Override
    default Block.SoundType getSound(IBlockAccess world, int x, int y, int z) {
        return ShapeBlocks.getMaterial(world, x, y, z)
            .getSound();
    }
}
