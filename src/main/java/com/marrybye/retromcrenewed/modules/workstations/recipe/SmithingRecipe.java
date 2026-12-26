package com.marrybye.retromcrenewed.modules.workstations.recipe;

import net.minecraft.item.ItemStack;

/** One kind of work of the smithing table: a template, an item and something that is added to it. */
public interface SmithingRecipe {

    boolean isTemplate(ItemStack stack);

    boolean isBase(ItemStack stack);

    boolean isAddition(ItemStack stack);

    /** Null if nothing comes of it. All three items fit. */
    ItemStack craft(ItemStack template, ItemStack base, ItemStack addition);

    /** Whether it changes so many items that recipe viewers show all of them on one page. */
    default boolean fitsManyItems() {
        return false;
    }
}
