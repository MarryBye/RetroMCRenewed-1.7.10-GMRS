package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

public class ShapelessRecipeHandler extends ShapedRecipeHandler {

    public int[][] stackorder = { { 0, 0 }, { 1, 0 }, { 0, 1 }, { 1, 1 }, { 0, 2 }, { 1, 2 }, { 2, 0 }, { 2, 1 },
        { 2, 2 } };

    public class CachedShapelessRecipe extends CachedRecipe {

        public ArrayList<PositionedStack> ingredients = new ArrayList<>();
        public PositionedStack result;

        public CachedShapelessRecipe() {}

        public CachedShapelessRecipe(ItemStack output) {
            this.setResult(output);
        }

        public CachedShapelessRecipe(Object[] input, ItemStack output) {
            this(Arrays.asList(input), output);
        }

        public CachedShapelessRecipe(List<?> input, ItemStack output) {
            this(output);
            this.setIngredients(input);
        }

        public void setIngredients(List<?> items) {
            this.ingredients.clear();
            for (int i = 0; i < items.size() && i < ShapelessRecipeHandler.this.stackorder.length; i++) {
                int[] place = ShapelessRecipeHandler.this.stackorder[i];
                PositionedStack stack = new PositionedStack(items.get(i), 25 + place[0] * 18, 6 + place[1] * 18);
                stack.setMaxSize(1);
                this.ingredients.add(stack);
            }
        }

        public void setResult(ItemStack output) {
            this.result = new PositionedStack(output, 119, 24);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return this.getCycledIngredients(ShapelessRecipeHandler.this.cycleticks / 20, this.ingredients);
        }

        @Override
        public PositionedStack getResult() {
            return this.result;
        }
    }
}
