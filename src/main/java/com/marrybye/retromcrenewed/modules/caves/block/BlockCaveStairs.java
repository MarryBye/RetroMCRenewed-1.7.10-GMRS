package com.marrybye.retromcrenewed.modules.caves.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;

/** Stairs of a cave stone. */
public class BlockCaveStairs extends BlockStairs {

    public BlockCaveStairs(Block base) {
        super(base, 0);
        useNeighborBrightness = true;
        CaveShapes.copyStrength(this, base);
        setCreativeTab(CreativeTabs.tabBlock);
    }
}
