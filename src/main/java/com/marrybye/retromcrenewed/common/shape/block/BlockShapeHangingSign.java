package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * CeilingHangingSignBlock and WallHangingSignBlock of 26.4 in one block. The metadata is the rotation in sixteenths,
 * how
 * it is attached is in the tile entity.
 */
public class BlockShapeHangingSign extends BlockShapeSign {

    private static final float PLANK_BOTTOM = 14.0F / 16;
    private static final float PLANK_SIDE = 6.0F / 16;

    public BlockShapeHangingSign(ShapeKind kind) {
        super(kind, true);
        this.setStepSound(new ModernSound(kind == ShapeKind.WOOD ? "hanging_sign" : "nether_wood_hanging_sign"));
    }

    @Override
    public Shape getShape() {
        return Shape.HANGING_SIGN;
    }

    private static int getAttachment(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShapeSign sign ? sign.getAttachment()
            : TileEntityShapeSign.CEILING;
    }

    private static boolean isHangingSign(Block block) {
        return block instanceof BlockShapeHangingSign;
    }

    /** Whether it looks along the z axis. */
    private static boolean looksSouth(int meta) {
        return (meta & 7) == 0;
    }

    /** Whether the sign above, if there is one, looks along the same axis, so that the chains go on. */
    public static boolean isBelowSign(World world, int x, int y, int z, int rotation) {
        int above = world.getBlockMetadata(x, y + 1, z);
        return isHangingSign(world.getBlock(x, y + 1, z)) && (above & 3) == 0
            && looksSouth(above) == looksSouth(rotation);
    }

    /** SupportType.CENTER: also under fences, chains and other signs. */
    public static boolean canHangAt(World world, int x, int y, int z) {
        Block above = world.getBlock(x, y + 1, z);
        if (isHangingSign(above) || above instanceof BlockFence
            || above instanceof BlockWall
            || world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)) return true;
        if (above.isLeaves(world, x, y + 1, z) || above.getCollisionBoundingBoxFromPool(world, x, y + 1, z) == null)
            return false;
        above.setBlockBoundsBasedOnState(world, x, y + 1, z);
        return above.getBlockBoundsMinY() <= 0 && above.getBlockBoundsMinX() <= 7.0D / 16
            && above.getBlockBoundsMaxX() >= 9.0D / 16
            && above.getBlockBoundsMinZ() <= 7.0D / 16
            && above.getBlockBoundsMaxZ() >= 9.0D / 16;
    }

    /** WallHangingSignBlock.canPlace: one end of the plank needs a block or another sign like this. */
    public static boolean canAttachAt(World world, int x, int y, int z, int rotation) {
        for (int end = -1; end <= 1; end += 2) {
            int endX = looksSouth(rotation) ? x + end : x;
            int endZ = looksSouth(rotation) ? z : z + end;
            if (isHangingSign(world.getBlock(endX, y, endZ))) {
                if (getAttachment(world, endX, y, endZ) == TileEntityShapeSign.WALL
                    && looksSouth(world.getBlockMetadata(endX, y, endZ)) == looksSouth(rotation)) return true;
                continue;
            }
            ForgeDirection face = looksSouth(rotation) ? end < 0 ? ForgeDirection.EAST : ForgeDirection.WEST
                : end < 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
            if (world.isSideSolid(endX, y, endZ, face)) return true;
        }
        return false;
    }

    /** Whether a click with another hanging sign is meant to put it next to this one. */
    public static boolean extendsAt(World world, int x, int y, int z, int face) {
        if (getAttachment(world, x, y, z) != TileEntityShapeSign.WALL) return face == 0;
        return looksSouth(world.getBlockMetadata(x, y, z)) ? face != 2 && face != 3 : face != 4 && face != 5;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        boolean wall = getAttachment(world, x, y, z) == TileEntityShapeSign.WALL;
        if (!wall && (meta & 3) != 0) {
            this.setBlockBounds(3.0F / 16, 0, 3.0F / 16, 13.0F / 16, 1, 13.0F / 16);
            return;
        }
        float length = wall ? 0 : 1.0F / 16;
        float side = wall ? PLANK_SIDE : 7.0F / 16;
        float top = wall ? 1 : 10.0F / 16;
        if (looksSouth(meta)) this.setBlockBounds(length, 0, side, 1 - length, top, 1 - side);
        else this.setBlockBounds(side, 0, length, 1 - side, top, 1 - length);
    }

    /** Only the plank of those on walls is solid. */
    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        if (getAttachment(world, x, y, z) != TileEntityShapeSign.WALL) return null;
        boolean south = looksSouth(world.getBlockMetadata(x, y, z));
        float sideX = south ? 0 : PLANK_SIDE;
        float sideZ = south ? PLANK_SIDE : 0;
        return AxisAlignedBB
            .getBoundingBox(x + sideX, y + PLANK_BOTTOM, z + sideZ, x + 1 - sideX, y + 1, z + 1 - sideZ);
    }

    /** One on a wall stays without it, as in 26.4. */
    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (getAttachment(world, x, y, z) == TileEntityShapeSign.WALL || canHangAt(world, x, y, z)) return;
        this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ShapeBlocks.getItem(this.getKind(), Shape.HANGING_SIGN);
    }
}
