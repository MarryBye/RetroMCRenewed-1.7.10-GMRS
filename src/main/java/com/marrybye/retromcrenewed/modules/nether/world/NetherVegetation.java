package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherVines;

/** The small plants of the forests: nylium_bonemeal, crimson_forest_vegetation and the like of 26.4. */
public final class NetherVegetation {

    private static final int BONEMEAL_TRIES = 9;

    private NetherVegetation() {}

    /** What bone meal does; the place is above the nylium. */
    public static void growOnNylium(World world, Random random, int x, int y, int z) {
        Block nylium = world.getBlock(x, y - 1, z);
        if (nylium == NetherBlocks.crimsonNylium) {
            for (int i = 0; i < BONEMEAL_TRIES; ++i) place(world, random, x, y, z, 2, crimson(random));
        } else if (nylium == NetherBlocks.warpedNylium) {
            for (int i = 0; i < BONEMEAL_TRIES; ++i) place(world, random, x, y, z, 2, warped(random));
            for (int i = 0; i < BONEMEAL_TRIES; ++i) place(world, random, x, y, z, 2, NetherBlocks.netherSprouts);
            if (random.nextInt(8) == 0) growTwistingVines(world, random, x, y, z, BONEMEAL_TRIES, 3, 1);
        }
    }

    /** By the weights 87, 11 and 1. */
    static Block crimson(Random random) {
        int weight = random.nextInt(99);
        return weight < 87 ? NetherBlocks.crimsonRoots
            : weight < 98 ? NetherBlocks.crimsonFungus : NetherBlocks.warpedFungus;
    }

    /** By the weights 85, 1, 13 and 1. */
    static Block warped(Random random) {
        int weight = random.nextInt(100);
        return weight < 85 ? NetherBlocks.warpedRoots
            : weight < 86 ? NetherBlocks.crimsonRoots
                : weight < 99 ? NetherBlocks.warpedFungus : NetherBlocks.crimsonFungus;
    }

    /** Offset of a trapezoid without a plateau. */
    static int spread(Random random, int range) {
        return random.nextInt(range + 1) - random.nextInt(range + 1);
    }

    private static void place(World world, Random random, int x, int y, int z, int range, Block plant) {
        x += spread(random, range);
        z += spread(random, range);
        if (world.isAirBlock(x, y, z) && plant.canBlockStay(world, x, y, z)) world.setBlock(x, y, z, plant, 0, 3);
    }

    private static boolean canTwistOn(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        return world.isAirBlock(x, y, z) && (below == Blocks.netherrack || below == NetherBlocks.warpedNylium
            || below == NetherBlocks.warpedWartBlock);
    }

    /** twisting_vines of 26.4. */
    static void growTwistingVines(World world, Random random, int x, int y, int z, int tries, int width, int height) {
        if (!canTwistOn(world, x, y, z)) return;
        for (int i = 0; i < tries; ++i) {
            int atX = x + random.nextInt(width * 2 + 1) - width;
            int atY = y + random.nextInt(height * 2 + 1) - height;
            int atZ = z + random.nextInt(width * 2 + 1) - width;
            for (int down = 0; down < 32 && atY > 1 && world.isAirBlock(atX, atY - 1, atZ); ++down) --atY;
            if (!canTwistOn(world, atX, atY, atZ)) continue;
            int length = getTwistingLength(random, height > 1);
            for (int j = 0; j <= length; ++j, ++atY) {
                boolean last = j == length || !world.isAirBlock(atX, atY + 1, atZ);
                int age = 17 + random.nextInt(9);
                world.setBlock(
                    atX,
                    atY,
                    atZ,
                    last ? NetherBlocks.twistingVines : NetherBlocks.twistingVinesPlant,
                    last ? BlockNetherVines.getMeta(age) : 0,
                    2);
                if (last) break;
            }
        }
    }

    /** Blocks below the tip; the weights are 10, 2 and 3. */
    private static int getTwistingLength(Random random, boolean wild) {
        int max = wild ? 8 : 2;
        int weight = random.nextInt(15);
        if (weight < 10) return random.nextInt(max);
        return weight < 12 ? 1 + random.nextInt(max * 2 - 1) : 0;
    }
}
