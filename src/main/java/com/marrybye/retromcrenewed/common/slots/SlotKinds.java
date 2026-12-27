package com.marrybye.retromcrenewed.common.slots;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Tells slots with items from those that only show some: filters, patterns, the contents of a network. */
public final class SlotKinds {

    /** What other mods call the slots that take no items although they say so. */
    private static final String[] FAKE = { "ghost", "phantom", "fake", "hologram" };

    private static final Map<Class<?>, Boolean> KINDS = new HashMap<>();

    private SlotKinds() {}

    public static boolean isReal(Slot slot, EntityPlayer player) {
        return !isFake(slot) && (!slot.getHasStack() || slot.canTakeStack(player));
    }

    /** The client and an integrated server ask at the same time. */
    static synchronized boolean isFake(Slot slot) {
        return KINDS.computeIfAbsent(slot.getClass(), SlotKinds::isFake);
    }

    /** Results of recipes, furnaces and trades: what is there cannot be put back. */
    public static boolean isResult(Slot slot) {
        return slot.getHasStack() && !slot.isItemValid(slot.getStack());
    }

    /** Whether two stacks can be put together. */
    public static boolean isSame(ItemStack first, ItemStack second) {
        return first.isItemEqual(second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    static boolean isFake(Class<?> kind) {
        for (Class<?> type = kind; type != null && type != Slot.class; type = type.getSuperclass()) {
            String name = type.getSimpleName()
                .toLowerCase(Locale.ROOT);
            for (String word : FAKE) if (name.contains(word)) return true;
        }
        return false;
    }
}
