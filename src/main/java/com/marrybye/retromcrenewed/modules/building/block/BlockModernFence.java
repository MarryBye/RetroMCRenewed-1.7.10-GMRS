package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockFence;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence of a wood other than oak. */
public class BlockModernFence extends BlockFence {

    private final ModernBlocks.Variant planks;

    public BlockModernFence(String name, ModernBlocks.Variant planks) {
        super("planks", planks.block.getMaterial());
        this.planks = planks;
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setStepSound(BlockCubes.getSound(planks.block, planks.meta));
        ModernBlocks.setup(this, name + "_fence", CreativeTabs.tabDecorations);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.planks.block.getIcon(side, this.planks.meta);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {}
}
