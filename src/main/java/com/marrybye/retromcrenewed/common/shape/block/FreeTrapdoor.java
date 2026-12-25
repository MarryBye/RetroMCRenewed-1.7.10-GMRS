package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Trapdoors as in 26.4: they stay without a block to hold on to and can be placed on floors and ceilings. */
public final class FreeTrapdoor {

    /** Metadata by the direction the player looks to. */
    private static final int[] FACING = { 0, 3, 1, 2 };
    /** Only until {@link #turnToPlayer}, open trapdoors are never placed. */
    private static final int NO_WALL = 4;

    private FreeTrapdoor() {}

    /** @param side 0 for a ceiling, 1 for the floor */
    public static int getMeta(int side) {
        return side == 0 ? NO_WALL | 8 : NO_WALL;
    }

    public static void turnToPlayer(World world, int x, int y, int z, EntityLivingBase placer) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & NO_WALL) != 0) {
            meta = meta & 8 | FACING[MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3];
        }
        world.setBlockMetadataWithNotify(x, y, z, world.isBlockIndirectlyGettingPowered(x, y, z) ? meta | 4 : meta, 2);
    }

    public static void update(BlockTrapDoor trapdoor, World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
        if (powered || neighbor.canProvidePower()) trapdoor.func_150120_a(world, x, y, z, powered);
    }
}
