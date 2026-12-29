package com.marrybye.retromcrenewed.common.slots;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * The slots of a container that belong to the inventory of the player. Most of them say so themselves. Those of
 * ModularUI and other libraries lie behind a wrapper, but show the very same stacks with the same numbers.
 */
public final class PlayerSlots {

    private PlayerSlots() {}

    /** Without the armour. */
    public static Set<Slot> find(EntityPlayer player, Container container) {
        List<Slot> slots = container.inventorySlots;
        ItemStack[] main = player.inventory.mainInventory;
        Set<Slot> found = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Slot slot : slots) if (slot.inventory == player.inventory && isMain(slot.getSlotIndex())) found.add(slot);
        // A panel that only shows the hotbar does not count, the rest may be a wrapper.
        return found.isEmpty() ? findWrapped(slots, main) : found;
    }

    /** Whether the slot is one of the 27 above the hotbar. */
    public static boolean isAboveHotbar(Slot slot) {
        return slot.getSlotIndex() >= InventoryPlayer.getHotbarSize() && isMain(slot.getSlotIndex());
    }

    private static boolean isMain(int index) {
        return index >= 0 && index < 4 * InventoryPlayer.getHotbarSize();
    }

    /**
     * An empty machine looks like an empty inventory, so rows with the hotbar beside them are better, and then the last
     * ones, where nearly all containers have the player.
     */
    static Set<Slot> findWrapped(List<Slot> slots, ItemStack[] main) {
        int hotbar = InventoryPlayer.getHotbarSize();
        int rest = main.length - hotbar;
        List<Slot> best = Collections.emptyList();
        for (int start = 0; start + rest <= slots.size(); start++) {
            if (!shows(slots, start, main, hotbar, rest)) continue;
            List<Slot> found = new ArrayList<>(slots.subList(start, start + rest));
            if (shows(slots, start - hotbar, main, 0, hotbar)) found.addAll(slots.subList(start - hotbar, start));
            else if (shows(slots, start + rest, main, 0, hotbar))
                found.addAll(slots.subList(start + rest, start + rest + hotbar));
            if (found.size() >= best.size()) best = found;
        }
        Set<Slot> result = Collections.newSetFromMap(new IdentityHashMap<>());
        result.addAll(best);
        return result;
    }

    private static boolean shows(List<Slot> slots, int start, ItemStack[] main, int first, int count) {
        if (start < 0 || start + count > slots.size()) return false;
        for (int i = 0; i < count; i++) {
            Slot slot = slots.get(start + i);
            if (slot.getSlotIndex() != first + i || slot.getStack() != main[first + i]) return false;
        }
        return true;
    }
}
