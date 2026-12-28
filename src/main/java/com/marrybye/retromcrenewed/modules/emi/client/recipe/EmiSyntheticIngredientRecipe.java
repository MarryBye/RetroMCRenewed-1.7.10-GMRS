package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiIngredientRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiResolutionRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.VanillaPlugin;

public class EmiSyntheticIngredientRecipe extends EmiIngredientRecipe {

    private final EmiIngredient ingredient;

    public EmiSyntheticIngredientRecipe(EmiIngredient ingredient) {
        this.ingredient = ingredient;
    }

    @Override
    protected EmiIngredient getIngredient() {
        return ingredient;
    }

    @Override
    protected List<EmiStack> getStacks() {
        return ingredient.getEmiStacks();
    }

    @Override
    protected EmiRecipe getRecipeContext(EmiStack stack, int offset) {
        return new EmiResolutionRecipe(ingredient, stack);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaPlugin.INGREDIENT;
    }

    @Override
    public ResourceLocation getId() {
        return null;
    }
}
