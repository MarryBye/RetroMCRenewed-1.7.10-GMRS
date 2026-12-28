package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui.GuiDraw;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.ItemList;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.DefaultOverlayRenderer;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IOverlayHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IRecipeOverlayRenderer;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IStackPositioner;

public abstract class TemplateRecipeHandler implements ICraftingHandler, IUsageHandler {

    public abstract class CachedRecipe {

        final long offset = System.currentTimeMillis();

        public abstract PositionedStack getResult();

        public List<PositionedStack> getIngredients() {
            PositionedStack stack = this.getIngredient();
            return stack == null ? new ArrayList<>() : new ArrayList<>(Collections.singletonList(stack));
        }

        public PositionedStack getIngredient() {
            return null;
        }

        public List<PositionedStack> getOtherStacks() {
            PositionedStack stack = this.getOtherStack();
            return stack == null ? new ArrayList<>() : new ArrayList<>(Collections.singletonList(stack));
        }

        public PositionedStack getOtherStack() {
            return null;
        }

        public List<PositionedStack> getCycledIngredients(int cycle, List<PositionedStack> ingredients) {
            for (int i = 0; i < ingredients.size(); i++) this.randomRenderPermutation(ingredients.get(i), cycle + i);
            return ingredients;
        }

        public void randomRenderPermutation(PositionedStack stack, long cycle) {
            if (stack != null && stack.items.length > 0)
                stack.setPermutationToRender(new Random(cycle + this.offset).nextInt(stack.items.length));
        }

        public void setIngredientPermutation(Collection<PositionedStack> ingredients, ItemStack ingredient) {
            for (PositionedStack stack : ingredients) if (stack.contains(ingredient)) {
                stack.item = ingredient.copy();
                stack.item.stackSize = stack.items[0].stackSize;
                stack.items = new ItemStack[] { stack.item };
                stack.setPermutationToRender(0);
            }
        }

        public boolean contains(Collection<PositionedStack> ingredients, ItemStack ingredient) {
            for (PositionedStack stack : ingredients) if (stack.contains(ingredient)) return true;
            return false;
        }

        public boolean contains(Collection<PositionedStack> ingredients, Item ingredient) {
            for (PositionedStack stack : ingredients) if (stack.contains(ingredient)) return true;
            return false;
        }
    }

    /** A place on the picture that leads to all recipes of a kind. */
    public static class RecipeTransferRect {

        public final Rectangle rect;
        public final String outputId;
        public final Object[] results;

        public RecipeTransferRect(Rectangle rectangle, String outputId, Object... results) {
            this.rect = rectangle;
            this.outputId = outputId;
            this.results = results;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof RecipeTransferRect other && this.rect.equals(other.rect);
        }

        @Override
        public int hashCode() {
            return this.rect.hashCode();
        }
    }

    public static class RecipeTransferRectHandler {

        public static final Map<Class<? extends GuiContainer>, Set<RecipeTransferRect>> guiMap = new HashMap<>();

        public static void registerRectsToGuis(List<Class<? extends GuiContainer>> classes,
            List<RecipeTransferRect> rects) {
            if (classes == null) return;
            for (Class<? extends GuiContainer> gui : classes)
                guiMap.computeIfAbsent(gui, key -> Collections.synchronizedSet(new HashSet<>()))
                    .addAll(rects);
        }
    }

    public int cycleticks = Math.abs((int) System.currentTimeMillis());
    public ArrayList<CachedRecipe> arecipes = new ArrayList<>();
    public LinkedList<RecipeTransferRect> transferRects = new LinkedList<>();

    public TemplateRecipeHandler() {
        this.loadTransferRects();
        RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
    }

    public static void findFuelsOnce() {
        if (FurnaceRecipeHandler.afuels != null && !FurnaceRecipeHandler.afuels.isEmpty()) return;
        ArrayList<FurnaceRecipeHandler.FuelPair> fuels = new ArrayList<>();
        for (ItemStack stack : ItemList.items) {
            int time = TileEntityFurnace.getItemBurnTime(stack);
            if (time > 0) fuels.add(new FurnaceRecipeHandler.FuelPair(stack.copy(), time));
        }
        FurnaceRecipeHandler.afuels = fuels;
    }

    public void loadTransferRects() {}

    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals("item")) this.loadCraftingRecipes((ItemStack) results[0]);
    }

    public void loadCraftingRecipes(ItemStack result) {}

    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if (inputId.equals("item")) this.loadUsageRecipes((ItemStack) ingredients[0]);
    }

    public void loadUsageRecipes(ItemStack ingredient) {}

    public abstract String getGuiTexture();

    public String getOverlayIdentifier() {
        return null;
    }

    public void drawExtras(int recipe) {}

    public void drawProgressBar(int x, int y, int tx, int ty, int w, int h, int ticks, int direction) {
        this.drawProgressBar(x, y, tx, ty, w, h, this.cycleticks % ticks / (float) ticks, direction);
    }

    /** @param direction right, down, left, up; from 4 on it becomes shorter */
    public void drawProgressBar(int x, int y, int tx, int ty, int w, int h, float completion, int direction) {
        if (direction > 3) {
            completion = 1 - completion;
            direction %= 4;
        }
        int part = (int) (completion * (direction % 2 == 0 ? w : h));
        switch (direction) {
            case 0 -> GuiDraw.drawTexturedModalRect(x, y, tx, ty, part, h);
            case 1 -> GuiDraw.drawTexturedModalRect(x, y, tx, ty, w, part);
            case 2 -> GuiDraw.drawTexturedModalRect(x + w - part, y, tx + w - part, ty, part, h);
            case 3 -> GuiDraw.drawTexturedModalRect(x, y + h - part, tx, ty + h - part, w, part);
            default -> {}
        }
    }

    public List<Class<? extends GuiContainer>> getRecipeTransferRectGuis() {
        Class<? extends GuiContainer> gui = this.getGuiClass();
        if (gui == null) return null;
        LinkedList<Class<? extends GuiContainer>> list = new LinkedList<>();
        list.add(gui);
        return list;
    }

    public Class<? extends GuiContainer> getGuiClass() {
        return null;
    }

    public TemplateRecipeHandler newInstance() {
        try {
            findFuelsOnce();
            return this.getClass()
                .newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                this.getClass()
                    .getName(),
                e);
        }
    }

    @Override
    public ICraftingHandler getRecipeHandler(String outputId, Object... results) {
        TemplateRecipeHandler handler = this.newInstance();
        handler.loadCraftingRecipes(outputId, results);
        return handler;
    }

    @Override
    public IUsageHandler getUsageHandler(String inputId, Object... ingredients) {
        TemplateRecipeHandler handler = this.newInstance();
        handler.loadUsageRecipes(inputId, ingredients);
        return handler;
    }

    public String specifyTransferRect() {
        return null;
    }

    @Override
    public int numRecipes() {
        return this.arecipes.size();
    }

    @Override
    public void drawBackground(int recipe) {
        GL11.glColor4f(1, 1, 1, 1);
        GuiDraw.changeTexture(this.getGuiTexture());
        GuiDraw.drawTexturedModalRect(0, 0, 5, 11, 166, 65);
    }

    @Override
    public void drawForeground(int recipe) {
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_LIGHTING);
        GuiDraw.changeTexture(this.getGuiTexture());
        this.drawExtras(recipe);
    }

    @Override
    public List<PositionedStack> getIngredientStacks(int recipe) {
        return this.arecipes.get(recipe)
            .getIngredients();
    }

    @Override
    public PositionedStack getResultStack(int recipe) {
        return this.arecipes.get(recipe)
            .getResult();
    }

    @Override
    public List<PositionedStack> getOtherStacks(int recipe) {
        return this.arecipes.get(recipe)
            .getOtherStacks();
    }

    @Override
    public void onUpdate() {
        this.cycleticks++;
    }

    @Override
    public boolean hasOverlay(GuiContainer gui, Container container, int recipe) {
        String ident = this.getOverlayIdentifier();
        return RecipeInfo.hasDefaultOverlay(gui, ident) || RecipeInfo.hasOverlayHandler(gui, ident);
    }

    @Override
    public IRecipeOverlayRenderer getOverlayRenderer(GuiContainer gui, int recipe) {
        IStackPositioner positioner = RecipeInfo.getStackPositioner(gui, this.getOverlayIdentifier());
        return positioner == null ? null : new DefaultOverlayRenderer(this.getIngredientStacks(recipe), positioner);
    }

    @Override
    public IOverlayHandler getOverlayHandler(GuiContainer gui, int recipe) {
        return RecipeInfo.getOverlayHandler(gui, this.getOverlayIdentifier());
    }

    @Override
    public int recipiesPerPage() {
        return 2;
    }

    private RecipeTransferRect find(GuiRecipe gui, int recipe) {
        Point mouse = GuiDraw.getMousePosition();
        Point place = gui.getRecipePosition(recipe);
        for (RecipeTransferRect rect : this.transferRects)
            if (rect.rect.contains(mouse.x - place.x, mouse.y - place.y)) return rect;
        return null;
    }

    @Override
    public List<String> handleTooltip(GuiRecipe gui, List<String> currenttip, int recipe) {
        if (currenttip.isEmpty() && this.find(gui, recipe) != null)
            currenttip.add(StatCollector.translateToLocal("retromcrenewed.emi.all_recipes"));
        return currenttip;
    }

    @Override
    public List<String> handleItemTooltip(GuiRecipe gui, ItemStack stack, List<String> currenttip, int recipe) {
        return currenttip;
    }

    @Override
    public boolean keyTyped(GuiRecipe gui, char keyChar, int keyCode, int recipe) {
        return false;
    }

    @Override
    public boolean mouseClicked(GuiRecipe gui, int button, int recipe) {
        RecipeTransferRect rect = this.find(gui, recipe);
        if (rect == null || button > 1) return false;
        return button == 0 ? GuiCraftingRecipe.openRecipeGui(rect.outputId, rect.results)
            : GuiUsageRecipe.openRecipeGui(rect.outputId, rect.results);
    }

    /** @return whether the plugin did something with the wheel */
    public boolean mouseScrolled(GuiRecipe gui, int scroll, int recipe) {
        return false;
    }

    /** 0 if the plugin does not know it. */
    public int getRecipeHeight(int recipe) {
        return 0;
    }
}
