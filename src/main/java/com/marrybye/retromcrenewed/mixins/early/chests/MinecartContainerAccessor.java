package com.marrybye.retromcrenewed.mixins.early.chests;

import net.minecraft.entity.item.EntityMinecartContainer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityMinecartContainer.class)
public interface MinecartContainerAccessor {

    @Accessor("minecartContainerItems")
    ItemStack[] chests$getItems();

    @Accessor("minecartContainerItems")
    void chests$setItems(ItemStack[] items);
}
