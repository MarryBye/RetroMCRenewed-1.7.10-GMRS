package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.slots.SlotKinds;

/**
 * Lights the tab of a page of slots for a moment when something came into the page while it was closed. It only
 * compares
 * what is in the page, so it does not matter which page it is and how the items got there.
 */
final class PageLight {

    static final int TIME = 500;

    private List<ItemStack> known;
    private long litUntil;

    /** Before each frame. */
    void update(List<ItemStack> contents, boolean isOpen, long now) {
        if (this.known != null && !isOpen && hasMore(this.known, contents)) this.litUntil = now + TIME;
        if (this.known == null || !isEqual(this.known, contents)) this.known = copy(contents);
        if (isOpen) this.litUntil = 0;
    }

    boolean isLit(long now) {
        return now < this.litUntil;
    }

    /** Whether there is more of anything. Items that only changed their places are no news. */
    static boolean hasMore(List<ItemStack> before, List<ItemStack> after) {
        if (isEqual(before, after)) return false;
        for (ItemStack stack : after) if (stack != null && count(after, stack) > count(before, stack)) return true;
        return false;
    }

    private static int count(List<ItemStack> stacks, ItemStack kind) {
        int count = 0;
        for (ItemStack stack : stacks) if (stack != null && SlotKinds.isSame(stack, kind)) count += stack.stackSize;
        return count;
    }

    private static boolean isEqual(List<ItemStack> first, List<ItemStack> second) {
        if (first.size() != second.size()) return false;
        for (int i = 0; i < first.size(); i++)
            if (!ItemStack.areItemStacksEqual(first.get(i), second.get(i))) return false;
        return true;
    }

    /** The game changes the sizes of its stacks. */
    private static List<ItemStack> copy(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) copies.add(stack == null ? null : stack.copy());
        return copies;
    }
}
