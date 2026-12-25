package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Wall of one kind, which looks and sounds like its full block. */
public class BlockPlainWall extends BlockWall {

    private final ModernBlocks.Variant full;

    public BlockPlainWall(String name, ModernBlocks.Variant full) {
        super(full.block);
        this.full = full;
        ModernBlocks.setup(this, name, CreativeTabs.tabBlock);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.full.block.getIcon(side, this.full.meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}
}
