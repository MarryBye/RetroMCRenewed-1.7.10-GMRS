package com.marrybye.retromcrenewed.modules.accessories;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.util.DyeColors;

/** Dyes a bundle, which keeps what is in it. */
public class RecipeDyeBundle implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return this.getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack bundle = null;
        int color = -1;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (bundle == null && AccessoryItems.isBundle(stack)) bundle = stack;
            else if (color < 0 && DyeColors.ofDye(stack) >= 0) color = DyeColors.ofDye(stack);
            else return null;
        }
        if (bundle == null || color < 0 || bundle.getItemDamage() == color + 1) return null;
        ItemStack result = bundle.copy();
        result.setItemDamage(color + 1);
        return result;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(AccessoryItems.bundle);
    }
}
