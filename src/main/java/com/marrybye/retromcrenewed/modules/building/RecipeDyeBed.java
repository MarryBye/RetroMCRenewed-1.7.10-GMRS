package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernBed;

/** Gives a bed another color. */
public class RecipeDyeBed implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return this.getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack bed = null;
        int color = -1;
        for (int i = 0; i < grid.getSizeInventory(); ++i) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            if (bed == null && (stack.getItem() == Items.bed || stack.getItem() instanceof ItemModernBed)) {
                bed = stack;
            } else if (color < 0 && DyeColors.ofDye(stack) >= 0) {
                color = DyeColors.ofDye(stack);
            } else {
                return null;
            }
        }
        if (bed == null || color < 0) {
            return null;
        }
        ItemStack result = color == ModernBlocks.RED ? new ItemStack(Items.bed)
            : ModernBlocks.getStack(ModernBlocks.COLORS[color] + "_bed", 1);
        return result == null || result.isItemEqual(bed) ? null : result;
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
