package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.StandardRecipeHandler;

/** Puts the things of a recipe on the arcane worktable. Its first slots are the result, the wand and the grid. */
final class ArcaneHandler implements StandardRecipeHandler<Container> {

    private static final int GRID = 2;
    private static final int GRID_END = GRID + 9;

    private final EmiRecipeCategory category;

    ArcaneHandler(EmiRecipeCategory category) {
        this.category = category;
    }

    @SuppressWarnings("unchecked")
    private static List<Slot> getSlots(Container table) {
        return table.inventorySlots;
    }

    @Override
    public List<Slot> getInputSources(Container table) {
        return new ArrayList<>(getSlots(table).subList(GRID, getSlots(table).size()));
    }

    @Override
    public List<Slot> getCraftingSlots(Container table) {
        return new ArrayList<>(getSlots(table).subList(GRID, GRID_END));
    }

    @Override
    public Slot getOutputSlot(Container table) {
        return getSlots(table).get(0);
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return recipe.getCategory() == this.category;
    }
}
