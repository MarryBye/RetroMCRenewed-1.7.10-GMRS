package com.marrybye.retromcrenewed.api.emi.render;

import java.util.List;

import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TextTooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.IngredientTooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RecipeCostTooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RecipeTooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RemainderTooltipComponent;

public class EmiTooltipComponents {

    /**
     * @return A tooltip component that displays a provided recipe.
     */
    public static TooltipComponent getRecipeTooltipComponent(EmiRecipe recipe) {
        return new RecipeTooltipComponent(recipe);
    }

    /**
     * @return A tooltip component that displays the remainder of a provided ingredient.
     */
    public static TooltipComponent getRemainderTooltipComponent(EmiIngredient ingredient) {
        return new RemainderTooltipComponent(ingredient);
    }

    /**
     * @return A tooltip component that displays the the cost breakdown of a provided recipe.
     */
    public static TooltipComponent getRecipeCostTooltipComponent(EmiRecipe recipe) {
        return new RecipeCostTooltipComponent(recipe);
    }

    /**
     * @return A tooltip component that displays a collection of stacks to represent an ingredient
     */
    public static TooltipComponent getIngredientTooltipComponent(List<? extends EmiIngredient> stacks) {
        return new IngredientTooltipComponent(stacks);
    }

    /**
     * @return A tooltip component that displays the amount of a provided stack.
     */
    public static TooltipComponent getAmount(EmiIngredient ingredient) {
        return of(
            EmiRenderHelper.getAmountText(ingredient, ingredient.getAmount())
                .copy()
                .formatted(Formatting.GRAY));
    }

    /**
     * A shorthand to create a tooltip component from text
     */
    public static TooltipComponent of(Text text) {
        return TooltipComponent.of(text.asOrderedText());
    }

    /**
     * Appends a mod name to a list of components based on a namespace.
     * Takes into consideration config options and formatting.
     * EMI's config allows users to disable displaying mod names, so it is possible for the list of components to be
     * unchanged.
     */
    public static void appendModName(List<TooltipComponent> components, String namespace) {
        if (EmiConfig.appendModId) {
            String mod = EmiUtil.getModName(namespace);
            // Other mods add this line to the tooltips of all items as well.
            for (TooltipComponent component : components) {
                if (component instanceof TextTooltipComponent line && isModName(line.getText(), mod)) return;
            }
            components.add(of(EmiPort.literal(mod, Formatting.BLUE, Formatting.ITALIC)));
        }
    }

    static boolean isModName(String line, String mod) {
        String text = EnumChatFormatting.getTextWithoutFormattingCodes(line)
            .trim();
        return text.equalsIgnoreCase(mod) || text.equalsIgnoreCase("[" + mod + "]");
    }
}
