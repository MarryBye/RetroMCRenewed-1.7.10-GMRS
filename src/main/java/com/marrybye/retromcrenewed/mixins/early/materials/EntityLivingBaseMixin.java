package com.marrybye.retromcrenewed.mixins.early.materials;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.materials.ArmorSounds;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    /** Where the server looks for changed equipment. */
    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;areItemStacksEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"))
    private boolean materials$equipSound(ItemStack stack, ItemStack old, Operation<Boolean> original) {
        boolean same = original.call(stack, old);
        // The held item goes through here too, but armour in the hand is not worn.
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!same && stack != self.getEquipmentInSlot(0)) ArmorSounds.play(self, old, stack);
        return same;
    }
}
