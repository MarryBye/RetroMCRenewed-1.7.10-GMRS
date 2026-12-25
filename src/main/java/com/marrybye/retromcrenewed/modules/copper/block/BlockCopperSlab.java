package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Slabs of cut copper: the state, and 8 for the upper half. */
public class BlockCopperSlab extends BlockSlab {

    private final Block full;
    private Block single = this;

    public BlockCopperSlab(Block full, boolean isDouble) {
        super(isDouble, Material.iron);
        this.full = full;
        this.useNeighborBrightness = true;
        this.setHardness(3);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 1);
        this.setStepSound(full.stepSound);
        this.setTickRandomly(true);
        ModernBlocks.setup(this, "cut_copper_slab", isDouble ? null : CreativeTabs.tabBlock);
    }

    public void setSingle(Block single) {
        this.single = single;
    }

    @Override
    public String func_150002_b(int meta) {
        return ModernBlocks.getKey(CopperFamily.getName("cut_copper_slab", meta & 7));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(this.single);
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this.single, 2, meta & 7);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this.single);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        if (this.field_150004_a) return;
        for (int i = 0; i < CopperFamily.STATES; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.full.getIcon(side, meta & 7);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}
}
