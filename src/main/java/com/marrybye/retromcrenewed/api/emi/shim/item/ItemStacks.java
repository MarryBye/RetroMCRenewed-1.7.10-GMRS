package com.marrybye.retromcrenewed.api.emi.shim.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class ItemStacks {

    public static final ItemStack EMPTY = null;

    public static boolean isEmpty(ItemStack stack) {
        return stack == null || stack.stackSize == 0 || stack.getItem() == null || stack.getItem().delegate == null;
    }

    public static boolean isEmpty(Item item) {
        return item == null || item.delegate == null;
    }

    /** Every kind of an item that a recipe takes with any damage, otherwise only the stack itself. */
    @SuppressWarnings("unchecked")
    public static List<ItemStack> expand(ItemStack stack) {
        if (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE) {
            return Collections.singletonList(stack);
        }
        List<ItemStack> found = new ArrayList<>();
        try {
            stack.getItem()
                .getSubItems(stack.getItem(), CreativeTabs.tabAllSearch, found);
        } catch (RuntimeException e) {
            // Broken in the creative inventory as well.
            found.clear();
        }
        found.removeIf(ItemStacks::isEmpty);
        if (found.isEmpty()) {
            found.add(new ItemStack(stack.getItem()));
        }
        return found;
    }
}
