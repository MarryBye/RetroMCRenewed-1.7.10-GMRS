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
import com.marrybye.retromcrenewed.common.slots.SlotKinds;

/** Sorts slots by their items. */
public final class Sorting {

    private static final int HOTBAR = 9;
    private static final int MAIN = 36;
    private static final int SMALLEST = 5;
    /** Slots are 18 pixels apart; what is further away has another purpose. */
    private static final int NEAR = 24;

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
        List<Slot> alike = new ArrayList<>();
        for (Object entry : container.inventorySlots) {
            Slot other = (Slot) entry;
            if (other.inventory == slot.inventory && other.getClass() == slot.getClass()) alike.add(other);
        }
        List<Slot> group = getField(alike, slot);
        List<Integer> columns = new ArrayList<>();
        for (Slot other : group) {
            if (!SlotKinds.isReal(other, player)) return Collections.emptyList();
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

    /**
     * Machines often keep their input, output and upgrades in one inventory. Only the slots that touch each other
     * belong together.
     */
    static List<Slot> getField(List<Slot> slots, Slot start) {
        List<Slot> found = new ArrayList<>();
        List<Slot> left = new ArrayList<>(slots);
        left.remove(start);
        found.add(start);
        for (int i = 0; i < found.size(); i++) {
            Slot slot = found.get(i);
            left.removeIf(other -> {
                int x = Math.abs(other.xDisplayPosition - slot.xDisplayPosition);
                int y = Math.abs(other.yDisplayPosition - slot.yDisplayPosition);
                return (x == 0 && y < NEAR || y == 0 && x < NEAR) && found.add(other);
            });
        }
        // In the order of the container.
        List<Slot> field = new ArrayList<>(slots);
        field.retainAll(found);
        return field;
    }

    public static void sort(List<Slot> slots) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Slot slot : slots) if (slot.getHasStack()) stacks.add(
            slot.getStack()
                .copy());
        if (stacks.isEmpty()) return;
        int limit = Integer.MAX_VALUE;
        for (Slot slot : slots) limit = Math.min(limit, slot.getSlotStackLimit());
        // Something keeps more than a stack in a slot and has its own rules.
        for (ItemStack stack : stacks) if (stack.stackSize > Math.min(limit, stack.getMaxStackSize())) return;
        List<ItemStack> sorted = merge(stacks, limit);
        for (int i = 0; i < sorted.size(); i++) put(slots.get(i), sorted.get(i));
        // From the end: some inventories are lists, where everything behind an emptied slot moves up.
        for (int i = slots.size() - 1; i >= sorted.size(); i--) put(slots.get(i), null);
    }

    private static void put(Slot slot, ItemStack stack) {
        if (!ItemStack.areItemStacksEqual(slot.getStack(), stack)) slot.putStack(stack);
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
