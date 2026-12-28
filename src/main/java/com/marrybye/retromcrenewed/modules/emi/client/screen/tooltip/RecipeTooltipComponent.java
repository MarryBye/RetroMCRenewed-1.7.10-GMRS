package com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip;

import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class RecipeTooltipComponent implements EmiTooltipComponent {

    private final EmiRecipe recipe;
    private final boolean showMissing;
    private int overlayColor = -1;
    private int width = 0, height = 0;

    public RecipeTooltipComponent(EmiRecipe recipe) {
        this(recipe, false);
    }

    public RecipeTooltipComponent(EmiRecipe recipe, int overlayColor) {
        this(recipe, false);
        this.overlayColor = overlayColor;
    }

    public RecipeTooltipComponent(EmiRecipe recipe, boolean showMissing) {
        this.recipe = recipe;
        this.showMissing = showMissing;
        try {
            width = recipe.getDisplayWidth() + 8;
            height = recipe.getDisplayHeight() + 8 + 2;
        } catch (Exception e) {}
    }

    public EmiRecipe getRecipe() {
        return recipe;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public int getWidth(FontRenderer fontRenderer) {
        return width;
    }

    @Override
    public void drawTooltip(EmiDrawContext context, TooltipRenderData render) {
        EmiRenderHelper.renderRecipe(recipe, context, 0, 0, showMissing, overlayColor);
    }
}
