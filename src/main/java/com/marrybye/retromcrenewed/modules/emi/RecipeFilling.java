package com.marrybye.retromcrenewed.modules.emi;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Moves the ingredients of a recipe into the slots of a container, on the server. The client says from which slots
 * and what, so nothing of it is trusted: only items that are really there are moved, and only from slots that a player
 * can put them back into. That leaves out the results of crafting, which would otherwise be free.
 */
public final class RecipeFilling {

    /** What happens with the result afterwards. */
    public enum Then {

        NOTHING,
        TO_MOUSE,
        TO_INVENTORY
    }

    private RecipeFilling() {}

    public static void give(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) player.dropPlayerItemWithRandomChoice(stack, false);
    }

    /** @param stacks one for each of the first slots of {@code crafting}, null leaves it empty */
    public static void fill(EntityPlayer player, int window, Then then, int[] sources, int[] crafting, int output,
        List<ItemStack> stacks) {
        Container container = player.openContainer;
        if (container == null || container.windowId != window || crafting.length < stacks.size()) return;
        List<Slot> from = new ArrayList<>();
        for (int number : sources) {
            Slot slot = find(container, number);
            if (slot == null) return;
            from.add(slot);
        }
        List<Slot> to = new ArrayList<>();
        for (int number : crafting) to.add(find(container, number));
        // What was in the slots before is used first, and the rest goes back to the player.
        List<ItemStack> before = new ArrayList<>();
        for (Slot slot : to) {
            if (slot == null || !canMove(player, slot)) continue;
            before.add(
                slot.getStack()
                    .copy());
            slot.putStack(null);
        }
        try {
            for (int i = 0; i < stacks.size(); i++) {
                ItemStack wanted = stacks.get(i);
                if (wanted == null || wanted.getItem() == null || wanted.stackSize <= 0) continue;
                ItemStack moved = wanted.copy();
                moved.stackSize = grab(player, from, before, to, wanted);
                if (moved.stackSize == 0) return;
                Slot slot = to.get(i);
                if (moved.stackSize < wanted.stackSize || slot == null
                    || slot.getHasStack()
                    || !slot.isItemValid(moved)
                    || moved.stackSize > Math.min(slot.getSlotStackLimit(), moved.getMaxStackSize())) {
                    boolean isMissing = moved.stackSize < wanted.stackSize;
                    give(player, moved);
                    if (isMissing) return;
                    continue;
                }
                slot.putStack(moved);
            }
            if (find(container, output) != null && then != Then.NOTHING)
                container.slotClick(output, 0, then == Then.TO_INVENTORY ? 1 : 0, player);
        } finally {
            for (ItemStack rest : before) give(player, rest);
            container.detectAndSendChanges();
        }
    }

    private static Slot find(Container container, int number) {
        return number < 0 || number >= container.inventorySlots.size() ? null : container.getSlot(number);
    }

    private static boolean canMove(EntityPlayer player, Slot slot) {
        return slot.getHasStack() && slot.canTakeStack(player) && slot.isItemValid(slot.getStack());
    }

    private static boolean isSame(ItemStack a, ItemStack b) {
        return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    /** @return how many were taken */
    private static int grab(EntityPlayer player, List<Slot> from, List<ItemStack> before, List<Slot> to,
        ItemStack wanted) {
        int missing = wanted.stackSize;
        for (int i = 0; i < before.size() && missing > 0; i++) {
            ItemStack stack = before.get(i);
            if (!isSame(wanted, stack)) continue;
            int taken = Math.min(missing, stack.stackSize);
            missing -= taken;
            stack.stackSize -= taken;
            if (stack.stackSize == 0) before.remove(i--);
        }
        for (Slot slot : from) {
            if (missing == 0) break;
            if (to.contains(slot) || !canMove(player, slot) || !isSame(wanted, slot.getStack())) continue;
            int taken = Math.min(missing, slot.getStack().stackSize);
            missing -= taken;
            slot.decrStackSize(taken);
            slot.onSlotChanged();
        }
        return wanted.stackSize - missing;
    }
}
