package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.marrybye.retromcrenewed.core.OldWorlds;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @ModifyVariable(method = "readFromNBT", at = @At("HEAD"), argsOnly = true)
    private NBTTagCompound common$convertOldItem(NBTTagCompound tag) {
        return OldWorlds.convertStack(tag);
    }
}
