package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Like the one of stone, only mobs and players press it. */
public class BlockPolishedPlate extends BlockPressurePlate {

    public BlockPolishedPlate() {
        super("retromcrenewed:polished_blackstone", Material.rock, Sensitivity.mobs);
        this.setHardness(0.5F);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(soundTypeStone);
        ModernBlocks.setup(this, "polished_blackstone_pressure_plate", CreativeTabs.tabRedstone);
    }
}
