package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.ItemStack;

/** A weapon that is loaded before the shot. It is held with both hands, so the other one is not drawn. */
public interface ILoadedWeapon {

    boolean isLoaded(ItemStack stack);
}
