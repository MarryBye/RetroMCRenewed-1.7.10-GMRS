package com.marrybye.retromcrenewed.migrator;

import java.io.IOException;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.marrybye.retromcrenewed.migrator.Nbt.Compound;
import com.marrybye.retromcrenewed.migrator.Table.BlockTarget;
import com.marrybye.retromcrenewed.migrator.Table.ItemTarget;

/** The numbers of blocks and items in one world, before and after. Forge saves them in level.dat. */
final class Ids {

    private static final char BLOCK = '\u0001';
    private static final char ITEM = '\u0002';
    private static final int FIRST_FREE = 176;
    private static final int BLOCK_LIMIT = 4096;
    private static final int ITEM_LIMIT = 32000;

    static final class Change<T> {

        final int id;
        /** Null if only the number changes. */
        final T target;

        private Change(int id, T target) {
            this.id = id;
            this.target = target;
        }
    }

    final Map<Integer, Change<BlockTarget>> blocks = new HashMap<>();
    final Map<Integer, Change<ItemTarget>> items = new HashMap<>();
    int renamed;

    private final Table table;
    private final Map<String, Integer> ids = new LinkedHashMap<>();
    /** Names of merged blocks that the mod has already taken out of level.dat. */
    private final Compound pendingBlocks;
    private final Compound pendingItems;
    private final BitSet used = new BitSet();
    private final BitSet freed = new BitSet();

    /** @param pending the data of retromcrenewed_ids.dat, if the world has been opened with the mod already */
    Ids(Table table, Compound level, Compound pending) throws IOException {
        this.table = table;
        Compound forge = level.getCompound("FML");
        if (!forge.containsKey("ItemData")) throw new IOException(
            "level.dat has no names of blocks, so this is no world of Minecraft 1.7.10 with Forge");
        for (Object entry : forge.getList("ItemData")) {
            Compound pair = (Compound) entry;
            this.ids.put((String) pair.get("K"), pair.getInt("V"));
        }
        this.pendingBlocks = pending.getCompound("Blocks");
        this.pendingItems = pending.getCompound("Items");
        this.ids.values()
            .forEach(this.used::set);
        for (int id : getBlocked(forge)) this.used.set(id);
        this.convert();
    }

    private static int[] getBlocked(Compound forge) {
        Object blocked = forge.get("BlockedItemIds");
        return blocked instanceof int[] ? (int[]) blocked : new int[0];
    }

    boolean isChanged() {
        return this.renamed > 0 || !this.blocks.isEmpty() || !this.items.isEmpty() || !this.freed.isEmpty();
    }

    private void convert() throws IOException {
        for (String key : this.ids.keySet()
            .toArray(new String[0])) {
            String name = this.getOwnName(key.substring(1));
            if (name == null) continue;
            int id = this.ids.get(key);
            boolean isBlock = key.charAt(0) == BLOCK;
            if (this.convertMerged(isBlock, name, id)) {
                this.ids.remove(key);
                continue;
            }
            String now = key.charAt(0) + this.table.mod + ":" + name;
            // Ores depend on the other mods of the pack. Anything else that is gone stays as it is, and the game drops
            // it.
            boolean isKnown = name.startsWith("ore_") || this.table.known.contains(
                now.replace(BLOCK, 'b')
                    .replace(ITEM, 'i'));
            if (now.equals(key) || !isKnown) continue;
            this.ids.remove(key);
            this.renamed++;
            Integer there = this.ids.putIfAbsent(now, id);
            if (there == null) continue;
            this.freed.set(id);
            if (isBlock) this.blocks.put(id, new Change<>(there, null));
            else this.items.put(id, new Change<>(there, null));
        }
        for (Map.Entry<String, Object> entry : this.pendingBlocks.entrySet())
            this.convertMerged(true, entry.getKey(), (Integer) entry.getValue());
        for (Map.Entry<String, Object> entry : this.pendingItems.entrySet())
            this.convertMerged(false, entry.getKey(), (Integer) entry.getValue());
    }

    /** The name without the mod, or null if the content belongs to somebody else. */
    private String getOwnName(String name) {
        if (this.table.renamed.containsKey(name)) return this.table.renamed.get(name);
        int colon = name.indexOf(':');
        if (colon < 0) return null;
        String mod = name.substring(0, colon);
        return mod.equals(this.table.mod) || this.table.mods.contains(mod) ? name.substring(colon + 1) : null;
    }

    private boolean convertMerged(boolean isBlock, String name, int id) throws IOException {
        if (isBlock) {
            BlockTarget target = this.table.blocks.get(name);
            if (target == null) return false;
            this.blocks.put(id, new Change<>(this.getBlock(target.name, target.hasItem), target));
        } else {
            ItemTarget target = this.table.items.get(name);
            if (target == null) return false;
            this.items.put(
                id,
                new Change<>(
                    target.ofBlock ? this.getBlock(target.name, true)
                        : this.getId(ITEM + target.name, 4096, ITEM_LIMIT),
                    target));
        }
        this.freed.set(id);
        return true;
    }

    private int getBlock(String name, boolean hasItem) throws IOException {
        int id = this.getId(BLOCK + name, FIRST_FREE, BLOCK_LIMIT);
        if (hasItem) this.ids.putIfAbsent(ITEM + name, id);
        return id;
    }

    /** The id of a name, which gets one if the world does not know it yet. */
    private int getId(String key, int first, int limit) throws IOException {
        Integer known = this.ids.get(key);
        if (known != null) return known;
        int id = this.used.nextClearBit(first);
        if (id >= limit) throw new IOException("The world has no free id for " + key.substring(1));
        this.used.set(id);
        this.ids.put(key, id);
        return id;
    }

    void write(Compound level) {
        Compound forge = level.getCompound("FML");
        Nbt.List list = new Nbt.List(10);
        this.ids.forEach((key, id) -> {
            Compound pair = new Compound();
            pair.put("K", key);
            pair.put("V", id);
            list.append(pair);
        });
        forge.put("ItemData", list);
        BitSet taken = new BitSet();
        this.ids.values()
            .forEach(taken::set);
        forge.put(
            "BlockedItemIds",
            Arrays.stream(getBlocked(forge))
                .filter(id -> !this.freed.get(id) || taken.get(id))
                .toArray());
    }
}
