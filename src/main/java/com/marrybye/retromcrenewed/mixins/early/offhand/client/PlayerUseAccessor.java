package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayer.class)
public interface PlayerUseAccessor {

    @Accessor("itemInUse")
    ItemStack offhand$getItemInUse();

    @Accessor("itemInUse")
    void offhand$setItemInUse(ItemStack stack);

    @Accessor("itemInUseCount")
    int offhand$getItemInUseCount();

    @Accessor("itemInUseCount")
    void offhand$setItemInUseCount(int count);
}
