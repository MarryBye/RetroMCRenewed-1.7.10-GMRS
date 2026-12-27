package com.marrybye.retromcrenewed.modules.pale.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;

/** The features pale_moss_patch and pale_moss_patch_bonemeal: moss over the ground, with plants on it. */
public final class PaleMossPatch {

    private static final int RANGE_Y = 5;
    /** Weights of pale_moss_vegetation. */
    private static final int CARPET = 25;
    private static final int SHORT_GRASS = 25;
    private static final int TALL_GRASS = 10;
    private static final int GRASS_META = 1;
    private static final int DOUBLE_GRASS = 2;
    private static final int UPPER = 8;

    private PaleMossPatch() {}

    static void generate(World world, Random random, int x, int y, int z, int flags) {
        place(world, random, x, y, z, 2 + random.nextInt(3), 2 + random.nextInt(3), 0.3F, flags);
    }

    /** For bone meal. */
    public static void spread(World world, Random random, int x, int y, int z) {
        place(world, random, x, y, z, 1 + random.nextInt(2), 1 + random.nextInt(2), 0.6F, 3);
    }

    private static void place(World world, Random random, int x, int y, int z, int radiusX, int radiusZ, float plants,
        int flags) {
        // VegetationPatchFeature goes one block further than the radius.
        radiusX++;
        radiusZ++;
        for (int dx = -radiusX; dx <= radiusX; dx++) for (int dz = -radiusZ; dz <= radiusZ; dz++) {
            boolean isEdgeX = Math.abs(dx) == radiusX;
            boolean isEdgeZ = Math.abs(dz) == radiusZ;
            if (isEdgeX && isEdgeZ || (isEdgeX || isEdgeZ) && random.nextFloat() > 0.75F) continue;
            int ground = findGround(world, x + dx, y, z + dz);
            if (ground < 0) continue;
            world.setBlock(x + dx, ground, z + dz, PaleBlocks.moss, 0, flags);
            if (random.nextFloat() < plants) grow(world, random, x + dx, ground + 1, z + dz, flags);
        }
    }

    /** The replaceable block below the free place that is next to the given height, or -1. */
    private static int findGround(World world, int x, int y, int z) {
        for (int i = 0; i < RANGE_Y && isFree(world, x, y, z); i++) y--;
        for (int i = 0; i < RANGE_Y && !isFree(world, x, y, z); i++) y++;
        if (y < 2 || !isFree(world, x, y, z)) return -1;
        Block ground = world.getBlock(x, y - 1, z);
        return ground == Blocks.grass || ground == Blocks.dirt
            || ground == Blocks.stone
            || ground == Blocks.mycelium
            || ground == ModernItems.getBlock("moss_block")
            || ground == ModernItems.getBlock("rooted_dirt") ? y - 1 : -1;
    }

    private static boolean isFree(World world, int x, int y, int z) {
        return world.isAirBlock(x, y, z) || world.getBlock(x, y, z) instanceof BlockTallGrass;
    }

    private static void grow(World world, Random random, int x, int y, int z, int flags) {
        int kind = random.nextInt(CARPET + SHORT_GRASS + TALL_GRASS);
        if (!world.isAirBlock(x, y, z)) return;
        if (kind < CARPET) PaleBlocks.carpet.place(world, random, x, y, z, flags);
        else if (kind < CARPET + SHORT_GRASS) world.setBlock(x, y, z, Blocks.tallgrass, GRASS_META, flags);
        else if (world.isAirBlock(x, y + 1, z)) {
            world.setBlock(x, y, z, Blocks.double_plant, DOUBLE_GRASS, 2);
            world.setBlock(x, y + 1, z, Blocks.double_plant, UPPER, 2);
        }
    }
}
