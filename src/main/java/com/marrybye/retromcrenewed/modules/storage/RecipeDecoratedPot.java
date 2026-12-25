package com.marrybye.retromcrenewed.modules.storage;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** DecoratedPotRecipe of 26.4: bricks and sherds around an empty middle. */
public class RecipeDecoratedPot implements IRecipe {

    /** Places in the grid of the back, the left, the right and the front. */
    private static final int[] PLACES = { 1, 3, 5, 7 };

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        if (grid.getSizeInventory() != 9) return false;
        int found = 0;
        for (int slot = 0; slot < 9; slot++) if (grid.getStackInSlot(slot) != null) found++;
        if (found != PLACES.length) return false;
        for (int place : PLACES) if (PotDecorations.ofItem(grid.getStackInSlot(place)) == -2) return false;
        return true;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        int[] sides = new int[PLACES.length];
        for (int i = 0; i < sides.length; i++) sides[i] = PotDecorations.ofItem(grid.getStackInSlot(PLACES[i]));
        return PotDecorations.createPot(sides);
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(StorageBlocks.decoratedPot);
    }
}
