package com.marrybye.retromcrenewed.mixins.early.chests;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;

/** The chest is as large as the one of the minecart that was picked up. */
@Mixin(ItemMinecart.class)
public class ItemMinecartMixin {

    @WrapOperation(
        method = "onItemUse",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecart;createMinecart(Lnet/minecraft/world/World;DDDI)Lnet/minecraft/entity/item/EntityMinecart;"))
    private EntityMinecart chests$keepTier(World world, double x, double y, double z, int type,
        Operation<EntityMinecart> original, @Local(argsOnly = true) ItemStack stack) {
        EntityMinecart minecart = original.call(world, x, y, z, type);
        ChestTier.place(stack, minecart);
        return minecart;
    }
}
