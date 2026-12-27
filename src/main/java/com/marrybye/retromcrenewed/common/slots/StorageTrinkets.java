package com.marrybye.retromcrenewed.common.slots;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** All kinds of storages that can be worn, in the order of their tabs. */
public final class StorageTrinkets {

    private static final List<StorageSpec> ALL = new ArrayList<>();

    private StorageTrinkets() {}

    /** While the game starts. */
    public static void register(StorageSpec spec) {
        ALL.add(spec);
    }

    public static List<StorageSpec> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static StorageSpec find(ItemStack holder) {
        for (StorageSpec spec : ALL) if (spec.matches(holder)) return spec;
        return null;
    }

    /**
     * The slots with storages that accept these items, the best first: those that are made for them, then those that
     * have the same already, then the others.
     */
    static List<Slot> rank(List<Slot> holders, ItemStack stack) {
        List<Slot> ranked = new ArrayList<>();
        for (Slot slot : holders) {
            if (((IItemWithSlots) slot.getStack()
                .getItem()).accepts(stack)) ranked.add(slot);
        }
        ranked.sort(
            Comparator.comparingInt((Slot slot) -> getRank(slot.getStack(), stack))
                .reversed());
        return ranked;
    }

    private static int getRank(ItemStack holder, ItemStack stack) {
        StorageSpec spec = find(holder);
        int priority = spec == null ? 0 : spec.getPriority();
        if (spec != null && spec.isFavourite(stack)) return 2000 + priority;
        return hasRoom(holder, stack, true) ? 1000 + priority : priority;
    }

    public static boolean hasRoom(ItemStack holder, ItemStack stack) {
        return hasRoom(holder, stack, false);
    }

    /** @param isBesideSame whether only places count that have the same already */
    private static boolean hasRoom(ItemStack holder, ItemStack stack, boolean isBesideSame) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        if (!item.accepts(stack)) return false;
        List<ItemStack> contents = item.getContents(holder);
        for (int place = 0; place < contents.size(); place++) {
            ItemStack inside = contents.get(place);
            if (inside == null ? isBesideSame : !SlotKinds.isSame(inside, stack)) continue;
            if (item.getRoom(holder, place, stack) > 0) return true;
        }
        return false;
    }
}
