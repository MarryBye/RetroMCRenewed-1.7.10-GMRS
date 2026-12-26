package com.marrybye.retromcrenewed.modules.pale.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.modules.nature.block.BlockModernLeaves;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;

public class BlockPaleLeaves extends BlockModernLeaves {

    public BlockPaleLeaves() {
        super("pale_oak_leaves", "pale_oak_leaves");
        this.setStepSound(soundTypeGrass);
    }

    @Override
    protected Block getSapling() {
        return PaleBlocks.sapling;
    }
}
