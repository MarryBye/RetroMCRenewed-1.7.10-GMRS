package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.block.IBouncyBlock;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** ShelfMushroomBlock of 26.4. The metadata is the front and, in the bit 4, whether it is grown. */
public class BlockShelfMushroom extends BlockPlacedModel implements IGrowable, IBouncyBlock {

    public static final int GROWN = 4;
    /** While it is placed: the player clicked no wall. */
    private static final int UNDECIDED = 8;

    /** The cap and what is below it when the front is in the north: young, then grown. */
    private static final int[][][] BOXES = { { { 3, 9, 9, 13, 11, 16 }, { 5, 8, 12, 11, 9, 16 } },
        { { 1, 8, 6, 15, 11, 16 }, { 4, 6, 10, 12, 8, 16 } } };

    public BlockShelfMushroom() {
        super(Material.plants, "shelf_mushroom_particle", null);
        this.setStepSound(new ModernSound("shelf_mushroom"));
        ModernBlocks.setup(this, "shelf_mushroom", CreativeTabs.tabDecorations);
    }

    /** The metadata of a mushroom that hangs on this side of a block. */
    public static int getMeta(ForgeDirection side, boolean grown) {
        return side.ordinal() - 2 | (grown ? GROWN : 0);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return (meta & GROWN) == 0 ? "shelf_mushroom_stage0" : "shelf_mushroom_stage1";
    }

    @Override
    public int getModelRotation(int meta) {
        return HorizontalFacing.getRotation(meta);
    }

    private static AxisAlignedBB getBox(int[] box, int meta) {
        double minX = box[0] / 16D;
        double minZ = box[2] / 16D;
        double maxX = box[3] / 16D;
        double maxZ = box[5] / 16D;
        double bottom = box[1] / 16D;
        double top = box[4] / 16D;
        return switch (HorizontalFacing.getSide(meta)) {
            case 2 -> AxisAlignedBB.getBoundingBox(minX, bottom, minZ, maxX, top, maxZ);
            case 3 -> AxisAlignedBB.getBoundingBox(1 - maxX, bottom, 1 - maxZ, 1 - minX, top, 1 - minZ);
            case 4 -> AxisAlignedBB.getBoundingBox(minZ, bottom, 1 - maxX, maxZ, top, 1 - minX);
            default -> AxisAlignedBB.getBoundingBox(1 - maxZ, bottom, minX, 1 - minZ, top, maxX);
        };
    }

    private static int[][] getBoxes(int meta) {
        return BOXES[(meta & GROWN) == 0 ? 0 : 1];
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        AxisAlignedBB cap = getBox(getBoxes(meta)[0], meta);
        AxisAlignedBB bounds = cap.func_111270_a(getBox(getBoxes(meta)[1], meta));
        this.setBlockBounds(
            (float) bounds.minX,
            (float) bounds.minY,
            (float) bounds.minZ,
            (float) bounds.maxX,
            (float) bounds.maxY,
            (float) bounds.maxZ);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity entity) {
        int meta = world.getBlockMetadata(x, y, z);
        for (int[] part : getBoxes(meta)) {
            AxisAlignedBB box = getBox(part, meta).offset(x, y, z);
            if (box.intersectsWith(mask)) list.add(box);
        }
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    private static boolean canHang(World world, int x, int y, int z, int meta) {
        ForgeDirection front = ForgeDirection.getOrientation(HorizontalFacing.getSide(meta));
        return world.isSideSolid(x - front.offsetX, y, z - front.offsetZ, front);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        if (!super.canPlaceBlockAt(world, x, y, z)) return false;
        for (int meta = 0; meta < 4; meta++) if (canHang(world, x, y, z, meta)) return true;
        return false;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return canHang(world, x, y, z, world.getBlockMetadata(x, y, z));
    }

    /** The clicked wall, if there is one. */
    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        if (side >= 2 && canHang(world, x, y, z, side - 2)) return side - 2;
        for (int front = 0; front < 4; front++) if (canHang(world, x, y, z, front)) return front | UNDECIDED;
        return UNDECIDED;
    }

    /** Otherwise the one that the player looks at most. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int best = world.getBlockMetadata(x, y, z);
        if ((best & UNDECIDED) == 0) return;
        double lookX = -Math.sin(Math.toRadians(placer.rotationYaw));
        double lookZ = Math.cos(Math.toRadians(placer.rotationYaw));
        double most = -2;
        for (int meta = 0; meta < 4; meta++) {
            ForgeDirection front = ForgeDirection.getOrientation(HorizontalFacing.getSide(meta));
            double match = -front.offsetX * lookX - front.offsetZ * lookZ;
            if (match <= most || !canHang(world, x, y, z, meta)) continue;
            most = match;
            best = meta;
        }
        world.setBlockMetadataWithNotify(x, y, z, best & ~UNDECIDED, 2);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (this.canBlockStay(world, x, y, z)) return;
        this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return (meta & GROWN) == 0 ? 1 : 2;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public double getRestitution() {
        return 0.75D;
    }

    @Override
    public float getFallReduction() {
        return 0.5F;
    }

    @Override
    public String getBounceSound() {
        return "retromcrenewed:block.shelf_mushroom.bounce";
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        return (world.getBlockMetadata(x, y, z) & GROWN) == 0;
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) | GROWN, 2);
    }
}
