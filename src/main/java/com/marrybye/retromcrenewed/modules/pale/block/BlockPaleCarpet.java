package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/**
 * MossyCarpetBlock of 26.4. Metadata 0 is the carpet, whose sides climb every wall around it. Others are the part above
 * it: a bit for each side that has moss.
 */
public class BlockPaleCarpet extends BlockPlacedModel implements IGrowable {

    static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH,
        ForgeDirection.WEST };
    private static final float PIXEL = 1 / 16F;
    private static final float LOW = 10 / 16F;

    public BlockPaleCarpet() {
        super(Material.carpet, "pale_moss_carpet", null);
        this.setHardness(0.1F);
        this.setStepSound(new ModernSound("moss_carpet"));
        ModernBlocks.setup(this, "pale_moss_carpet", CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return "pale_moss_carpet";
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        if (meta == 0) models.accept("pale_moss_carpet", 0);
        if (world == null) return;
        int sides = meta == 0 ? getSupport(world, x, y, z) : meta;
        int tall = meta == 0 ? this.getUpperSides(world, x, y, z) : 0;
        for (int side = 0; side < SIDES.length; side++) if ((sides >> side & 1) != 0)
            models.accept("pale_moss_carpet_side_" + ((tall >> side & 1) != 0 ? "tall" : "small"), side << 2);
    }

    /** Sides of the part above a carpet, 0 if there is none. */
    private int getUpperSides(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y + 1, z) == this ? world.getBlockMetadata(x, y + 1, z) : 0;
    }

    /** Bits of the sides with a wall that moss can hold on to. */
    private static int getSupport(IBlockAccess world, int x, int y, int z) {
        int sides = 0;
        for (int side = 0; side < SIDES.length; side++) if (isSupport(world, x, y, z, SIDES[side])) sides |= 1 << side;
        return sides;
    }

    /** MultifaceBlock.canAttachTo. */
    static boolean isSupport(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        int toX = x + side.offsetX;
        int toY = y + side.offsetY;
        int toZ = z + side.offsetZ;
        Block block = world.getBlock(toX, toY, toZ);
        return block.isLeaves(world, toX, toY, toZ) || block.isSideSolid(world, toX, toY, toZ, side.getOpposite());
    }

    /** @return the metadata of the part above that a carpet would get, 0 for none */
    private int createUpper(World world, int x, int y, int z, BooleanSupplier hasSide) {
        Block above = world.getBlock(x, y + 1, z);
        int old = above == this ? world.getBlockMetadata(x, y + 1, z) : 0;
        if (above == this ? old == 0
            : !above.isReplaceable(world, x, y + 1, z) || above.getMaterial()
                .isLiquid())
            return 0;
        int sides = getSupport(world, x, y + 1, z) & getSupport(world, x, y, z);
        for (int side = 0; side < SIDES.length; side++)
            if ((sides >> side & 1) != 0 && !hasSide.getAsBoolean()) sides &= ~(1 << side);
        return sides == old ? 0 : sides;
    }

    private void growUpper(World world, int x, int y, int z, BooleanSupplier hasSide, int flags) {
        int upper = this.createUpper(world, x, y, z, hasSide);
        if (upper != 0) world.setBlock(x, y + 1, z, this, upper, flags);
    }

    /** MossyCarpetBlock.placeAt, for world generation. */
    public void place(World world, Random random, int x, int y, int z, int flags) {
        if (!world.setBlock(x, y, z, this, 0, flags)) return;
        this.growUpper(world, x, y, z, random::nextBoolean, flags);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (!world.isRemote) this.growUpper(world, x, y, z, world.rand::nextBoolean, 3);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && !world.isAirBlock(x, y - 1, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return !world.isAirBlock(x, y - 1, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0) {
            if (!world.isAirBlock(x, y - 1, z)) return;
            this.dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
            return;
        }
        boolean isAboveCarpet = world.getBlock(x, y - 1, z) == this && world.getBlockMetadata(x, y - 1, z) == 0;
        int sides = isAboveCarpet ? meta & getSupport(world, x, y, z) & getSupport(world, x, y - 1, z) : 0;
        if (sides == 0) world.setBlockToAir(x, y, z);
        else if (sides != meta) world.setBlockMetadataWithNotify(x, y, z, sides, 3);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return meta == 0 ? super.getDrops(world, x, y, z, meta, fortune) : new ArrayList<>();
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 0 ? AxisAlignedBB.getBoundingBox(x, y, z, x + 1D, y, z + 1D) : null;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0) {
            this.setBlockBounds(0, 0, 0, 1, PIXEL, 1);
            return;
        }
        // Around all sides that have moss.
        boolean isWide = (meta & 10) != 0;
        boolean isDeep = (meta & 5) != 0;
        this.setBlockBounds(
            isDeep || (meta & 8) != 0 ? 0 : 1 - PIXEL,
            0,
            isWide || (meta & 1) != 0 ? 0 : 1 - PIXEL,
            isDeep || (meta & 2) != 0 ? 1 : PIXEL,
            LOW,
            isWide || (meta & 4) != 0 ? 1 : PIXEL);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0, 0, 0, 1, PIXEL, 1);
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        return world.getBlockMetadata(x, y, z) == 0 && this.createUpper(world, x, y, z, () -> true) != 0;
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        this.growUpper(world, x, y, z, () -> true, 3);
    }
}
