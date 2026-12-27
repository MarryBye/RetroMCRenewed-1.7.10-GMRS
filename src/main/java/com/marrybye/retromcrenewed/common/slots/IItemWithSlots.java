package com.marrybye.retromcrenewed.common.slots;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.item.IStorageItem;

/**
 * An item that holds others. Its slots open beside it while the mouse is over it, in every screen; see
 * {@link HeldSlots} for what clicks do.
 */
public interface IItemWithSlots extends IStorageItem {

    /** What is in each slot, null for an empty one. There may be more or fewer slots after a change. */
    List<ItemStack> getContents(ItemStack holder);

    void setContents(ItemStack holder, List<ItemStack> contents);

    boolean accepts(ItemStack stack);

    /** How many more of these the slot can take, which is empty or has the same. */
    int getRoom(ItemStack holder, int slot, ItemStack stack);

    /** How many slots are beside each other. */
    default int getColumns(ItemStack holder) {
        return 4;
    }

    /** What an empty slot shows, or null. */
    ItemStack getExample();

    /** What this slot is kept for although it is empty, or null. Nothing else gets in then. */
    default ItemStack getKept(ItemStack holder, int slot) {
        return null;
    }

    /** The slot is there for anything again. */
    default void forget(ItemStack holder, int slot) {}
}
