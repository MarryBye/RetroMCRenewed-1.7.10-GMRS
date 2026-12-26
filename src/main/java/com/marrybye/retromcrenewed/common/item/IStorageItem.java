package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.ItemStack;

/** An item that holds others. None of them can be put into another one. */
public interface IStorageItem {

    static boolean isStorage(ItemStack stack) {
        return stack != null && stack.getItem() instanceof IStorageItem;
    }
}
