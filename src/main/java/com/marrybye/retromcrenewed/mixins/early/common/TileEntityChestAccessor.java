package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TileEntityChest.class)
public interface TileEntityChestAccessor {

    @Accessor("chestContents")
    void common$setContents(ItemStack[] contents);
}
