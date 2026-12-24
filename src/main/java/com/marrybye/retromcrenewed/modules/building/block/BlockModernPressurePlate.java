package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Pressure plate of a wood other than oak. */
public class BlockModernPressurePlate extends BlockPressurePlate {

    private final int wood;

    public BlockModernPressurePlate(String name, int wood) {
        super("planks", Material.wood, Sensitivity.everything);
        this.wood = wood;
        this.setHardness(0.5F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, name + "_pressure_plate", CreativeTabs.tabRedstone);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, this.wood);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {}
}
