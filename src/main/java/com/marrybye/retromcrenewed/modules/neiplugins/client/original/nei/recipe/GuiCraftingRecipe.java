package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.ArrayList;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPages;

public class GuiCraftingRecipe {

    public static ArrayList<ICraftingHandler> craftinghandlers = new ArrayList<>();

    public static boolean openRecipeGui(String outputId, Object... results) {
        return NeiPages.open(outputId, results, false);
    }

    public static void registerRecipeHandler(ICraftingHandler handler) {
        for (ICraftingHandler other : craftinghandlers) if (other.getClass() == handler.getClass()) return;
        craftinghandlers.add(handler);
    }
}
