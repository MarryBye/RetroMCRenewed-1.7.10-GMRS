package com.marrybye.retromcrenewed.modules.trees;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

/** The logs of a tree that has grown, with its leaves. */
final class Tree {

    /** Blocks from the log to the last living leaf, as in 26.4. */
    private static final int LEAF_DISTANCE = 6;
    /** A trunk without them is a house or a dead tree. */
    private static final int FEWEST_LEAVES = 4;
    /** Of leaves that a player has placed. */
    private static final int PLACED_LEAVES = 4;

    private final World world;
    private final Block kind;
    private final int kindMeta;

    /** The nearest to the start first. */
    final List<ChunkCoordinates> logs = new ArrayList<>();
    final List<ChunkCoordinates> leaves = new ArrayList<>();

    private Tree(World world, int x, int y, int z) {
        this.world = world;
        this.kind = getLog(world, x, y, z);
        this.kindMeta = this.kind == null ? 0 : this.kind.damageDropped(world.getBlockMetadata(x, y, z));
    }

    /** The tree of this log, or null if it is none. */
    static Tree find(World world, int x, int y, int z) {
        Tree tree = new Tree(world, x, y, z);
        if (tree.kind == null || !tree.findLogs(new ChunkCoordinates(x, y, z))) return null;
        tree.findLeaves();
        return tree.leaves.size() < FEWEST_LEAVES ? null : tree;
    }

    /** The log that is or was there, or null. */
    private static Block getLog(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block == TreesModule.choppedLog) {
            TileEntityChoppedLog tile = BlockChoppedLog.getTile(world, x, y, z);
            return tile == null ? null : tile.getLog();
        }
        return block.isWood(world, x, y, z) && block.canSustainLeaves(world, x, y, z)
            && !PlacedLogs.contains(world, x, y, z) ? block : null;
    }

    Block getKind() {
        return this.kind;
    }

    int getKindMeta() {
        return this.kindMeta;
    }

    private boolean isPart(int x, int y, int z) {
        return getLog(this.world, x, y, z) == this.kind
            && this.kind.damageDropped(this.world.getBlockMetadata(x, y, z)) == this.kindMeta;
    }

    /** Also the diagonal ones: branches and many leaves of 1.7.10 only touch at an edge. */
    private static List<ChunkCoordinates> around(ChunkCoordinates at) {
        List<ChunkCoordinates> around = new ArrayList<>(27);
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -1; dz <= 1; dz++) around.add(new ChunkCoordinates(at.posX + dx, at.posY + dy, at.posZ + dz));
        return around;
    }

    private boolean findLogs(ChunkCoordinates start) {
        Queue<ChunkCoordinates> border = new ArrayDeque<>();
        Set<ChunkCoordinates> seen = new HashSet<>();
        border.add(start);
        seen.add(start);
        while (!border.isEmpty()) {
            ChunkCoordinates log = border.remove();
            this.logs.add(log);
            if (this.logs.size() > TreesConfig.maxLogs) return false;
            for (ChunkCoordinates next : around(log)) {
                if (this.world.blockExists(next.posX, next.posY, next.posZ)
                    && this.isPart(next.posX, next.posY, next.posZ)
                    && seen.add(next)) border.add(next);
            }
        }
        return true;
    }

    private boolean isLeaf(ChunkCoordinates at) {
        if (!this.world.blockExists(at.posX, at.posY, at.posZ)) return false;
        Block block = this.world.getBlock(at.posX, at.posY, at.posZ);
        // Aura nodes and nitor of Thaumcraft say that they are leaves.
        return (block.getMaterial() == Material.leaves || block instanceof IShearable)
            && block.isLeaves(this.world, at.posX, at.posY, at.posZ)
            && !isPlaced(block, this.world.getBlockMetadata(at.posX, at.posY, at.posZ));
    }

    /** Some mods have more than four kinds of leaves in one block, and the bit is a part of the kind there. */
    static boolean isPlaced(Block leaves, int meta) {
        return (meta & PLACED_LEAVES) != 0 && leaves.damageDropped(meta) == leaves.damageDropped(meta & ~PLACED_LEAVES);
    }

    /** Leaves belong to the tree with the nearest log. */
    private void findLeaves() {
        Set<ChunkCoordinates> others = new HashSet<>();
        Map<ChunkCoordinates, Integer> own = this.spread(this.logs, null, others);
        Map<ChunkCoordinates, Integer> foreign = this.spread(others, own.keySet(), null);
        for (Map.Entry<ChunkCoordinates, Integer> leaf : own.entrySet()) {
            if (leaf.getValue() <= foreign.getOrDefault(leaf.getKey(), LEAF_DISTANCE)) this.leaves.add(leaf.getKey());
        }
    }

    /**
     * The leaves that can be reached from these logs and their distances.
     *
     * @param among  the only leaves that matter, or null for all
     * @param others gets the logs of other trees beside the leaves
     */
    private Map<ChunkCoordinates, Integer> spread(Iterable<ChunkCoordinates> from, Set<ChunkCoordinates> among,
        Set<ChunkCoordinates> others) {
        Map<ChunkCoordinates, Integer> distances = new HashMap<>();
        Set<ChunkCoordinates> trunk = new HashSet<>(this.logs);
        List<ChunkCoordinates> border = new ArrayList<>();
        for (ChunkCoordinates log : from) border.add(log);
        for (int distance = 1; distance <= LEAF_DISTANCE && !border.isEmpty(); distance++) {
            List<ChunkCoordinates> next = new ArrayList<>();
            for (ChunkCoordinates at : border) for (ChunkCoordinates beside : around(at)) {
                if (distances.containsKey(beside)) continue;
                if (among == null ? this.isLeaf(beside) : among.contains(beside)) {
                    distances.put(beside, distance);
                    next.add(beside);
                } else if (others != null && distance > 1
                    && !trunk.contains(beside)
                    && this.world.blockExists(beside.posX, beside.posY, beside.posZ)
                    && this.world.getBlock(beside.posX, beside.posY, beside.posZ)
                        .canSustainLeaves(this.world, beside.posX, beside.posY, beside.posZ))
                    others.add(beside);
            }
            border = next;
        }
        return distances;
    }

    int countChops() {
        int chops = 0;
        for (ChunkCoordinates log : this.logs) {
            TileEntityChoppedLog tile = BlockChoppedLog.getTile(this.world, log.posX, log.posY, log.posZ);
            if (tile != null) chops += tile.getChops();
        }
        return chops;
    }

    /** The logarithmic rule of TreeChop, so that giants are work but not without end. */
    static int getRequiredChops(int logs, int growth) {
        int chops = (int) (1 + growth * Math.log(1 + (logs - 1) / (double) growth));
        return Math.min(chops, logs * TileEntityChoppedLog.MAX_CHOPS);
    }

    static int getWood(int logs, int percent) {
        return Math.max(1, Math.round(logs * percent / 100.0F));
    }
}
