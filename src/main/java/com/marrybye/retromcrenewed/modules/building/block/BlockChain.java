package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;

/** ChainBlock of 26.4; the axis is in the metadata as in logs. */
public class BlockChain extends BlockPlacedModel {

    private static final int X = 4;
    private static final int Z = 8;
    private static final float FROM = 6.5F / 16;
    private static final float TO = 9.5F / 16;

    private final String name;

    public BlockChain(String name) {
        super(Material.iron, name, name);
        this.name = name;
        this.setHardness(5);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 0);
        this.setBlockName(RetroMCRenewed.MODID + "." + name);
        this.setStepSound(new ModernSound("chain"));
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return this.name;
    }

    @Override
    public int getModelRotation(int meta) {
        int axis = meta & (X | Z);
        return axis == X ? 5 : axis == Z ? 1 : 0;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side < 2 ? 0 : side < 4 ? Z : X;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int axis = world.getBlockMetadata(x, y, z) & (X | Z);
        this.setBlockBounds(
            axis == X ? 0 : FROM,
            axis == 0 ? 0 : FROM,
            axis == Z ? 0 : FROM,
            axis == X ? 1 : TO,
            axis == 0 ? 1 : TO,
            axis == Z ? 1 : TO);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB
            .getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }
}
