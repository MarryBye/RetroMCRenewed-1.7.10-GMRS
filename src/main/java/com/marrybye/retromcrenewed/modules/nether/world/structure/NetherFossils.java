package com.marrybye.retromcrenewed.modules.nether.world.structure;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;

/** The skeletons in the soul sand valley: NetherFossilStructure without the dried ghasts. */
final class NetherFossils {

    private static final int SPACING = 2;
    private static final int SEPARATION = 1;
    private static final int SALT = 14357921;
    private static final int KINDS = 14;
    private static final int LAVA_LEVEL = 32;
    private static final int HIGHEST = 125;

    private NetherFossils() {}

    static boolean isAt(World world, int chunkX, int chunkZ) {
        return StructurePlaces.isRegionStart(world, chunkX, chunkZ, SPACING, SEPARATION, SALT, false)
            && world.getWorldChunkManager()
                .getBiomeGenAt(chunkX * 16 + 16, chunkZ * 16 + 16) == NetherBiomes.soulSandValley;
    }

    static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (!isAt(world, chunkX, chunkZ)) return;
        PlacedTemplate fossil = new PlacedTemplate(
            "nether_fossils/fossil_" + (1 + random.nextInt(KINDS)),
            Orientation.MIRROR_NONE,
            random.nextInt(4));
        // It has to stay within the chunks that exist.
        fossil.minX = chunkX * 16 + random.nextInt(33 - fossil.sizeX);
        fossil.minZ = chunkZ * 16 + random.nextInt(33 - fossil.sizeZ);
        int y = LAVA_LEVEL + random.nextInt(HIGHEST - LAVA_LEVEL + 1);
        while (y > LAVA_LEVEL && !isFloor(world, fossil.minX, y, fossil.minZ)) --y;
        if (y <= LAVA_LEVEL) return;
        fossil.minY = y - 1;
        fossil.forEach(
            (blockX, blockY, blockZ, entry) -> {
                if (!entry.block.isAir()) fossil.place(world, blockX, blockY, blockZ, entry.block);
            });
        placeDriedGhast(world, random, fossil);
    }

    private static void placeDriedGhast(World world, Random random, PlacedTemplate fossil) {
        if (random.nextFloat() >= 0.5F) return;
        int x = fossil.minX + random.nextInt(fossil.sizeX);
        int z = fossil.minZ + random.nextInt(fossil.sizeZ);
        if (world.isAirBlock(x, fossil.minY, z))
            world.setBlock(x, fossil.minY, z, NetherBlocks.driedGhast, random.nextInt(4), 2);
    }

    private static boolean isFloor(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        return world.isAirBlock(x, y, z) && (below == Blocks.soul_sand || below.isNormalCube());
    }
}
