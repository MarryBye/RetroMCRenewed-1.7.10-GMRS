package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

/** The parent of crafting recipes of other mods. EMI knows those of the game itself. */
public class ShapedRecipeHandler extends TemplateRecipeHandler {

    public class CachedShapedRecipe extends CachedRecipe {

        public ArrayList<PositionedStack> ingredients = new ArrayList<>();
        public PositionedStack result;

        public CachedShapedRecipe(int width, int height, Object[] items, ItemStack out) {
            this.result = new PositionedStack(out, 119, 24);
            this.setIngredients(width, height, items);
        }

        public CachedShapedRecipe(ShapedRecipes recipe) {
            this(recipe.recipeWidth, recipe.recipeHeight, recipe.recipeItems, recipe.getRecipeOutput());
        }

        public void setIngredients(int width, int height, Object[] items) {
            for (int x = 0; x < width; x++) for (int y = 0; y < height; y++) {
                Object item = items[y * width + x];
                if (item == null || item instanceof List<?>list && list.isEmpty()) continue;
                PositionedStack stack = new PositionedStack(item, 25 + x * 18, 6 + y * 18, false);
                stack.setMaxSize(1);
                this.ingredients.add(stack);
            }
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return this.getCycledIngredients(ShapedRecipeHandler.this.cycleticks / 20, this.ingredients);
        }

        @Override
        public PositionedStack getResult() {
            return this.result;
        }

        public void computeVisuals() {
            for (PositionedStack stack : this.ingredients) stack.generatePermutations();
        }
    }

    @Override
    public void loadTransferRects() {
        this.transferRects.add(new RecipeTransferRect(new Rectangle(84, 23, 24, 18), "crafting"));
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiCrafting.class;
    }

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("container.crafting");
    }

    @Override
    public String getGuiTexture() {
        return "textures/gui/container/crafting_table.png";
    }

    @Override
    public String getOverlayIdentifier() {
        return "crafting";
    }

    public boolean isRecipe2x2(int recipe) {
        for (PositionedStack stack : this.getIngredientStacks(recipe))
            if (stack.relx > 43 || stack.rely > 24) return false;
        return true;
    }
}
