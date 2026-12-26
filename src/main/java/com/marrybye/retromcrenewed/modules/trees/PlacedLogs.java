package com.marrybye.retromcrenewed.modules.trees;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.item.ItemBlock;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkDataEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Remembers the logs that players have placed. They are houses and never belong to a tree. */
public class PlacedLogs {

    private static final String TAG = "retromcrenewed:placed_logs";
    /** So far from its sapling a tree has its logs. */
    private static final int TREE_RADIUS = 8;
    private static final int TREE_HEIGHT = 40;

    private static final Map<Chunk, Set<Integer>> PLACED = Collections.synchronizedMap(new WeakHashMap<>());

    private static int pack(int x, int y, int z) {
        return y << 8 | (z & 15) << 4 | x & 15;
    }

    public static boolean contains(World world, int x, int y, int z) {
        Set<Integer> placed = PLACED.get(world.getChunkFromBlockCoords(x, z));
        return placed != null && placed.contains(pack(x, y, z));
    }

    private static void set(World world, int x, int y, int z, boolean isPlaced) {
        Chunk chunk = world.getChunkFromBlockCoords(x, z);
        Set<Integer> placed = PLACED.get(chunk);
        if (placed == null) {
            if (!isPlaced) return;
            placed = new HashSet<>();
            PLACED.put(chunk, placed);
        }
        if (isPlaced ? placed.add(pack(x, y, z)) : placed.remove(pack(x, y, z))) chunk.setChunkModified();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlace(BlockEvent.PlaceEvent event) {
        World world = event.world;
        if (world.isRemote) return;
        if (isGrowth(event)) return;
        List<BlockSnapshot> changed = event instanceof BlockEvent.MultiPlaceEvent several
            ? several.getReplacedBlockSnapshots()
            : Collections.singletonList(event.blockSnapshot);
        for (BlockSnapshot at : changed) set(
            world,
            at.x,
            at.y,
            at.z,
            world.getBlock(at.x, at.y, at.z)
                .isWood(world, at.x, at.y, at.z));
        Block block = event.placedBlock;
        if (isSapling(block)) this.forgetMissing(world, event.x, event.y, event.z);
    }

    /** Bone meal makes Forge ask whether the player may place a whole tree. */
    private static boolean isGrowth(BlockEvent.PlaceEvent event) {
        if (!(event instanceof BlockEvent.MultiPlaceEvent several) || event.itemInHand == null
            || event.itemInHand.getItem() instanceof ItemBlock) return false;
        for (BlockSnapshot before : several.getReplacedBlockSnapshots())
            if (isSapling(before.getReplacedBlock())) return true;
        return false;
    }

    private static boolean isSapling(Block block) {
        return block instanceof IGrowable && !block.isNormalCube()
            && !block.getMaterial()
                .isReplaceable();
    }

    /** Where a house was blown up or burned down, the tree of a new sapling can grow. */
    private void forgetMissing(World world, int x, int y, int z) {
        if (!world.checkChunksExist(x - TREE_RADIUS, y, z - TREE_RADIUS, x + TREE_RADIUS, y, z + TREE_RADIUS)) return;
        for (int px = x - TREE_RADIUS; px <= x + TREE_RADIUS; px++)
            for (int pz = z - TREE_RADIUS; pz <= z + TREE_RADIUS; pz++) {
                if (!PLACED.containsKey(world.getChunkFromBlockCoords(px, pz))) continue;
                for (int py = y; py < Math.min(world.getHeight(), y + TREE_HEIGHT); py++)
                    if (contains(world, px, py, pz) && !world.getBlock(px, py, pz)
                        .isWood(world, px, py, pz)) set(world, px, py, pz, false);
            }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!event.world.isRemote) set(event.world, event.x, event.y, event.z, false);
    }

    @SubscribeEvent
    public void onLoad(ChunkDataEvent.Load event) {
        int[] saved = event.getData()
            .getCompoundTag("Level")
            .getIntArray(TAG);
        if (saved.length == 0) return;
        Set<Integer> placed = new HashSet<>();
        for (int position : saved) placed.add(position);
        PLACED.put(event.getChunk(), placed);
    }

    @SubscribeEvent
    public void onSave(ChunkDataEvent.Save event) {
        Set<Integer> placed = PLACED.get(event.getChunk());
        NBTTagCompound level = event.getData()
            .getCompoundTag("Level");
        if (placed == null || placed.isEmpty()) return;
        level.setIntArray(
            TAG,
            placed.stream()
                .mapToInt(Integer::intValue)
                .toArray());
    }
}
