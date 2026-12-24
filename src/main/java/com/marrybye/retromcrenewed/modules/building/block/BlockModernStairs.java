package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Stairs of a stone of a newer version. */
public class BlockModernStairs extends BlockStairs {

    public BlockModernStairs(String name, ModernBlocks.Variant full) {
        super(full.block, full.meta);
        this.useNeighborBrightness = true;
        ModernBlocks.setup(this, name, CreativeTabs.tabBlock);
    }
}
