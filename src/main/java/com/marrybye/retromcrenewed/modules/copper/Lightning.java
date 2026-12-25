package com.marrybye.retromcrenewed.modules.copper;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.copper.block.BlockLightningRod;
import com.marrybye.retromcrenewed.modules.copper.block.TileEntityLightningRod;

/** What lightning has to do with copper: ServerLevel.findLightningRod and LightningBolt of 26.4. */
public final class Lightning {

    private static final int RANGE = 128;
    private static final int SPARKS = 10;

    private Lightning() {}

    /** The place above the nearest rod that nothing covers, or null. */
    public static int[] findRod(World world, int x, int y, int z) {
        if (!CopperConfig.lightningRods) return null;
        int[] best = null;
        double nearest = RANGE * RANGE;
        for (int chunkX = x - RANGE >> 4; chunkX <= x + RANGE >> 4; chunkX++)
            for (int chunkZ = z - RANGE >> 4; chunkZ <= z + RANGE >> 4; chunkZ++) {
                if (!world.blockExists(chunkX << 4, 0, chunkZ << 4)) continue;
                for (Object object : world.getChunkFromChunkCoords(chunkX, chunkZ).chunkTileEntityMap.values()) {
                    if (!(object instanceof TileEntityLightningRod)) continue;
                    TileEntity rod = (TileEntity) object;
                    double distance = rod.getDistanceFrom(x + 0.5D, y + 0.5D, z + 0.5D);
                    if (distance > nearest || !isHighest(world, rod.xCoord, rod.yCoord, rod.zCoord)) continue;
                    nearest = distance;
                    best = new int[] { rod.xCoord, rod.yCoord + 1, rod.zCoord };
                }
            }
        return best;
    }

    private static boolean isHighest(World world, int x, int y, int z) {
        for (int above = world.getActualHeight() - 1; above > y; above--)
            if (!world.isAirBlock(x, above, z)) return false;
        return true;
    }

    public static void onStrike(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (world.isRemote) {
            if (block instanceof BlockLightningRod)
                BlockLightningRod.showSparks(world, x, y, z, SPARKS + world.rand.nextInt(10));
            return;
        }
        if (block instanceof BlockLightningRod rod) rod.onStrike(world, x, y, z);
        CopperFamily family = CopperFamily.of(block);
        if (family == null) return;
        // A strike cleans the copper that it hits, and some of what is around it.
        int state = family.getState(block, world.getBlockMetadata(x, y, z));
        if (state > 0 && state < CopperFamily.WAXED) family.setState(world, x, y, z, 0);
        Random random = world.rand;
        for (int walks = 3 + random.nextInt(3); walks > 0; walks--) {
            int[] at = { x, y, z };
            for (int steps = 1 + random.nextInt(8); steps > 0 && at != null; steps--) at = clean(world, at);
        }
    }

    /** Cleans one of the blocks around and gives its place. */
    private static int[] clean(World world, int[] from) {
        for (int i = 0; i < 10; i++) {
            int x = from[0] + world.rand.nextInt(3) - 1;
            int y = from[1] + world.rand.nextInt(3) - 1;
            int z = from[2] + world.rand.nextInt(3) - 1;
            Block block = world.getBlock(x, y, z);
            CopperFamily family = CopperFamily.of(block);
            if (family == null) continue;
            int state = family.getState(block, world.getBlockMetadata(x, y, z));
            if (state >= CopperFamily.WAXED) continue;
            if (state > 0) family.setState(world, x, y, z, state - 1);
            return new int[] { x, y, z };
        }
        return null;
    }
}
