package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.BlockButtonStone;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockPolishedButton extends BlockButtonStone {

    public BlockPolishedButton() {
        this.setHardness(0.5F);
        this.setStepSound(soundTypeStone);
        ModernBlocks.setup(this, "polished_blackstone_button", CreativeTabs.tabRedstone);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        ModernBlocks.Variant full = ModernBlocks.find("polished_blackstone");
        return full.block.getIcon(side, full.meta);
    }
}
