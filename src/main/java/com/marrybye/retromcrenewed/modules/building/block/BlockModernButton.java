package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockButtonWood;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Button of a wood other than oak. */
public class BlockModernButton extends BlockButtonWood {

    private final ModernBlocks.Variant planks;

    public BlockModernButton(String name, ModernBlocks.Variant planks) {
        this.planks = planks;
        this.setHardness(0.5F);
        this.setStepSound(planks.block.stepSound);
        ModernBlocks.setup(this, name + "_button", CreativeTabs.tabRedstone);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.planks.block.getIcon(side, this.planks.meta);
    }

    /** That of the planks: wood of the Nether does not burn. */
    @Override
    public Material getMaterial() {
        return this.planks.block.getMaterial();
    }
}
