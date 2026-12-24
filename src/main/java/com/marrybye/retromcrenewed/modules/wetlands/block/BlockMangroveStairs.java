package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

public class BlockMangroveStairs extends BlockStairs {

    public BlockMangroveStairs() {
        super(WetlandBlocks.mangrovePlanks, 0);
        useNeighborBrightness = true;
        setBlockName("mangrove_stairs");
        setCreativeTab(CreativeTabs.tabBlock);
        setHardness(2.0F);
        setResistance(3.0F);
        setStepSound(soundTypeWood);
    }
}
