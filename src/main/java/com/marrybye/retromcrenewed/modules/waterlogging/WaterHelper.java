package com.marrybye.retromcrenewed.modules.waterlogging;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * Small helpers shared by the ocean content and the fluid logging system.
 */
public final class WaterHelper {

    private WaterHelper() {}

    /** Water that flows or stands by itself, of the game or of another mod. */
    public static boolean isLiquid(Block block) {
        return block == Blocks.water || block == Blocks.flowing_water || ModWaters.contains(block);
    }

    /** Whether the block is water or grows in it. Other fluids that only use the material of water are none. */
    public static boolean isWater(Block block) {
        return block.getMaterial() == Material.water && (!(block instanceof IFluidBlock) || ModWaters.contains(block));
    }

    /** Also for the threads that build chunks. */
    public static boolean isWaterCell(IBlockAccess world, int x, int y, int z) {
        return isWater(world.getBlock(x, y, z)) || FluidlogManager.getWaterLevel(world, x, y, z) >= 0;
    }

    /** What is left in place of something that was in water: the water around it. */
    public static Block getWaterAround(IBlockAccess world, int x, int y, int z) {
        Block water = ModWaters.findAround(world, x, y, z);
        return water == null ? Blocks.water : water;
    }

    public static boolean isWater(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (isWater(block)) return true;
        return world instanceof World && FluidlogManager.isWaterlogged((World) world, x, y, z);
    }

    public static boolean isRealWater(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (isWater(block)) {
            return !(block instanceof IWaterCellBlock cell) || cell.isRealWater();
        }
        return world instanceof World && FluidlogManager.isWaterlogged((World) world, x, y, z);
    }

    public static boolean isTouchingWater(World world, int x, int y, int z) {
        for (int side = 0; side < 6; side++) {
            int nx = x + (side == 0 ? -1 : side == 1 ? 1 : 0);
            int ny = y + (side == 2 ? -1 : side == 3 ? 1 : 0);
            int nz = z + (side == 4 ? -1 : side == 5 ? 1 : 0);
            if (isWater(world, nx, ny, nz)) return true;
        }
        return false;
    }

    public static boolean isTouchingRealWater(World world, int x, int y, int z) {
        for (int side = 0; side < 6; side++) {
            int nx = x + (side == 0 ? -1 : side == 1 ? 1 : 0);
            int ny = y + (side == 2 ? -1 : side == 3 ? 1 : 0);
            int nz = z + (side == 4 ? -1 : side == 5 ? 1 : 0);
            if (isRealWater(world, nx, ny, nz)) return true;
        }
        return false;
    }
}
