package com.marrybye.retromcrenewed.mixins.early.materials;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipesArmorDyes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.materials.item.ItemModernDye;

/** The recipe compares the items with the dye of 1.7.10. */
@Mixin(RecipesArmorDyes.class)
public abstract class RecipesArmorDyesMixin {

    @WrapOperation(
        method = { "matches", "getCraftingResult" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/inventory/InventoryCrafting;getStackInSlot(I)Lnet/minecraft/item/ItemStack;"),
        require = 1)
    private ItemStack materials$modernDyes(InventoryCrafting grid, int slot, Operation<ItemStack> original) {
        return ItemModernDye.toVanilla(original.call(grid, slot));
    }
}
