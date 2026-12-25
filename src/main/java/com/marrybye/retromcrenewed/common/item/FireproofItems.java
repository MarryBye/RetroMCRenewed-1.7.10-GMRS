package com.marrybye.retromcrenewed.common.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Items that neither fire nor lava destroys when they lie on the ground, and that float in lava. */
public final class FireproofItems {

    private static final Set<Item> ITEMS = new HashSet<>();
    private static final List<Predicate<ItemStack>> VARIANTS = new ArrayList<>();

    private FireproofItems() {}

    public static void add(Item... items) {
        Collections.addAll(ITEMS, items);
    }

    /** For some of the variants of an item. */
    public static void add(Predicate<ItemStack> variants) {
        VARIANTS.add(variants);
    }

    public static boolean contains(ItemStack stack) {
        if (stack == null) return false;
        if (ITEMS.contains(stack.getItem())) return true;
        for (Predicate<ItemStack> variants : VARIANTS) if (variants.test(stack)) return true;
        return false;
    }
}
