package com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.IBauble;

public interface IBaubleExpanded extends IBauble {

    String[] getBaubleTypes(ItemStack stack);

    default void onSlotContentsChanged(ItemStack stack, EntityLivingBase player) {}
}
