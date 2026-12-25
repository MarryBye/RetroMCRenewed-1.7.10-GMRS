package com.marrybye.retromcrenewed.modules.building.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Slabs of one kind, which look and sound like their full block. */
public class BlockPlainSlab extends BlockSlab {

    private final ModernBlocks.Variant full;
    private final String key;
    private Block single;

    public BlockPlainSlab(String name, ModernBlocks.Variant full, boolean isDouble) {
        super(isDouble, full.block.getMaterial());
        this.full = full;
        this.useNeighborBrightness = true;
        this.setHardness(2);
        this.setResistance(10);
        this.setStepSound(full.block.stepSound);
        ModernBlocks.setup(this, name, isDouble ? null : CreativeTabs.tabBlock);
        this.key = ModernBlocks.getKey(name);
    }

    public void setSingle(Block single) {
        this.single = single;
    }

    @Override
    public String func_150002_b(int meta) {
        return this.key;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(this.single);
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this.single, 2);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this.single);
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
