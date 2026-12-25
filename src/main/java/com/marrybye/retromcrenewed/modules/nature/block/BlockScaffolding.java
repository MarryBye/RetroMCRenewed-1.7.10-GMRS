package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterloggable;

/**
 * ScaffoldingBlock of 26.4. The metadata holds the distance to the ground, and 8 for one that hangs over the air. The
 * entities on top of it stand, all others climb in it.
 */
public class BlockScaffolding extends BlockPlacedModel implements IWaterloggable {

    public static final int MAX_DISTANCE = 7;
    private static final int BOTTOM = 8;
    private static final double EPSILON = 1.0E-5D;
    private static final Material SCAFFOLDING = new Material(MapColor.sandColor);
    /** In pixels: the board and the four posts, and the board at the bottom of a hanging one. */
    private static final int[][] STABLE = { { 0, 14, 0, 16, 16, 16 }, { 0, 0, 0, 2, 16, 2 }, { 14, 0, 0, 16, 16, 2 },
        { 0, 0, 14, 2, 16, 16 }, { 14, 0, 14, 16, 16, 16 } };
    private static final int[] BOTTOM_BOARD = { 0, 0, 0, 16, 2, 16 };

    public BlockScaffolding() {
        super(SCAFFOLDING, "scaffolding_top", null);
        this.setStepSound(new ModernSound("scaffolding"));
        ModernBlocks.setup(this, "scaffolding", CreativeTabs.tabDecorations);
    }

    /** Whether somebody climbs in it. */
    public static boolean contains(Entity entity) {
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY),
            MathHelper.floor_double(entity.posZ)) == NatureBlocks.scaffolding;
    }

    /** Blocks to the next one that stands on the ground, at most {@link #MAX_DISTANCE}. */
    public static int getDistance(IBlockAccess world, int x, int y, int z) {
        int distance = MAX_DISTANCE;
        Block below = world.getBlock(x, y - 1, z);
        if (below == NatureBlocks.scaffolding) distance = world.getBlockMetadata(x, y - 1, z) & 7;
        else if (below.isSideSolid(world, x, y - 1, z, ForgeDirection.UP)) return 0;
        for (int side = 2; side < 6; side++) {
            int nextX = x + Facing.offsetsXForSide[side];
            int nextZ = z + Facing.offsetsZForSide[side];
            if (world.getBlock(nextX, y, nextZ) == NatureBlocks.scaffolding)
                distance = Math.min(distance, (world.getBlockMetadata(nextX, y, nextZ) & 7) + 1);
        }
        return distance;
    }

    private static int getMeta(IBlockAccess world, int x, int y, int z) {
        int distance = getDistance(world, x, y, z);
        return distance > 0 && world.getBlock(x, y - 1, z) != NatureBlocks.scaffolding ? distance | BOTTOM : distance;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return getMeta(world, x, y, z);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int old = world.getBlockMetadata(x, y, z);
        int meta = getMeta(world, x, y, z);
        if ((meta & 7) == MAX_DISTANCE) {
            if ((old & 7) == MAX_DISTANCE)
                world.spawnEntityInWorld(new EntityFallingBlock(world, x + 0.5D, y + 0.5D, z + 0.5D, this, meta));
            else world.func_147480_a(x, y, z, true);
        } else if (meta != old) world.setBlockMetadataWithNotify(x, y, z, meta, 3);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return (meta & BOTTOM) != 0 ? "scaffolding_unstable" : "scaffolding_stable";
    }

    @Override
    public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        return true;
    }

    private static AxisAlignedBB getBox(int[] shape, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(
            x + shape[0] / 16.0D,
            y + shape[1] / 16.0D,
            z + shape[2] / 16.0D,
            x + shape[3] / 16.0D,
            y + shape[4] / 16.0D,
            z + shape[5] / 16.0D);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        double feet = entity == null ? y + 1 : entity.boundingBox.minY;
        if (feet > y + 1 - EPSILON && (entity == null || !NatureModule.get()
            .isDescending(entity))) {
            for (int[] shape : STABLE) add(getBox(shape, x, y, z), mask, list);
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & 7) != 0 && (meta & BOTTOM) != 0 && feet > y - EPSILON)
            add(getBox(BOTTOM_BOARD, x, y, z), mask, list);
    }

    private static void add(AxisAlignedBB box, AxisAlignedBB mask, List<AxisAlignedBB> list) {
        if (mask.intersectsWith(box)) list.add(box);
    }

    /** One can see and reach through it, except with more scaffolding in the hand. */
    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end) {
        if (world.isRemote && NatureModule.get()
            .isHolding(this)) {
            MovingObjectPosition hit = super.collisionRayTrace(world, x, y, z, start, end);
            // From inside 26.4 takes the side that one looks away from.
            if (hit != null && contains(start, x, y, z)) hit.sideHit = Facing.oppositeSide[getLooking(start, end)];
            return hit;
        }
        MovingObjectPosition nearest = null;
        for (int[] shape : STABLE) nearest = getNearer(nearest, shape, x, y, z, start, end);
        return (world.getBlockMetadata(x, y, z) & BOTTOM) != 0 ? getNearer(nearest, BOTTOM_BOARD, x, y, z, start, end)
            : nearest;
    }

    private static MovingObjectPosition getNearer(MovingObjectPosition nearest, int[] shape, int x, int y, int z,
        Vec3 start, Vec3 end) {
        MovingObjectPosition hit = getBox(shape, x, y, z).calculateIntercept(start, end);
        if (hit == null
            || nearest != null && start.squareDistanceTo(nearest.hitVec) <= start.squareDistanceTo(hit.hitVec))
            return nearest;
        return new MovingObjectPosition(x, y, z, hit.sideHit, hit.hitVec);
    }

    public static boolean contains(Vec3 point, int x, int y, int z) {
        return point.xCoord >= x && point.xCoord <= x + 1
            && point.yCoord >= y
            && point.yCoord <= y + 1
            && point.zCoord >= z
            && point.zCoord <= z + 1;
    }

    private static int getLooking(Vec3 start, Vec3 end) {
        double x = end.xCoord - start.xCoord;
        double y = end.yCoord - start.yCoord;
        double z = end.zCoord - start.zCoord;
        if (Math.abs(y) >= Math.max(Math.abs(x), Math.abs(z))) return y < 0 ? 0 : 1;
        return Math.abs(x) > Math.abs(z) ? x < 0 ? 4 : 5 : z < 0 ? 2 : 3;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return side == ForgeDirection.UP;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }
}
