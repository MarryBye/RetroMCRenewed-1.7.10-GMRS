package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import net.minecraft.item.ItemStack;

public interface ItemFilter {

    interface ItemFilterProvider {

        ItemFilter getFilter();
    }

    boolean matches(ItemStack item);
}
