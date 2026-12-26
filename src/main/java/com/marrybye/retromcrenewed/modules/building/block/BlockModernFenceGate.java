package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence gate of a wood other than oak. */
public class BlockModernFenceGate extends BlockFenceGate {

    private final ModernBlocks.Variant planks;

    public BlockModernFenceGate(String name, ModernBlocks.Variant planks) {
        this.planks = planks;
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setStepSound(BlockCubes.getSound(planks.block, planks.meta));
        ModernBlocks.setup(this, name + "_fence_gate", CreativeTabs.tabRedstone);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.planks.block.getIcon(side, this.planks.meta);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {}

    /** That of the planks: wood of the Nether does not burn. */
    @Override
    public Material getMaterial() {
        return this.planks.block.getMaterial();
    }
}
