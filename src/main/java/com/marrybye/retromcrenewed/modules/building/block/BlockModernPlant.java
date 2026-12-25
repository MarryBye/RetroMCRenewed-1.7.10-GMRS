package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** VegetationBlock of 26.4: a plant with a model that stands on certain ground. */
public abstract class BlockModernPlant extends BlockPlacedModel {

    private final String name;
    private final double offset;

    protected BlockModernPlant(String name, SoundType sound, double width, double height, double offset) {
        this(name, name, sound, width, height, offset);
    }

    /**
     * @param texture of the breaking particles and the item
     * @param offset  how far chance moves the plant from the middle of the block
     */
    protected BlockModernPlant(String name, String texture, SoundType sound, double width, double height,
        double offset) {
        super(Material.plants, texture, texture);
        this.name = name;
        this.offset = offset;
        this.setBlockName(RetroMCRenewed.MODID + "." + name);
        this.setStepSound(sound);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setPixelBounds(width, 0, height);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return this.name;
    }

    @Override
    public double getMaxOffset() {
        return this.offset;
    }

    /** The particles when it breaks. */
    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return this.getTint(world, x, y, z, 0);
    }

    protected abstract boolean canStayOn(World world, int x, int y, int z, Block ground);

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return this.canStayOn(world, x, y - 1, z, world.getBlock(x, y - 1, z));
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (this.canBlockStay(world, x, y, z)) return;
        this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }
}
