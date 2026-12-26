package com.marrybye.retromcrenewed.common.item;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.registry.GameRegistry;

/** Our items by their names of 26.4, for loot of modules that come before the one that adds them. */
public final class ModernItems {

    /** Items that share an id. */
    private static final Map<String, ItemStack> VARIANTS = new HashMap<>();

    private ModernItems() {}

    public static void add(String name, ItemStack stack) {
        VARIANTS.put(name, stack);
    }

    /** Works after all modules have registered their items. Null for what we do not have. */
    public static ItemStack find(String name, int count) {
        ItemStack variant = VARIANTS.get(name);
        if (variant != null) {
            ItemStack stack = variant.copy();
            stack.stackSize = count;
            return stack;
        }
        Item item = GameRegistry.findItem(RetroMCRenewed.MODID, name);
        return item == null ? null : new ItemStack(item, count);
    }
}
