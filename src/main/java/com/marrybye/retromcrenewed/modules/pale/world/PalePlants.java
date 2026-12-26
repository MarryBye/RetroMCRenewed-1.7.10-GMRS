package com.marrybye.retromcrenewed.modules.pale.world;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;

/** What grows between the trees of the pale garden. */
public final class PalePlants {

    private static final int TRIES = 96;

    private PalePlants() {}

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        int x = (chunkX << 4) + 8;
        int z = (chunkZ << 4) + 8;
        if (PaleBiomes.paleGarden == null || world.getBiomeGenForCoords(x + 8, z + 8) != PaleBiomes.paleGarden) return;
        int mossX = x + random.nextInt(16);
        int mossZ = z + random.nextInt(16);
        PaleMossPatch.generate(world, random, mossX, getGround(world, mossX, mossZ), mossZ, 2);
        // flower_pale_garden and pale_garden_flowers
        if (random.nextInt(32) == 0) growFlowers(world, random, x, z);
        if (random.nextInt(8) == 0) growFlowers(world, random, x, z);
    }

    /** Below the trees. */
    private static int getGround(World world, int x, int z) {
        int y = world.getHeightValue(x, z);
        while (y > 1 && !(world.getBlock(x, y - 1, z)
            .isOpaqueCube()
            && !world.getBlock(x, y - 1, z)
                .isWood(world, x, y - 1, z)
            && !world.getBlock(x, y - 1, z)
                .isLeaves(world, x, y - 1, z)))
            y--;
        return y;
    }

    private static void growFlowers(World world, Random random, int x, int z) {
        int centerX = x + random.nextInt(16);
        int centerZ = z + random.nextInt(16);
        int centerY = getGround(world, centerX, centerZ);
        for (int i = 0; i < TRIES; i++) {
            int flowerX = centerX + spread(random, 7);
            int flowerY = centerY + spread(random, 3);
            int flowerZ = centerZ + spread(random, 7);
            if (world.isAirBlock(flowerX, flowerY, flowerZ)
                && PaleBlocks.eyeblossom.canBlockStay(world, flowerX, flowerY, flowerZ))
                world.setBlock(flowerX, flowerY, flowerZ, PaleBlocks.eyeblossom, 0, 2);
        }
    }

    private static int spread(Random random, int range) {
        return random.nextInt(range + 1) - random.nextInt(range + 1);
    }
}
