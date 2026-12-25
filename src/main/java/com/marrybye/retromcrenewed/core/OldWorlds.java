package com.marrybye.retromcrenewed.core;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.chunk.NibbleArray;

import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks.Target;

/**
 * Replaces blocks and items whose ids were merged while a world from before that is read. {@link WorldIds} remembers
 * which
 * ids of the world these are.
 */
public final class OldWorlds {

    private static final int COMPOUND = 10;

    /** By the ids of the loaded world. Null in worlds without old blocks, which is nearly every one. */
    private static volatile Map<Integer, Target> blocks;
    private static volatile Map<Integer, Target> items;

    private OldWorlds() {}

    static void setIds(Map<Integer, String> blockNames, Map<Integer, String> itemNames) {
        Map<Integer, Target> foundBlocks = new HashMap<>();
        blockNames.forEach((id, name) -> {
            Target target = MergedBlocks.findBlock(name);
            if (target != null) foundBlocks.put(id, target);
        });
        Map<Integer, Target> foundItems = new HashMap<>();
        itemNames.forEach((id, name) -> {
            Target target = MergedBlocks.findItem(name);
            if (target != null) foundItems.put(id, target);
        });
        blocks = foundBlocks.isEmpty() ? null : foundBlocks;
        items = foundItems.isEmpty() ? null : foundItems;
    }

    /** Changes the saved form of an item stack. */
    public static NBTTagCompound convertStack(NBTTagCompound stack) {
        Map<Integer, Target> table = items;
        if (table == null) return stack;
        Target target = table.get((int) stack.getShort("id"));
        if (target == null) return stack;
        NBTTagCompound converted = (NBTTagCompound) stack.copy();
        converted.setShort("id", (short) Item.getIdFromItem(target.item));
        converted.setShort("Damage", (short) target.getDamage(stack.getShort("Damage")));
        return converted;
    }

    /** Changes the saved form of a chunk in place. */
    public static void convertChunk(NBTTagCompound level) {
        Map<Integer, Target> table = blocks;
        if (table == null) return;
        NBTTagList sections = level.getTagList("Sections", COMPOUND);
        Map<Long, NBTTagCompound> tiles = null;
        for (int i = 0; i < sections.tagCount(); i++) {
            NBTTagCompound section = sections.getCompoundTagAt(i);
            byte[] low = section.getByteArray("Blocks");
            NibbleArray high = section.hasKey("Add") ? new NibbleArray(section.getByteArray("Add"), 4) : null;
            NibbleArray metas = new NibbleArray(section.getByteArray("Data"), 4);
            for (int index = 0; index < low.length; index++) {
                int x = index & 15;
                int y = index >> 8;
                int z = index >> 4 & 15;
                int id = low[index] & 255 | (high == null ? 0 : high.get(x, y, z) << 8);
                Target target = id == 0 ? null : table.get(id);
                if (target == null) continue;
                int meta = metas.get(x, y, z);
                int newId = Block.getIdFromBlock(target.block);
                low[index] = (byte) newId;
                if (high == null && newId > 255) {
                    high = new NibbleArray(low.length, 4);
                    section.setByteArray("Add", high.data);
                }
                if (high != null) high.set(x, y, z, newId >> 8);
                metas.set(x, y, z, target.getMeta(meta));
                if (target.getTile() == null) continue;
                if (tiles == null) tiles = getTiles(level);
                int blockX = (level.getInteger("xPos") << 4) + x;
                int blockY = (section.getByte("Y") << 4) + y;
                int blockZ = (level.getInteger("zPos") << 4) + z;
                target.write(getTile(level, tiles, blockX, blockY, blockZ, target.getTile()), meta);
            }
        }
    }

    private static Map<Long, NBTTagCompound> getTiles(NBTTagCompound level) {
        Map<Long, NBTTagCompound> tiles = new HashMap<>();
        NBTTagList list = level.getTagList("TileEntities", COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tile = list.getCompoundTagAt(i);
            tiles.put(key(tile.getInteger("x"), tile.getInteger("y"), tile.getInteger("z")), tile);
        }
        // The chunk may have had none.
        level.setTag("TileEntities", list);
        return tiles;
    }

    private static long key(int x, int y, int z) {
        return (x & 15L) << 12 | (z & 15L) << 8 | y;
    }

    /** Signs and shulker boxes have a tile entity already. */
    private static NBTTagCompound getTile(NBTTagCompound level, Map<Long, NBTTagCompound> tiles, int x, int y, int z,
        String id) {
        NBTTagCompound tile = tiles.get(key(x, y, z));
        if (tile == null) {
            tile = new NBTTagCompound();
            tile.setString("id", id);
            tile.setInteger("x", x);
            tile.setInteger("y", y);
            tile.setInteger("z", z);
            level.getTagList("TileEntities", COMPOUND)
                .appendTag(tile);
        }
        return tile;
    }
}
