package com.marrybye.retromcrenewed.api.emi.render;

import java.util.List;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.EmiTextTooltipWrapper;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RecipeTooltipComponent;

/**
 * Represents metadata about tooltips that EMI creates.
 * Context includes what stack is having its tooltip rendered.
 * This information can be useful for mods modifying the display of tooltips.
 */
public class EmiTooltipMetadata {

    private static final EmiTooltipMetadata EMPTY = new EmiTooltipMetadata(EmiStack.EMPTY, null);
    private final EmiIngredient stack;
    private final EmiRecipe recipe;

    private EmiTooltipMetadata(EmiIngredient stack, EmiRecipe recipe) {
        this.stack = stack;
        this.recipe = recipe;
    }

    /**
     * @return The stack responsible for the tooltip, or {@link EmiStack#EMPTY} if not present.
     */
    public EmiIngredient getStack() {
        return stack;
    }

    /**
     * @return The recipe context for the tooltip, or {@code null} if not present.
     */
    public EmiRecipe getRecipe() {
        return recipe;
    }

    /**
     * Constructs an {@link EmiTooltipMetadata} object based on a list of tooltip components.
     * This can be useful for retrieving otherwised erased information, like the {@link EmiIngredient}, from a tooltip.
     */
    public static EmiTooltipMetadata of(List<TooltipComponent> tooltip) {
        if (!tooltip.isEmpty()) {
            TooltipComponent title = tooltip.get(0);
            EmiRecipe recipe = null;
            for (TooltipComponent comp : tooltip) {
                if (comp instanceof RecipeTooltipComponent rtc) {
                    recipe = rtc.getRecipe();
                    break;
                }
            }
            if (title instanceof EmiTextTooltipWrapper ettw && !ettw.stack.isEmpty()) {
                return new EmiTooltipMetadata(ettw.stack, recipe);
            }
        }
        return EMPTY;
    }
}
