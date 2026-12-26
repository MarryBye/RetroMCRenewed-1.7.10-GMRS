package com.marrybye.retromcrenewed.common.block;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * The last tile entities that were removed with their blocks. Drops are often asked for when the block is already gone,
 * and what they are is in the tile entity.
 */
public final class BrokenTiles {

    private static final int REMEMBERED = 64;
    private static final Deque<TileEntity> TILES = new ArrayDeque<>();

    private BrokenTiles() {}

    /** Called from {@code breakBlock}, while the tile entity still exists. */
    public static void remember(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (world.isRemote || tile == null) return;
        if (TILES.size() >= REMEMBERED) TILES.removeFirst();
        TILES.addLast(tile);
    }

    /** The tile entity that is or was there, or null. */
    public static TileEntity find(World world, int x, int y, int z) {
        TileEntity there = world.getTileEntity(x, y, z);
        if (there != null) return there;
        for (var it = TILES.descendingIterator(); it.hasNext();) {
            TileEntity tile = it.next();
            if (tile.getWorldObj() == world && tile.xCoord == x && tile.yCoord == y && tile.zCoord == z) return tile;
        }
        return null;
    }
}
