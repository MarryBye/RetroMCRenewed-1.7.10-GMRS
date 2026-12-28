package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.Arrays;
import java.util.List;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.mixins.early.emi.InventoryCraftingAccessor;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

public class EmiShapedRecipe extends EmiCraftingRecipe {

    public EmiShapedRecipe(ShapedRecipes recipe) {
        super(padIngredients(recipe), EmiStack.of(EmiPort.getOutput(recipe)), ProxyRecipeManager.getId(recipe), false);
        setRemainders(input, recipe);
    }

    public static void setRemainders(List<EmiIngredient> input, IRecipe recipe) {
        try {
            InventoryCrafting inv = EmiUtil.getCraftingInventory();
            for (int i = 0; i < input.size(); i++) {
                if (input.get(i)
                    .isEmpty()) {
                    continue;
                }
                for (int j = 0; j < input.size(); j++) {
                    if (j == i) {
                        continue;
                    }
                    if (!input.get(j)
                        .isEmpty()) {
                        inv.setInventorySlotContents(
                            j,
                            input.get(j)
                                .getEmiStacks()
                                .get(0)
                                .getItemStack()
                                .copy());
                    }
                }
                List<EmiStack> stacks = input.get(i)
                    .getEmiStacks();
                for (EmiStack stack : stacks) {
                    inv.setInventorySlotContents(
                        i,
                        stack.getItemStack()
                            .copy());
                    if (stack.getItemStack()
                        .getItem()
                        .hasContainerItem(stack.getItemStack())) {
                        stack.setRemainder(
                            EmiStack.of(
                                stack.getItemStack()
                                    .getItem()
                                    .getContainerItem(stack.getItemStack())));
                    }
                }
                Arrays.fill(((InventoryCraftingAccessor) inv).getStackList(), null);
            }
        } catch (Exception e) {
            EmiLog.error("Exception thrown setting remainders for " + ProxyRecipeManager.getId(recipe), e);
        }
    }

    private static List<EmiIngredient> padIngredients(ShapedRecipes recipe) {
        List<EmiIngredient> list = Lists.newArrayList();
        int i = 0;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                if (x >= recipe.recipeWidth || y >= recipe.recipeHeight || i >= recipe.recipeItems.length) {
                    list.add(EmiStack.EMPTY);
                } else {
                    list.add(EmiStack.ofPotentialTag(recipe.recipeItems[i++], 1));
                }
            }
        }
        return list;
    }
}
