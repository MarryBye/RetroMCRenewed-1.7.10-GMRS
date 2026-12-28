package com.marrybye.retromcrenewed.modules.emi.client.recipe.forge;

import java.util.stream.Collectors;

import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiShapedRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

public class EmiShapelessOreRecipe extends EmiCraftingRecipe {

    public EmiShapelessOreRecipe(ShapelessOreRecipe recipe) {
        super(
            recipe.getInput()
                .stream()
                .map(EmiShapedOreRecipe::fromOreInput)
                .collect(Collectors.toList()),
            EmiStack.of(recipe.getRecipeOutput()),
            ProxyRecipeManager.getId(recipe));
        EmiShapedRecipe.setRemainders(input, recipe);
    }

    @Override
    public boolean canFit(int width, int height) {
        return input.size() <= width * height;
    }
}
