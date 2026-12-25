package com.marrybye.retromcrenewed.modules.caves.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;

/**
 * Ice crystal and its glowing kind of the hot caves. The metadata is the side it grows out of, numbered like the sides
 * of a block.
 */
public class BlockIceCrystal extends BlockPlacedModel {

    /** Quarter turns around X and Y for each side, from the 26.4 blockstate. */
    private static final int[] ROTATION = { 2, 0, 1, 1 | 2 << 2, 1 | 3 << 2, 1 | 1 << 2 };

    private final String name;
    private final float height;
    private final float margin;

    public BlockIceCrystal(String name, int light) {
        this(name, light, 7, 10, CaveMaterial.ICE_DECORATION);
        setStepSound(CaveSound.ICE_CRYSTAL);
    }

    /** AbstractCrystalClusterBlock with the size of its shape in pixels. */
    protected BlockIceCrystal(String name, int light, int height, int width, Material material) {
        super(material, name, name);
        this.name = name;
        this.height = height / 16.0F;
        this.margin = (16 - width) / 32.0F;
        setHardness(1.5F);
        setResistance(2.5F);
        setHarvestLevel("pickaxe", 0);
        setLightLevel((light + 0.1F) / 15.0F);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return name;
    }

    @Override
    public int getModelRotation(int meta) {
        return ROTATION[Math.min(meta, 5)];
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float low = this.margin;
        float high = 1.0F - low;
        switch (world.getBlockMetadata(x, y, z)) {
            case 0 -> setBlockBounds(low, 1.0F - height, low, high, 1.0F, high);
            case 2 -> setBlockBounds(low, low, 1.0F - height, high, high, 1.0F);
            case 3 -> setBlockBounds(low, low, 0.0F, high, high, height);
            case 4 -> setBlockBounds(1.0F - height, low, low, 1.0F, high, high);
            case 5 -> setBlockBounds(0.0F, low, low, height, high, high);
            default -> setBlockBounds(low, 0.0F, low, high, height, high);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    private static boolean isAttached(World world, int x, int y, int z, int side) {
        ForgeDirection out = ForgeDirection.getOrientation(side);
        int bx = x - out.offsetX;
        int by = y - out.offsetY;
        int bz = z - out.offsetZ;
        return world.getBlock(bx, by, bz)
            .isSideSolid(world, bx, by, bz, out);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return super.canPlaceBlockOnSide(world, x, y, z, side) && isAttached(world, x, y, z, side);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return isAttached(world, x, y, z, world.getBlockMetadata(x, y, z));
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
        if (!world.isRemote && !canBlockStay(world, x, y, z)) world.func_147480_a(x, y, z, true);
    }
}
