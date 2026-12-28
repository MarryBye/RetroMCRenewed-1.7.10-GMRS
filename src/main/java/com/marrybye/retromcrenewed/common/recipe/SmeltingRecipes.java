package com.marrybye.retromcrenewed.common.recipe;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

/** The recipes of the furnace. Several mods often add the same one, and 1.7.10 keeps all of them. */
public final class SmeltingRecipes {

    private SmeltingRecipes() {}

    /** Every recipe once, by what is smelted. */
    @SuppressWarnings("unchecked")
    public static Map<ItemStack, ItemStack> getAll() {
        return withoutCopies(
            FurnaceRecipes.smelting()
                .getSmeltingList());
    }

    static Map<ItemStack, ItemStack> withoutCopies(Map<ItemStack, ItemStack> recipes) {
        Map<ItemStack, ItemStack> all = new LinkedHashMap<>();
        Set<String> seen = new HashSet<>();
        recipes.forEach((input, result) -> {
            if (input == null || result == null || input.getItem() == null || result.getItem() == null) return;
            if (seen.add(describe(input) + ">" + describe(result) + "*" + result.stackSize)) all.put(input, result);
        });
        return all;
    }

    private static String describe(ItemStack stack) {
        return Item.getIdFromItem(stack.getItem()) + ":" + stack.getItemDamage() + stack.getTagCompound();
    }
}
