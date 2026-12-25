package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {

    /** A sneaking player only opens blocks when both hands are empty. */
    @ModifyExpressionValue(
        method = "onPlayerRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;getHeldItem()Lnet/minecraft/item/ItemStack;"))
    private ItemStack offhand$getAnyItem(ItemStack held, @Local(argsOnly = true) EntityPlayer player) {
        return held != null ? held : Offhand.getItem(player);
    }
}
