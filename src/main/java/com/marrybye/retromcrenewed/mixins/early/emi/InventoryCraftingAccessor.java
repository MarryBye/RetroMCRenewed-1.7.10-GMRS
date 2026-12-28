package com.marrybye.retromcrenewed.mixins.early.emi;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryCrafting.class)
public interface InventoryCraftingAccessor {

    @Accessor("inventoryWidth")
    int getWidth();

    @Accessor("stackList")
    ItemStack[] getStackList();
}
