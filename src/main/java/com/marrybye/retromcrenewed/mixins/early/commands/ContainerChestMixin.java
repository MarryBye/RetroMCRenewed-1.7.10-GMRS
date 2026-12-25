package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.entity.GameModes;

/** The lid of a chest stays closed when a spectator looks into it. */
@Mixin(ContainerChest.class)
public class ContainerChestMixin {

    @Unique
    private boolean commands$secret;

    @WrapWithCondition(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/IInventory;openInventory()V"))
    private boolean commands$open(IInventory chest, @Local(argsOnly = true, ordinal = 0) IInventory player) {
        this.commands$secret = player instanceof InventoryPlayer inventory && GameModes.isSpectator(inventory.player);
        return !this.commands$secret;
    }

    @WrapWithCondition(
        method = "onContainerClosed",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/IInventory;closeInventory()V"))
    private boolean commands$close(IInventory chest) {
        return !this.commands$secret;
    }
}
