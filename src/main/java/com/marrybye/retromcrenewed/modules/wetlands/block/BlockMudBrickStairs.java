package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

public class BlockMudBrickStairs extends BlockStairs {

    public BlockMudBrickStairs() {
        super(WetlandBlocks.mudBricks, 0);
        useNeighborBrightness = true;
        setBlockName("mud_brick_stairs");
        setCreativeTab(CreativeTabs.tabBlock);
        setHardness(1.5F);
        setResistance(3.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 0);
    }
}
