package com.marrybye.retromcrenewed.modules.ocean.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;

public class BlockPrismarineStairs extends BlockStairs {

    public BlockPrismarineStairs(Block base, int meta, String name) {
        super(base, meta);
        useNeighborBrightness = true;
        setBlockName(name);
        setCreativeTab(CreativeTabs.tabBlock);
        setHardness(1.5F);
        setResistance(10.0F);
        setStepSound(soundTypeStone);
    }
}
