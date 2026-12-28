package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import net.minecraft.item.ItemStack;

/** Finds recipes of items that are only similar to what somebody asks for. */
public interface IRecipeOutputMatcher {

    interface Provider {

        IRecipeOutputMatcher create(ItemStack query);
    }

    IRecipeOutputMatcher NONE = result -> 0;

    int score(ItemStack result);

    default boolean isFavoriteMismatch(ItemStack result) {
        return false;
    }
}
