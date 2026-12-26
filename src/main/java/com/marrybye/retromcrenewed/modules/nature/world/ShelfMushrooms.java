package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.block.BlockShelfMushroom;

/** ShelfMushroomDecorator of 26.4. */
final class ShelfMushrooms {

    private static final float CHANCE = 0.25F;
    private static final int LOWEST = 1;
    private static final int HIGHEST = 4;

    private ShelfMushrooms() {}

    /** Two sides that meet at a corner. */
    static void growOnTree(World world, Random random, List<ChunkCoordinates> logs, int foot, int flags) {
        int first = random.nextInt(ModernTree.SIDES.length);
        ForgeDirection[] sides = { ModernTree.SIDES[first], ModernTree.SIDES[(first + 1) % ModernTree.SIDES.length] };
        for (ChunkCoordinates log : logs) {
            if (log.posY - foot < LOWEST || log.posY - foot > HIGHEST) continue;
            for (ForgeDirection side : sides) {
                if (random.nextFloat() > CHANCE) continue;
                int x = log.posX + side.offsetX;
                int z = log.posZ + side.offsetZ;
                if (!isFree(world, x, log.posY, z) || world.getBlock(x, log.posY - 1, z) == NatureBlocks.shelfMushroom)
                    continue;
                place(world, random, x, log.posY, z, side, flags);
                break;
            }
        }
    }

    static void growOnFallenLog(World world, Random random, List<ChunkCoordinates> logs, ForgeDirection along,
        int flags) {
        ForgeDirection side = along.getRotation(ForgeDirection.UP);
        for (ChunkCoordinates log : logs)
            for (ForgeDirection front : new ForgeDirection[] { side, side.getOpposite() }) {
                if (random.nextFloat() > CHANCE) continue;
                int x = log.posX + front.offsetX;
                int z = log.posZ + front.offsetZ;
                if (isFree(world, x, log.posY, z) && !hasNeighbor(world, x, log.posY, z)
                    && !hasNeighbor(world, log.posX, log.posY, log.posZ))
                    place(world, random, x, log.posY, z, front, flags);
            }
    }

    private static void place(World world, Random random, int x, int y, int z, ForgeDirection front, int flags) {
        world.setBlock(
            x,
            y,
            z,
            NatureBlocks.shelfMushroom,
            BlockShelfMushroom.getMeta(front, random.nextBoolean()),
            flags);
    }

    private static boolean hasNeighbor(World world, int x, int y, int z) {
        for (ForgeDirection side : ModernTree.SIDES)
            if (world.getBlock(x + side.offsetX, y, z + side.offsetZ) == NatureBlocks.shelfMushroom) return true;
        return false;
    }

    private static boolean isFree(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (!block.isReplaceable(world, x, y, z)) return false;
        for (ForgeDirection side : ForgeDirection.values())
            if (world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ)
                .getMaterial() == Material.water) return false;
        return true;
    }
}
