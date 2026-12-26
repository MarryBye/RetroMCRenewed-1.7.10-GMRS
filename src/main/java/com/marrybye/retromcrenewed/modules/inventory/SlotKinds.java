package com.marrybye.retromcrenewed.modules.inventory;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;

/** Tells slots with items from those that only show some: filters, patterns, the contents of a network. */
public final class SlotKinds {

    /** What other mods call the slots that take no items although they say so. */
    private static final String[] FAKE = { "ghost", "phantom", "fake", "hologram" };

    private static final Map<Class<?>, Boolean> KINDS = new HashMap<>();

    private SlotKinds() {}

    public static boolean isReal(Slot slot, EntityPlayer player) {
        return !KINDS.computeIfAbsent(slot.getClass(), SlotKinds::isFake)
            && (!slot.getHasStack() || slot.canTakeStack(player));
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
