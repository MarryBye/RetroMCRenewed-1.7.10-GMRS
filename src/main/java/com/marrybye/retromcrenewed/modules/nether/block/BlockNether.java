package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.common.block.ModernSound;

/** A full block with one texture for all sides, or two if the ends differ. */
public class BlockNether extends Block {

    /** Blast resistance of 26.4 in the units of 1.7.10. */
    private static final float RESISTANCE = 5F / 3;

    public BlockNether(String name, Material material, float hardness, float resistance, int harvestLevel) {
        super(material);
        this.setBlockName("retromcrenewed." + name);
        this.setBlockTextureName("retromcrenewed:" + name);
        this.setHardness(hardness);
        this.setResistance(resistance * RESISTANCE);
        this.setHarvestLevel("pickaxe", harvestLevel);
        this.setStepSound(new ModernSound(name));
        this.setCreativeTab(CreativeTabs.tabBlock);
    }
}
