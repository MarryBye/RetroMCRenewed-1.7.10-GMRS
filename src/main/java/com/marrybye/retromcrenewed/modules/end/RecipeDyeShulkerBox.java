package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;

/** Dyes a shulker box, which keeps its content and its name. */
public class RecipeDyeShulkerBox implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return this.getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack box = null;
        int color = -1;
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) continue;
            if (box == null && BlockShulkerBox.isBox(stack)) box = stack;
            else if (color < 0 && DyeColors.ofDye(stack) >= 0) color = DyeColors.ofDye(stack);
            else return null;
        }
        if (box == null || color < 0) return null;
        ItemStack result = ItemShulkerBox.recolor(box, color);
        return result.getItemDamage() == box.getItemDamage() ? null : result;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
