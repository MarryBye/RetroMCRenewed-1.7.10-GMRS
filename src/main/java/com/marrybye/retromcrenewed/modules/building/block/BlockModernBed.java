package com.marrybye.retromcrenewed.modules.building.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Beds of every color but red, which is in the tile entity. */
public class BlockModernBed extends BlockBed implements IModelBlock {

    public BlockModernBed() {
        this.setHardness(0.2F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        ModernBlocks.setup(this, "bed", null);
    }

    public static String getName(int color) {
        return ModernBlocks.COLORS[color & 15] + "_bed";
    }

    /** Colours half a bed that was just placed. */
    public static void paint(World world, int x, int y, int z, int color) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityBed bed) bed.setColor(color);
    }

    private static int getColor(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityBed bed ? bed.getColor() : 0;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityBed();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
        return true;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (isBlockHeadOfBed(meta)) return drops;
        int color = BrokenTiles.find(world, x, y, z) instanceof TileEntityBed bed ? bed.getColor() : 0;
        drops.add(ModernBlocks.getStack(getName(color), 1));
        return drops;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return isBlockHeadOfBed(meta) ? null : ModernBlocks.getItem("white_bed");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem("white_bed");
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return getColor(world, x, y, z);
    }

    @Override
    public String getModel(int meta) {
        return getModel(0, meta);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return getModel(getColor(world, x, y, z), meta);
    }

    private static String getModel(int color, int meta) {
        return getName(color) + (isBlockHeadOfBed(meta) ? "_head" : "_foot");
    }

    @Override
    public int getModelRotation(int meta) {
        return getDirection(meta) + 2 & 3;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        for (int color = 0; color < ModernBlocks.COLORS.length; color++) {
            // The bed of 1.7.10 is the red one.
            if (color == ModernBlocks.RED) continue;
            BlockModels.load(register, getName(color) + "_foot");
            BlockModels.load(register, getName(color) + "_head");
        }
    }
}
