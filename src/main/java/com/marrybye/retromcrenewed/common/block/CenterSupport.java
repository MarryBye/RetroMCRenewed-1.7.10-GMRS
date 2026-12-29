package com.marrybye.retromcrenewed.common.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Block.canSupportCenter of 26.4: whether something small can stand on a block or hang below it. The middle of the face
 * is enough, so chains, slabs, stairs and glass carry it, whatever mod they are from.
 */
public final class CenterSupport {

    /** SupportType.CENTER: two pixels in the middle of the face. */
    private static final double FROM = 7 / 16D;
    private static final double TO = 9 / 16D;
    private static final double TINY = 1.0E-4;

    private CenterSupport() {}

    /** Whether the block above this place carries what hangs here. */
    public static boolean canHangAt(World world, int x, int y, int z) {
        Block above = world.getBlock(x, y + 1, z);
        // UNSTABLE_BOTTOM_CENTER
        return !(above instanceof BlockFenceGate) && isCarrying(world, above, x, y + 1, z, ForgeDirection.DOWN);
    }

    /** Whether the block below this place carries what stands here. */
    public static boolean canStandAt(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        return below.canPlaceTorchOnTop(world, x, y - 1, z) || isCarrying(world, below, x, y - 1, z, ForgeDirection.UP);
    }

    private static boolean isCarrying(World world, Block block, int x, int y, int z, ForgeDirection face) {
        if (block.isSideSolid(world, x, y, z, face)) return true;
        // LeavesBlock.getBlockSupportShape is empty.
        if (block.isLeaves(world, x, y, z)) return false;
        // The posts of panes that connect to one side are not in their boxes.
        if (block instanceof BlockFence || block instanceof BlockWall || block instanceof BlockPane) return true;
        List<AxisAlignedBB> boxes = new ArrayList<>();
        block.addCollisionBoxesToList(
            world,
            x,
            y,
            z,
            AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1),
            boxes,
            null);
        return coversCenter(boxes, x, face == ForgeDirection.UP ? y + 1 : y, z);
    }

    /** The boxes may cover the middle together, as those of stairs do. */
    static boolean coversCenter(List<AxisAlignedBB> boxes, int x, int faceY, int z) {
        double middle = (FROM + TO) / 2;
        for (int quarter = 0; quarter < 4; quarter++) {
            double fromX = x + ((quarter & 1) == 0 ? FROM : middle);
            double fromZ = z + ((quarter & 2) == 0 ? FROM : middle);
            double size = middle - FROM;
            if (boxes.stream()
                .noneMatch(
                    box -> box.minY <= faceY + TINY && box.maxY >= faceY - TINY
                        && box.minX <= fromX + TINY
                        && box.maxX >= fromX + size - TINY
                        && box.minZ <= fromZ + TINY
                        && box.maxZ >= fromZ + size - TINY))
                return false;
        }
        return true;
    }
}
