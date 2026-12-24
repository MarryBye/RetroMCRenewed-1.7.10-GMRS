package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockStairs;

import com.marrybye.retromcrenewed.common.registry.ModTabs;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

public class BlockMudBrickStairs extends BlockStairs {

    public BlockMudBrickStairs() {
        super(WetlandBlocks.mudBricks, 0);
        setBlockName("mud_brick_stairs");
        setCreativeTab(ModTabs.NATURE);
        setHardness(1.5F);
        setResistance(3.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 0);
    }
}
