package com.marrybye.retromcrenewed.common.item;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Items that neither fire nor lava destroys when they lie on the ground, and that float in lava. */
public final class FireproofItems {

    private static final Set<Item> ITEMS = new HashSet<>();

    private FireproofItems() {}

    public static void add(Item... items) {
        Collections.addAll(ITEMS, items);
    }

    public static boolean contains(ItemStack stack) {
        return stack != null && ITEMS.contains(stack.getItem());
    }
}
