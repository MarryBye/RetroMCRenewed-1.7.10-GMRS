package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockStairs;

import com.marrybye.retromcrenewed.common.registry.ModTabs;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

public class BlockMangroveStairs extends BlockStairs {

    public BlockMangroveStairs() {
        super(WetlandBlocks.mangrovePlanks, 0);
        setBlockName("mangrove_stairs");
        setCreativeTab(ModTabs.NATURE);
        setHardness(2.0F);
        setResistance(3.0F);
        setStepSound(soundTypeWood);
    }
}
