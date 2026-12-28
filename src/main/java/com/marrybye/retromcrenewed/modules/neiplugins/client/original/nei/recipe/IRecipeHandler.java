package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IOverlayHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IRecipeOverlayRenderer;

public interface IRecipeHandler {

    String getRecipeName();

    int numRecipes();

    void drawBackground(int recipe);

    void drawForeground(int recipe);

    List<PositionedStack> getIngredientStacks(int recipe);

    List<PositionedStack> getOtherStacks(int recipetype);

    PositionedStack getResultStack(int recipe);

    void onUpdate();

    boolean hasOverlay(GuiContainer gui, Container container, int recipe);

    IRecipeOverlayRenderer getOverlayRenderer(GuiContainer gui, int recipe);

    IOverlayHandler getOverlayHandler(GuiContainer gui, int recipe);

    default int recipiesPerPage() {
        return 1;
    }

    List<String> handleTooltip(GuiRecipe gui, List<String> currenttip, int recipe);

    List<String> handleItemTooltip(GuiRecipe gui, ItemStack stack, List<String> currenttip, int recipe);

    boolean keyTyped(GuiRecipe gui, char keyChar, int keyCode, int recipe);

    boolean mouseClicked(GuiRecipe gui, int button, int recipe);
}
