package com.marrybye.retromcrenewed.common.item;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.registry.GameRegistry;

/** Our things by their names of 26.4, for modules that only need one of another module and nothing else of it. */
public final class ModernItems {

    /** Items that share an id. */
    private static final Map<String, ItemStack> VARIANTS = new HashMap<>();

    private ModernItems() {}

    public static void add(String name, ItemStack stack) {
        VARIANTS.put(name, stack);
    }

    /** Null for what we do not have. Without items that share an id, see {@link #find}. */
    public static Item getItem(String name) {
        return GameRegistry.findItem(RetroMCRenewed.MODID, name);
    }

    /** Null for what we do not have. */
    public static Block getBlock(String name) {
        return GameRegistry.findBlock(RetroMCRenewed.MODID, name);
    }

    public static boolean is(ItemStack stack, String name) {
        return stack != null && stack.getItem() == getItem(name);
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
