package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;

/** RodBlock of 26.4. The lowest bits of the metadata are the side to which it points. */
public abstract class BlockRod extends BlockPlacedModel {

    private static final float FROM = 6F / 16;
    private static final float TO = 10F / 16;
    private static final int[] ROTATIONS = { 2, 0, 1, 9, 13, 5 };

    protected BlockRod(Material material, String particle) {
        super(material, particle, null);
    }

    public static ForgeDirection getFacing(int meta) {
        return ForgeDirection.getOrientation((meta & 7) % ROTATIONS.length);
    }

    @Override
    public int getModelRotation(int meta) {
        return ROTATIONS[getFacing(meta).ordinal()];
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int axis = getFacing(world.getBlockMetadata(x, y, z)).ordinal() / 2;
        this.setBlockBounds(
            axis == 2 ? 0 : FROM,
            axis == 0 ? 0 : FROM,
            axis == 1 ? 0 : FROM,
            axis == 2 ? 1 : TO,
            axis == 0 ? 1 : TO,
            axis == 1 ? 1 : TO);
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
