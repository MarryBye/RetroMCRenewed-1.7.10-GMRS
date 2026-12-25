package com.marrybye.retromcrenewed.common.client.model;

import net.minecraft.world.IBlockAccess;

/** A block that is drawn from a model file of 26.4. */
public interface IModelBlock {

    /** Name of the file in assets/retromcrenewed/models/block. */
    String getModel(int meta);

    /** The same for a block whose look is in its tile entity. */
    default String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return getModel(meta);
    }

    /** Clockwise quarter turns of the model, as in the blockstate files. */
    int getModelRotation(int meta);
}
