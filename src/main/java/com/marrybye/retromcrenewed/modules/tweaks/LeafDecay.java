package com.marrybye.retromcrenewed.modules.tweaks;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Modern leaf decay: a leaf lives while a chain of leaves leads to a log, 26.4 {@code LeavesBlock}. */
public final class LeafDecay {

    /** Blocks from the log to the last living leaf. 1.7.10 has 4. */
    private static final int MAX_DISTANCE = 6;

    /** Bit of leaves placed by a player, which never decay. */
    private static final int PERSISTENT = 4;
    /** Bit of leaves that wait for a check. */
    private static final int CHECK_DECAY = 8;

    private LeafDecay() {}

    /**
     * Whether the block is a leaf that waits for the check of the game, which only knows four blocks, but is close
     * enough to a log. It stops waiting then.
     */
    public static boolean keep(World world, Block block, int x, int y, int z) {
        if (!(block instanceof BlockLeavesBase) || !TweaksConfig.isEnabled() || !TweaksConfig.isLeavesModernDecay())
            return false;
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & CHECK_DECAY) == 0 || (meta & PERSISTENT) != 0) return false;
        // Some mods have other leaves behind this bit.
        if (block.damageDropped(meta) != block.damageDropped(meta & ~CHECK_DECAY)) return false;
        if (!isAreaLoaded(world, x, y, z)) return true;
        if (!isConnectedToLog(world, x, y, z)) return false;
        world.setBlockMetadataWithNotify(x, y, z, meta & ~CHECK_DECAY, 4);
        return true;
    }

    /** Whether every block that can decide about the leaf is loaded. */
    private static boolean isAreaLoaded(World world, int x, int y, int z) {
        return world.checkChunksExist(
            x - MAX_DISTANCE - 1,
            y,
            z - MAX_DISTANCE - 1,
            x + MAX_DISTANCE + 1,
            y,
            z + MAX_DISTANCE + 1);
    }

    private static boolean isConnectedToLog(World world, int x, int y, int z) {
        Queue<ChunkCoordinates> border = new ArrayDeque<>();
        Set<ChunkCoordinates> seen = new HashSet<>();
        ChunkCoordinates start = new ChunkCoordinates(x, y, z);
        border.add(start);
        seen.add(start);
        for (int distance = 1; distance <= MAX_DISTANCE; distance++) {
            for (int left = border.size(); left > 0; left--) {
                ChunkCoordinates leaf = border.remove();
                for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                    int px = leaf.posX + side.offsetX;
                    int py = leaf.posY + side.offsetY;
                    int pz = leaf.posZ + side.offsetZ;
                    ChunkCoordinates next = new ChunkCoordinates(px, py, pz);
                    if (!seen.add(next)) continue;
                    Block block = world.getBlock(px, py, pz);
                    if (block.canSustainLeaves(world, px, py, pz)) return true;
                    if (block.isLeaves(world, px, py, pz)) border.add(next);
                }
            }
        }
        return false;
    }
}
