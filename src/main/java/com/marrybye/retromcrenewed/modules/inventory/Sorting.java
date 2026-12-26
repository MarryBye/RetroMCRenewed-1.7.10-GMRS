package com.marrybye.retromcrenewed.modules.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;

import com.marrybye.retromcrenewed.common.inventory.IFixedOrder;

/** Sorts slots by their items. */
public final class Sorting {

    private static final int HOTBAR = 9;
    private static final int MAIN = 36;
    private static final int SMALLEST = 5;

    /** By number, which keeps the items of a mod and most families together; full stacks first. */
    private static final Comparator<ItemStack> ORDER = Comparator
        .<ItemStack>comparingInt(stack -> Item.getIdFromItem(stack.getItem()))
        .thenComparingInt(ItemStack::getItemDamage)
        .thenComparing(
            stack -> stack.hasTagCompound() ? stack.getTagCompound()
                .toString() : "")
        .thenComparing(
            Comparator.comparingInt((ItemStack stack) -> stack.stackSize)
                .reversed());

    private Sorting() {}

    /** The hotbar and the rest of the inventory are sorted apart from each other. */
    public static void sortOwn(EntityPlayer player, int index) {
        if (index < 0 || index >= MAIN) return;
        boolean isHotbar = index < HOTBAR;
        List<Slot> slots = new ArrayList<>();
        for (int i = isHotbar ? 0 : HOTBAR; i < (isHotbar ? HOTBAR : MAIN); i++) {
            if (!isLocked(player, i)) slots.add(new Slot(player.inventory, i, 0, 0));
        }
        sort(slots);
    }

    /** The screens of bags do not let go of the bag that is open. */
    private static boolean isLocked(EntityPlayer player, int index) {
        for (Object entry : player.openContainer.inventorySlots) {
            Slot slot = (Slot) entry;
            if (slot.inventory == player.inventory && slot.getSlotIndex() == index && slot.getHasStack())
                return !slot.canTakeStack(player) || !slot.isItemValid(slot.getStack());
        }
        return false;
    }

    /**
     * The slots that are sorted together with this one, none if it is part of a machine or a recipe: in those the slots
     * take different things or are few.
     */
    public static List<Slot> getGroup(Container container, Slot slot, EntityPlayer player) {
        if (container instanceof IFixedOrder || slot.inventory instanceof InventoryCrafting)
            return Collections.emptyList();
        List<Slot> group = new ArrayList<>();
        List<Integer> columns = new ArrayList<>();
        for (Object entry : container.inventorySlots) {
            Slot other = (Slot) entry;
            if (other.inventory != slot.inventory || other.getClass() != slot.getClass()) continue;
            if (other.getHasStack() && !other.canTakeStack(player)) return Collections.emptyList();
            group.add(other);
            if (!columns.contains(other.xDisplayPosition)) columns.add(other.xDisplayPosition);
        }
        if (columns.size() < SMALLEST && !(slot.inventory instanceof TileEntityDispenser))
            return Collections.emptyList();
        for (Slot from : group) {
            if (!from.getHasStack()) continue;
            for (Slot to : group) if (!to.isItemValid(from.getStack())) return Collections.emptyList();
        }
        return group;
    }

    public static void sort(List<Slot> slots) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Slot slot : slots) if (slot.getHasStack()) stacks.add(
            slot.getStack()
                .copy());
        if (stacks.isEmpty()) return;
        int limit = slots.get(0)
            .getSlotStackLimit();
        // Something keeps more than a stack in a slot and has its own rules.
        for (ItemStack stack : stacks) if (stack.stackSize > Math.min(limit, stack.getMaxStackSize())) return;
        List<ItemStack> sorted = merge(stacks, limit);
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            ItemStack stack = i < sorted.size() ? sorted.get(i) : null;
            if (!ItemStack.areItemStacksEqual(slot.getStack(), stack)) slot.putStack(stack);
        }
    }

    static List<ItemStack> merge(List<ItemStack> stacks, int limit) {
        List<ItemStack> sorted = new ArrayList<>(stacks);
        sorted.sort(ORDER);
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack stack : sorted) {
            ItemStack last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
            if (last != null && last.isStackable()
                && last.isItemEqual(stack)
                && ItemStack.areItemStackTagsEqual(last, stack)) {
                int moved = Math.min(stack.stackSize, Math.min(limit, last.getMaxStackSize()) - last.stackSize);
                last.stackSize += moved;
                stack.stackSize -= moved;
            }
            if (stack.stackSize > 0) merged.add(stack);
        }
        return merged;
    }
}
