package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockAncientDebris extends BlockNether {

    private static final int DIAMOND = 3;

    @SideOnly(Side.CLIENT)
    private IIcon top;

    public BlockAncientDebris() {
        super("ancient_debris", Material.rock, 30, 1200, DIAMOND);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:ancient_debris_side");
        this.top = register.registerIcon("retromcrenewed:ancient_debris_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side < 2 ? this.top : this.blockIcon;
    }
}
