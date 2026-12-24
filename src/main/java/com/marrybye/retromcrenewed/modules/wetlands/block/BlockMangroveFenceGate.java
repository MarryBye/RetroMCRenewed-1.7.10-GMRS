package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockFenceGate;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockMangroveFenceGate extends BlockFenceGate {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockMangroveFenceGate() {
        super();
        setCreativeTab(CreativeTabs.tabRedstone);
        setHardness(2.128F);
        setResistance(3.0F);
        setStepSound(soundTypeWood);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("retromcrenewed:mangrove_planks");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
