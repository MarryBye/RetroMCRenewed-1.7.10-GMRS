package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

public interface ICraftingHandler extends IRecipeHandler {

    ICraftingHandler getRecipeHandler(String outputId, Object... results);
}
