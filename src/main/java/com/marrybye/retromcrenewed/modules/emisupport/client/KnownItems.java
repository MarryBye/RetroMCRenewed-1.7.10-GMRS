package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Everything in the creative inventory, to find out what our stations take. Collected anew for every reload. */
final class KnownItems {

    private static List<ItemStack> all;

    private KnownItems() {}

    static void forget() {
        all = null;
    }

    static List<ItemStack> all() {
        if (all != null) return all;
        List<ItemStack> found = new ArrayList<>();
        for (Object name : Item.itemRegistry.getKeys()) {
            Item item = (Item) Item.itemRegistry.getObject(name);
            if (item == null) continue;
            for (CreativeTabs tab : item.getCreativeTabs()) {
                if (tab == null) continue;
                List<ItemStack> stacks = new ArrayList<>();
                try {
                    item.getSubItems(item, tab, stacks);
                } catch (RuntimeException e) {
                    // An item of another mod that is broken in the creative inventory as well.
                    continue;
                }
                stacks.removeIf(stack -> stack == null || stack.getItem() == null);
                found.addAll(stacks);
            }
        }
        return all = found;
    }

    static List<ItemStack> find(Predicate<ItemStack> condition) {
        return all().stream()
            .filter(condition)
            .collect(Collectors.toList());
    }
}
