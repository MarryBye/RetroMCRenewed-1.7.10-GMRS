package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Smooth stone and smooth sandstones. They show the top of the stone slab and of the sandstone on all sides. */
public class BlockSmoothStone extends Block {

    public BlockSmoothStone(String name) {
        super(Material.rock);
        this.setHardness(2.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, name, CreativeTabs.tabBlock)
            .setBlockTextureName(
                "smooth_stone".equals(name) ? "stone_slab_top"
                    : "smooth_sandstone".equals(name) ? "sandstone_top"
                        : RetroMCRenewed.MODID + ":red_sandstone_top");
    }
}
