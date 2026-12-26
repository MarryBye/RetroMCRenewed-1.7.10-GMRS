package com.marrybye.retromcrenewed.modules.nature.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;

public class BlockCherryLeaves extends BlockModernLeaves {

    public BlockCherryLeaves() {
        super("cherry_leaves", "cherry_leaves");
    }

    @Override
    protected Block getSapling() {
        return NatureBlocks.cherrySapling;
    }
}
