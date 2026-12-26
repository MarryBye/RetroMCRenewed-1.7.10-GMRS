package com.marrybye.retromcrenewed.mixins.early.accessories.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/**
 * Shader packs of Angelica light the surroundings of held items themselves and ask here for both hands. Without
 * Backhand Angelica gives them the main hand twice.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.compat.mojang.InteractionHand", remap = false)
public abstract class InteractionHandMixin {

    @ModifyReturnValue(method = "getItemInHand", at = @At("RETURN"))
    private ItemStack accessories$getHand(ItemStack stack, EntityPlayer player) {
        return ((Enum<?>) (Object) this).ordinal() == 0 ? Offhand.getMainItem(player) : Offhand.getItem(player);
    }
}
