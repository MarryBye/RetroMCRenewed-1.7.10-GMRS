package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPages;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.NEIServerUtils;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

public class RecipeCatalysts {

    public static List<PositionedStack> getRecipeCatalysts(String name) {
        List<PositionedStack> places = new ArrayList<>();
        for (ItemStack station : NeiPages.getStations(null, name)) places.add(new PositionedStack(station, 0, 0));
        return places;
    }

    public static boolean containsCatalyst(IRecipeHandler handler, ItemStack stack) {
        String name = handler instanceof TemplateRecipeHandler template ? template.getOverlayIdentifier() : null;
        for (ItemStack station : NeiPages.getStations(handler.getClass(), name))
            if (NEIServerUtils.areStacksSameTypeCrafting(station, stack)) return true;
        return false;
    }
}
