package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Questions to the ore dictionary. */
public final class OreNames {

    private OreNames() {}

    public static boolean is(ItemStack stack, String name) {
        if (stack == null || stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(id)
                .equals(name)) return true;
        }
        return false;
    }
}
