package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.VanillaPlugin;

public class EmiResolutionRecipe implements EmiRecipe {

    public final EmiIngredient ingredient;
    public final EmiStack stack;

    public EmiResolutionRecipe(EmiIngredient ingredient, EmiStack stack) {
        this.ingredient = ingredient;
        this.stack = stack;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaPlugin.RESOLUTION;
    }

    @Override
    public ResourceLocation getId() {
        return null;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Immutable.listOf(stack);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(stack);
    }

    @Override
    public int getDisplayWidth() {
        return 68;
    }

    @Override
    public int getDisplayHeight() {
        return 18;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 22, 1);
        widgets.addSlot(stack, 0, 0);
        widgets.addSlot(ingredient, 50, 0);
    }
}
