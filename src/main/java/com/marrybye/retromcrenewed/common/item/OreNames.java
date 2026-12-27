package com.marrybye.retromcrenewed.common.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Questions to the ore dictionary. */
public final class OreNames {

    private OreNames() {}

    /** All names of the item; one for any damage has those of its first kind. */
    public static List<String> get(ItemStack stack) {
        List<String> names = new ArrayList<>();
        if (stack == null || stack.getItem() == null) return names;
        ItemStack kind = stack;
        if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE) kind = new ItemStack(stack.getItem());
        for (int id : OreDictionary.getOreIDs(kind)) names.add(OreDictionary.getOreName(id));
        return names;
    }

    public static boolean is(ItemStack stack, String name) {
        if (stack == null || stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(id)
                .equals(name)) return true;
        }
        return false;
    }
}
