package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.ArrayList;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPages;

public class GuiUsageRecipe {

    public static ArrayList<IUsageHandler> usagehandlers = new ArrayList<>();

    public static boolean openRecipeGui(String inputId, Object... ingredients) {
        return NeiPages.open(inputId, ingredients, true);
    }

    public static void registerUsageHandler(IUsageHandler handler) {
        for (IUsageHandler other : usagehandlers) if (other.getClass() == handler.getClass()) return;
        usagehandlers.add(handler);
    }
}
