package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public interface EmiRecipeManager {

    List<EmiRecipeCategory> getCategories();

    List<EmiIngredient> getWorkstations(EmiRecipeCategory category);

    List<EmiRecipe> getRecipes();

    List<EmiRecipe> getRecipes(EmiRecipeCategory category);

    EmiRecipe getRecipe(ResourceLocation id);

    List<EmiRecipe> getRecipesByInput(EmiStack stack);

    List<EmiRecipe> getRecipesByOutput(EmiStack stack);
}
