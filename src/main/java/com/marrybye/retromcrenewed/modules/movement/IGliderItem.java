package com.marrybye.retromcrenewed.modules.movement;

import net.minecraft.item.ItemStack;

/** An item for the chest that lets its wearer glide. */
public interface IGliderItem {

    /** Whether it is not broken. */
    boolean canGlide(ItemStack stack);
}
