package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.item.ItemHoe;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.building.ModernToolHandler;

@Mixin(ItemHoe.class)
public class ItemHoeMixin {

    /** Hoes have their own sound in 26.4. */
    @WrapOperation(
        method = "onItemUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"))
    private void building$playTill(World world, double x, double y, double z, String sound, float volume, float pitch,
        Operation<Void> original) {
        original.call(world, x, y, z, ModernToolHandler.TILL, 1F, 1F);
    }
}
