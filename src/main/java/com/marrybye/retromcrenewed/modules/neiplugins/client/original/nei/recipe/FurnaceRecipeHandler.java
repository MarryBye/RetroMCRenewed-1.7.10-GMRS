package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.NEIServerUtils;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

/** The parent of machines that smelt like a furnace. EMI knows the recipes of the furnace itself. */
public class FurnaceRecipeHandler extends TemplateRecipeHandler {

    public static class FuelPair {

        public final PositionedStack stack;
        public final int burnTime;

        public FuelPair(ItemStack ingred, int burnTime) {
            this.stack = new PositionedStack(ingred, 51, 42, false);
            this.burnTime = burnTime;
        }
    }

    public class SmeltingPair extends CachedRecipe {

        final PositionedStack ingred;
        final PositionedStack result;

        public SmeltingPair(ItemStack ingred, ItemStack result) {
            this.ingred = new PositionedStack(NEIServerUtils.copyStack(ingred, 1), 51, 6);
            this.result = new PositionedStack(result, 111, 24);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            List<PositionedStack> list = new ArrayList<>();
            list.add(this.ingred);
            return this.getCycledIngredients(FurnaceRecipeHandler.this.cycleticks / 48, list);
        }

        @Override
        public PositionedStack getResult() {
            return this.result;
        }

        @Override
        public PositionedStack getOtherStack() {
            return afuels.isEmpty() ? null
                : afuels.get(FurnaceRecipeHandler.this.cycleticks / 48 % afuels.size()).stack;
        }
    }

    public static ArrayList<FuelPair> afuels = new ArrayList<>();

    @Override
    public void loadTransferRects() {
        this.transferRects.add(new RecipeTransferRect(new Rectangle(50, 23, 18, 18), "fuel"));
        this.transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 25, 16), "smelting"));
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiFurnace.class;
    }

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("container.furnace");
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (!outputId.equals("smelting") || this.getClass() != FurnaceRecipeHandler.class) {
            super.loadCraftingRecipes(outputId, results);
            return;
        }
        for (Map.Entry<ItemStack, ItemStack> recipe : getSmelting().entrySet())
            this.arecipes.add(new SmeltingPair(recipe.getKey(), recipe.getValue()));
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        for (Map.Entry<ItemStack, ItemStack> recipe : getSmelting().entrySet())
            if (NEIServerUtils.areStacksSameType(recipe.getValue(), result))
                this.arecipes.add(new SmeltingPair(recipe.getKey(), recipe.getValue()));
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        for (Map.Entry<ItemStack, ItemStack> recipe : getSmelting().entrySet())
            if (NEIServerUtils.areStacksSameTypeCrafting(recipe.getKey(), ingredient))
                this.arecipes.add(new SmeltingPair(recipe.getKey(), recipe.getValue()));
    }

    @SuppressWarnings("unchecked")
    private static Map<ItemStack, ItemStack> getSmelting() {
        return FurnaceRecipes.smelting()
            .getSmeltingList();
    }

    @Override
    public String getGuiTexture() {
        return "textures/gui/container/furnace.png";
    }

    @Override
    public void drawExtras(int recipe) {
        this.drawProgressBar(51, 25, 176, 0, 14, 14, 48, 7);
        this.drawProgressBar(74, 23, 176, 14, 24, 16, 48, 0);
    }

    @Override
    public String getOverlayIdentifier() {
        return "smelting";
    }
}
