package com.marrybye.retromcrenewed.modules.redstone.piston;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.IPistonBlock;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneConfig;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockSlime;
import com.marrybye.retromcrenewed.modules.redstone.piston.PistonStructure.Pos;

/**
 * What pistons of 26.4 do with slime and honey blocks. Without such a block in front of it a piston works as in 1.7.10,
 * so
 * that mods which change pistons still can.
 */
public final class StickyPistons {

    private static final int STICKY_HEAD = 8;
    /** Neither the clients nor the neighbours are told, as in vanilla pistons. */
    private static final int SILENT = 4;
    /** 1.7.10 pushes entities a little further than the block. */
    private static final float MARGIN = 0.0625F;
    private static final float STEP = 0.5F;

    private StickyPistons() {}

    /** Whether one of the blocks that the piston would push is sticky. */
    public static boolean isStickyLine(World world, int x, int y, int z, int facing) {
        if (!RedstoneConfig.stickyBlocks) return false;
        for (int i = 0; i <= PistonStructure.MAX_BLOCKS; i++) {
            x += Facing.offsetsXForSide[facing];
            y += Facing.offsetsYForSide[facing];
            z += Facing.offsetsZForSide[facing];
            Block block = world.getBlock(x, y, z);
            if (PistonStructure.isSticky(block)) return true;
            if (block.isAir(world, x, y, z) || block.getMobilityFlag() != 0) return false;
        }
        return false;
    }

    public static boolean isSticky(Block block) {
        return RedstoneConfig.stickyBlocks && PistonStructure.isSticky(block);
    }

    public static boolean isOnlyPushed(Block block) {
        return PistonStructure.isOnlyPushed(block);
    }

    public static boolean canExtend(World world, int x, int y, int z, int facing) {
        return new PistonStructure(world, new Pos(x, y, z), facing, true).resolve();
    }

    /** {@code PistonBaseBlock.moveBlocks}. */
    public static boolean move(World world, int x, int y, int z, int facing, boolean extending, boolean stickyPiston) {
        Pos piston = new Pos(x, y, z);
        Pos arm = piston.move(facing, 1);
        if (!extending && world.getBlock(arm.x, arm.y, arm.z) == Blocks.piston_head)
            world.setBlock(arm.x, arm.y, arm.z, Blocks.air, 0, SILENT);
        PistonStructure structure = new PistonStructure(world, piston, facing, extending);
        if (!structure.resolve()) return false;

        List<Pos> moved = structure.moved;
        Map<Pos, Block> left = new LinkedHashMap<>();
        Block[] blocks = new Block[moved.size()];
        int[] metas = new int[moved.size()];
        for (int i = 0; i < blocks.length; i++) {
            Pos pos = moved.get(i);
            blocks[i] = world.getBlock(pos.x, pos.y, pos.z);
            metas[i] = world.getBlockMetadata(pos.x, pos.y, pos.z);
            left.put(pos, blocks[i]);
        }
        for (int i = structure.destroyed.size() - 1; i >= 0; i--) {
            Pos pos = structure.destroyed.get(i);
            Block block = world.getBlock(pos.x, pos.y, pos.z);
            block.dropBlockAsItem(world, pos.x, pos.y, pos.z, world.getBlockMetadata(pos.x, pos.y, pos.z), 0);
            world.setBlockToAir(pos.x, pos.y, pos.z);
        }
        for (int i = blocks.length - 1; i >= 0; i--) {
            Pos to = moved.get(i)
                .move(structure.direction, 1);
            left.remove(to);
            place(world, to, blocks[i], metas[i], facing, extending, metas[i]);
        }
        if (extending) {
            int head = facing | (stickyPiston ? STICKY_HEAD : 0);
            left.remove(arm);
            place(world, arm, Blocks.piston_head, head, facing, true, head);
        }
        for (Pos pos : left.keySet()) world.setBlock(pos.x, pos.y, pos.z, Blocks.air, 0, 2);
        for (int i = blocks.length - 1; i >= 0; i--) {
            Pos pos = moved.get(i);
            world.notifyBlocksOfNeighborChange(pos.x, pos.y, pos.z, blocks[i]);
        }
        if (extending) world.notifyBlocksOfNeighborChange(arm.x, arm.y, arm.z, Blocks.piston_head);
        return true;
    }

    private static void place(World world, Pos pos, Block block, int meta, int facing, boolean extending,
        int movingMeta) {
        world.setBlock(pos.x, pos.y, pos.z, Blocks.piston_extension, movingMeta, SILENT);
        world
            .setTileEntity(pos.x, pos.y, pos.z, BlockPistonMoving.getTileEntity(block, meta, facing, extending, false));
    }

    /**
     * {@code PistonMovingBlockEntity.moveCollidedEntities} and {@code moveStuckEntities}: slime throws away what it
     * hits, honey
     * takes along what stands on it. 1.7.10 itself moves entities only while a piston extends.
     */
    public static void moveEntities(TileEntityPiston tile, float progress) {
        Block block = tile.getStoredBlockID();
        if (progress >= 1.0F || !isSticky(block)) return;
        boolean extending = tile.isExtending();
        int facing = tile.getPistonOrientation();
        int direction = extending ? facing : Facing.oppositeSide[facing];
        double dx = Facing.offsetsXForSide[direction];
        double dy = Facing.offsetsYForSide[direction];
        double dz = Facing.offsetsZForSide[direction];
        // The tile is where the block arrives.
        double back = progress - 1.0D;
        AxisAlignedBB box = AxisAlignedBB
            .getBoundingBox(tile.xCoord, tile.yCoord, tile.zCoord, tile.xCoord + 1, tile.yCoord + 1, tile.zCoord + 1)
            .offset(dx * back, dy * back, dz * back);
        World world = tile.getWorldObj();
        for (Entity entity : find(world, box.addCoord(dx * STEP, dy * STEP, dz * STEP))) {
            if (block instanceof BlockSlime) {
                if (dx != 0) entity.motionX = dx;
                if (dy != 0) entity.motionY = dy;
                if (dz != 0) entity.motionZ = dz;
            }
            if (!extending) push(entity, dx, dy, dz, STEP + MARGIN);
        }
        if (dy != 0 || !(block instanceof IPistonBlock moved) || moved.getPistonKind() != IPistonBlock.Kind.CARRYING)
            return;
        AxisAlignedBB top = AxisAlignedBB
            .getBoundingBox(box.minX, box.maxY - MARGIN, box.minZ, box.maxX, box.maxY + 0.5D, box.maxZ);
        for (Entity entity : find(world, top)) {
            if (entity.onGround && entity.boundingBox.minY >= top.minY - 1.0E-3D
                && entity.posX >= top.minX
                && entity.posX <= top.maxX
                && entity.posZ >= top.minZ
                && entity.posZ <= top.maxZ) push(entity, dx, dy, dz, STEP);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Entity> find(World world, AxisAlignedBB box) {
        return world.getEntitiesWithinAABBExcludingEntity(null, box);
    }

    private static void push(Entity entity, double dx, double dy, double dz, double distance) {
        entity.moveEntity(dx * distance, dy * distance, dz * distance);
    }
}
