package com.marrybye.retromcrenewed.modules.end.dragon;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

/** The fountain in the middle of the island: EndPodiumFeature of 26.4, which looks like the exit of 1.7.10. */
final class EndPodium {

    private static final int PILLAR = 4;

    private EndPodium() {}

    static void place(World world, ChunkCoordinates at, boolean active) {
        // Portal blocks vanish outside the overworld while this is not set.
        BlockEndPortal.field_149948_a = true;
        try {
            for (int y = -1; y < PILLAR; y++) {
                for (int x = -4; x <= 4; x++) {
                    for (int z = -4; z <= 4; z++) {
                        double distance = x * x + y * y + z * z;
                        boolean inside = distance < 2.5D * 2.5D;
                        if (!inside && distance >= 3.5D * 3.5D) continue;
                        set(world, at.posX + x, at.posY + y, at.posZ + z, choose(y, inside, active), active);
                    }
                }
            }
            for (int y = 0; y < PILLAR; y++) set(world, at.posX, at.posY + y, at.posZ, Blocks.bedrock, false);
            int torches = at.posY + 2;
            world.setBlock(at.posX + 1, torches, at.posZ, Blocks.torch, 1, 3);
            world.setBlock(at.posX - 1, torches, at.posZ, Blocks.torch, 2, 3);
            world.setBlock(at.posX, torches, at.posZ + 1, Blocks.torch, 3, 3);
            world.setBlock(at.posX, torches, at.posZ - 1, Blocks.torch, 4, 3);
        } finally {
            BlockEndPortal.field_149948_a = false;
        }
    }

    private static Block choose(int y, boolean inside, boolean active) {
        if (y > 0) return Blocks.air;
        if (y < 0) return inside ? Blocks.bedrock : Blocks.end_stone;
        return !inside ? Blocks.bedrock : active ? Blocks.end_portal : Blocks.air;
    }

    private static void set(World world, int x, int y, int z, Block block, boolean drop) {
        Block old = world.getBlock(x, y, z);
        if (old == block) return;
        if (drop && !old.isAir(world, x, y, z) && old != Blocks.bedrock) world.func_147480_a(x, y, z, true);
        world.setBlock(x, y, z, block, 0, 3);
    }

    /** Looks for the podium around a block of its portal. */
    static ChunkCoordinates findAround(World world, int x, int y, int z) {
        for (int atX = x - 2; atX <= x + 2; atX++) {
            for (int atZ = z - 2; atZ <= z + 2; atZ++) {
                if (isPodium(world, atX, y, atZ)) return new ChunkCoordinates(atX, y, atZ);
            }
        }
        return null;
    }

    /** Whether the bedrock of a podium is around its middle. */
    static boolean isPodium(World world, int x, int y, int z) {
        for (int up = 0; up < PILLAR; up++) if (world.getBlock(x, y + up, z) != Blocks.bedrock) return false;
        for (int atX = -3; atX <= 3; atX++) {
            for (int atZ = -3; atZ <= 3; atZ++) {
                double distance = atX * atX + atZ * atZ;
                if (distance >= 3.5D * 3.5D) continue;
                boolean inside = distance < 2.5D * 2.5D;
                if (!inside && world.getBlock(x + atX, y, z + atZ) != Blocks.bedrock) return false;
            }
        }
        return true;
    }

    /** Turns a podium into ground. */
    static void remove(World world, ChunkCoordinates at) {
        for (int y = -1; y < PILLAR; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    Block block = world.getBlock(at.posX + x, at.posY + y, at.posZ + z);
                    if (block == Blocks.bedrock || block == Blocks.end_portal)
                        world.setBlock(at.posX + x, at.posY + y, at.posZ + z, Blocks.end_stone, 0, 3);
                }
            }
        }
    }
}
