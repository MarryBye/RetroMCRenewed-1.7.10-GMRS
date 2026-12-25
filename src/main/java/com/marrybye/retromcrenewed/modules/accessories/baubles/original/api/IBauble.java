package com.marrybye.retromcrenewed.modules.accessories.baubles.original.api;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public interface IBauble {

    BaubleType getBaubleType(ItemStack stack);

    void onWornTick(ItemStack stack, EntityLivingBase player);

    void onEquipped(ItemStack stack, EntityLivingBase player);

    void onUnequipped(ItemStack stack, EntityLivingBase player);

    boolean canEquip(ItemStack stack, EntityLivingBase player);

    boolean canUnequip(ItemStack stack, EntityLivingBase player);

    default void onPlayerLoad(ItemStack stack, EntityLivingBase player) {}
}
