package com.marrybye.retromcrenewed.modules.nei.client.original.recipe;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.nei.client.original.PositionedStack;

public abstract class TemplateRecipeHandler implements ICraftingHandler, IUsageHandler {

    public int cycleticks;
    public ArrayList<CachedRecipe> arecipes = new ArrayList<>();
    public LinkedList<RecipeTransferRect> transferRects = new LinkedList<>();

    public abstract class CachedRecipe {

        public abstract PositionedStack getResult();

        public List<PositionedStack> getIngredients() {
            return null;
        }

        public PositionedStack getOtherStack() {
            return null;
        }

        public List<PositionedStack> getCycledIngredients(int cycle, List<PositionedStack> ingredients) {
            return null;
        }

        public void randomRenderPermutation(PositionedStack stack, long cycle) {}
    }

    public static class RecipeTransferRect {

        public RecipeTransferRect(Rectangle rectangle, String outputId, Object... results) {}
    }

    public abstract String getRecipeName();

    public abstract String getGuiTexture();

    public String getOverlayIdentifier() {
        return null;
    }

    public Class<? extends GuiContainer> getGuiClass() {
        return null;
    }

    public void loadTransferRects() {}

    public void loadCraftingRecipes(String outputId, Object... results) {}

    public void loadCraftingRecipes(ItemStack result) {}

    public void loadUsageRecipes(ItemStack ingredient) {}

    public void drawBackground(int recipe) {}

    public void drawExtras(int recipe) {}

    public void drawProgressBar(int x, int y, int textureX, int textureY, int width, int height, int ticks,
        int direction) {}
}
