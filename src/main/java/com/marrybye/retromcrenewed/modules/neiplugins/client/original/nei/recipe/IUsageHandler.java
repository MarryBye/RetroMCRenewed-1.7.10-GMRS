package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

public interface IUsageHandler extends IRecipeHandler {

    IUsageHandler getUsageHandler(String inputId, Object... ingredients);
}
