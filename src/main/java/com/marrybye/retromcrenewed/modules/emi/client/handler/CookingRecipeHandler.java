package com.marrybye.retromcrenewed.modules.emi.client.handler;

import java.util.List;

import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.Slot;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.StandardRecipeHandler;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;

public class CookingRecipeHandler<T extends ContainerFurnace> implements StandardRecipeHandler<T> {

    private final EmiRecipeCategory category;

    public CookingRecipeHandler(EmiRecipeCategory category) {
        this.category = category;
    }

    @Override
    public List<Slot> getInputSources(T handler) {
        List<Slot> list = Lists.newArrayList();
        list.add(handler.getSlot(0));
        int invStart = 3;
        for (int i = invStart; i < invStart + 36; i++) {
            list.add(handler.getSlot(i));
        }
        return list;
    }

    @Override
    public List<Slot> getCraftingSlots(T handler) {
        return Immutable.listOf((Slot) handler.inventorySlots.get(0));
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return recipe.getCategory() == category && recipe.supportsRecipeTree();
    }
}
