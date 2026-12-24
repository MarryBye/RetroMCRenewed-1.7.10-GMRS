package com.marrybye.retromcrenewed.modules.ocean.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

public class BlockPrismarineStairs extends BlockStairs {

    public BlockPrismarineStairs(Block base, int meta, String name) {
        super(base, meta);
        setBlockName(name);
        setCreativeTab(ModTabs.NATURE);
        setHardness(1.5F);
        setResistance(10.0F);
        setStepSound(soundTypeStone);
    }
}
