package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiOverlayButton;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;

public interface IOverlayHandler {

    void overlayRecipe(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex, boolean shift);

    // Newer versions call these. EMI only asks for the one above, but handlers call them on their parent.

    default int transferRecipe(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex, int multiplier) {
        this.overlayRecipe(firstGui, recipe, recipeIndex, multiplier != 1);
        return 0;
    }

    default boolean canCraft(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex) {
        return false;
    }

    default boolean craft(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex, int multiplier) {
        return false;
    }

    default boolean canFillCraftingGrid(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex) {
        return true;
    }

    default List<GuiOverlayButton.ItemOverlayState> presenceOverlay(GuiContainer firstGui, IRecipeHandler recipe,
        int recipeIndex) {
        return new ArrayList<>();
    }
}
