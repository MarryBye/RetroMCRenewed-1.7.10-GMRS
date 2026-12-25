package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(EntityFishHook.class)
public class EntityFishHookMixin {

    @Shadow
    public EntityPlayer field_146042_b;

    /** The rod may be in either hand. */
    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;getCurrentEquippedItem()Lnet/minecraft/item/ItemStack;"))
    private ItemStack offhand$findRod(ItemStack held) {
        return held != null && held.getItem() == Items.fishing_rod ? held : Offhand.getItem(this.field_146042_b);
    }
}
