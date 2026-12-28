package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapelessRecipes;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

public class EmiShapelessRecipe extends EmiCraftingRecipe {

    public EmiShapelessRecipe(ShapelessRecipes recipe) {
        super(
            recipe.recipeItems.stream()
                .map(i -> EmiStack.ofPotentialTag((ItemStack) i, 1))
                .collect(Collectors.toList()),
            EmiStack.of(EmiPort.getOutput(recipe)),
            ProxyRecipeManager.getId(recipe));
        EmiShapedRecipe.setRemainders(input, recipe);
    }

    @Override
    public boolean canFit(int width, int height) {
        return input.size() <= width * height;
    }
}
