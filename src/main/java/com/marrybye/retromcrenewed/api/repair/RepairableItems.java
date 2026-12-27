package com.marrybye.retromcrenewed.api.repair;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.item.Item;

/**
 * Items whose repair kit cannot be told from their material, harvest level or durability. Everything else that wears
 * off is found by itself, unless {@link Item#isRepairable()} is false.
 */
public final class RepairableItems {

    private static final Map<Item, RepairLevel> LEVELS = new IdentityHashMap<>();

    private RepairableItems() {}

    /**
     * Only while the game starts, on both sides.
     *
     * @param level the least kit that repairs the item, or null if none does
     */
    public static void set(Item item, RepairLevel level) {
        LEVELS.put(item, level);
    }

    public static boolean isSet(Item item) {
        return LEVELS.containsKey(item);
    }

    /** Null if no kit repairs it, or if nothing was set. */
    public static RepairLevel get(Item item) {
        return LEVELS.get(item);
    }
}
