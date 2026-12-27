package com.marrybye.retromcrenewed.common.slots;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;

/**
 * Central registry of all storage trinket types registered in the game. Mirrors the Baubles/trinket slot discovery
 * model: every registered {@link StorageSpec} automatically gets an icon button in {@code GuiInventory} (dimmed until
 * worn, active when equipped) and automatic pickup routing according to its spec.
 */
public final class StorageTrinkets {

    private static final Map<String, StorageSpec> REGISTRY = new LinkedHashMap<>();

    private StorageTrinkets() {}

    public static synchronized void register(StorageSpec spec) {
        if (spec == null || spec.id() == null
            || spec.id()
                .isEmpty())
            return;
        REGISTRY.put(spec.id(), spec);
    }

    public static synchronized void unregister(String id) {
        REGISTRY.remove(id);
    }

    public static synchronized void clear() {
        REGISTRY.clear();
    }

    public static synchronized List<StorageSpec> all() {
        return Collections.unmodifiableList(new ArrayList<>(REGISTRY.values()));
    }

    public static synchronized StorageSpec findFor(ItemStack stack) {
        if (stack == null) return null;
        for (StorageSpec spec : REGISTRY.values()) {
            if (spec.matches(stack)) return spec;
        }
        return null;
    }

    /**
     * Ranks worn storage holders for Smart Stow of {@code candidate} in priority order:
     * <ol>
     * <li>Specialized storages whose {@code specificFilter} matches {@code candidate} (by {@code stowPriority}
     * desc)</li>
     * <li>Storages that already contain a matching non-full stack (by {@code stowPriority} desc)</li>
     * <li>General storages accepting {@code candidate} (by {@code stowPriority} desc)</li>
     * </ol>
     * Returns indices into {@code holders} that accept {@code candidate}.
     */
    public static List<Integer> rankDestinations(List<ItemStack> holders, ItemStack candidate) {
        List<Integer> indices = new ArrayList<>();
        if (holders == null || candidate == null || candidate.stackSize <= 0) return indices;
        int[] tiers = new int[holders.size()];
        int[] priorities = new int[holders.size()];
        for (int i = 0; i < holders.size(); i++) {
            ItemStack holder = holders.get(i);
            if (holder == null || !(holder.getItem() instanceof IItemWithSlots item)) continue;
            if (!item.accepts(candidate)) continue;
            StorageSpec spec = findFor(holder);
            int prio = spec != null ? spec.stowPriority() : 0;
            int tier = 1;
            if (spec != null && spec.isSpecificFor(candidate)) {
                tier = 3;
            } else if (hasPartialMatch(holder, item, candidate)) {
                tier = 2;
            }
            tiers[i] = tier;
            priorities[i] = prio;
            indices.add(i);
        }
        indices.sort((a, b) -> {
            if (tiers[b] != tiers[a]) return Integer.compare(tiers[b], tiers[a]);
            if (priorities[b] != priorities[a]) return Integer.compare(priorities[b], priorities[a]);
            return Integer.compare(a, b);
        });
        return indices;
    }

    /** Returns the index of the first worn holder that accepts {@code candidate} and currently has room, or -1. */
    public static int firstAvailableDestination(List<ItemStack> holders, ItemStack candidate) {
        for (int idx : rankDestinations(holders, candidate)) {
            if (hasRoom(holders.get(idx), candidate)) return idx;
        }
        return -1;
    }

    /** True if {@code holder} accepts {@code candidate} and has room for at least 1 item of it. */
    public static boolean hasRoom(ItemStack holder, ItemStack candidate) {
        if (holder == null || candidate == null || !(holder.getItem() instanceof IItemWithSlots item)) return false;
        if (!item.accepts(candidate)) return false;
        List<ItemStack> contents = item.getContents(holder);
        for (int place = 0; place < contents.size(); place++) {
            ItemStack inside = contents.get(place);
            if (inside == null
                || (inside.isItemEqual(candidate) && ItemStack.areItemStackTagsEqual(inside, candidate))) {
                if (item.getRoom(holder, place, candidate) > 0) return true;
            }
        }
        return false;
    }

    private static boolean hasPartialMatch(ItemStack holder, IItemWithSlots item, ItemStack candidate) {
        List<ItemStack> contents = item.getContents(holder);
        for (int place = 0; place < contents.size(); place++) {
            ItemStack inside = contents.get(place);
            if (inside != null && inside.isItemEqual(candidate)
                && ItemStack.areItemStackTagsEqual(inside, candidate)
                && item.getRoom(holder, place, candidate) > 0) {
                return true;
            }
        }
        return false;
    }
}
