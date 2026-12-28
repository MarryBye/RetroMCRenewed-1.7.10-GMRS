package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;

public interface IOverlayHandler {

    void overlayRecipe(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex, boolean shift);
}
