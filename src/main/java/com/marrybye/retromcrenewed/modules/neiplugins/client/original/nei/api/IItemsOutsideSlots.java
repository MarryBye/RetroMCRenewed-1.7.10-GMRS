package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.List;

import net.minecraft.item.ItemStack;

/** A container that can take items for a recipe from elsewhere than its slots. */
public interface IItemsOutsideSlots {

    List<ItemStack> getItemsOutsideSlots();
}
