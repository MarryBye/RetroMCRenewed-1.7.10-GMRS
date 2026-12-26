package com.marrybye.retromcrenewed.modules.nei.client;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.nei.client.original.PositionedStack;
import com.marrybye.retromcrenewed.modules.nei.client.original.recipe.TemplateRecipeHandler;

/** The pages of a station. Not Enough Items makes a new object for every search, so each station has a class. */
public abstract class StationHandler extends TemplateRecipeHandler {

    private static final String FURNACE = "textures/gui/container/furnace.png";
    private static final ResourceLocation SLOTS = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final ResourceLocation ARROWS = new ResourceLocation(FURNACE);
    private static final Gui GUI = new Gui();
    private static final int CYCLE_TICKS = 48;
    private static final int TEXT_COLOR = 0x404040;

    /** Also asked while the constructor of the parent runs. */
    abstract Station station();

    private final class Page extends CachedRecipe {

        private final List<PositionedStack> ingredients = new ArrayList<>();
        private final PositionedStack result;
        private final PositionedStack fuel;
        private final String note;

        private Page(StationRecipe recipe) {
            Station station = station();
            for (int i = 0; i < recipe.inputs.size(); i++) {
                ItemStack[] stacks = recipe.inputs.get(i);
                if (stacks != null && stacks.length > 0) this.ingredients
                    .add(new PositionedStack(copy(stacks), station.slots[i][0], station.slots[i][1], false));
            }
            this.result = new PositionedStack(copy(recipe.outputs), station.resultX, station.resultY, false);
            this.fuel = station.burnsFuel ? new PositionedStack(copy(Stations.getFuels()), 51, 42, false) : null;
            this.note = recipe.note;
        }

        /** The original shows them in turns by a number that is the same for all slots with as many stacks. */
        @Override
        public List<PositionedStack> getIngredients() {
            return this.getCycledIngredients(cycleticks / CYCLE_TICKS, this.ingredients);
        }

        @Override
        public PositionedStack getResult() {
            this.randomRenderPermutation(this.result, cycleticks / CYCLE_TICKS);
            return this.result;
        }

        @Override
        public PositionedStack getOtherStack() {
            if (this.fuel != null) this.randomRenderPermutation(this.fuel, cycleticks / CYCLE_TICKS);
            return this.fuel;
        }
    }

    private static ItemStack[] copy(ItemStack[] stacks) {
        ItemStack[] copy = new ItemStack[stacks.length];
        for (int i = 0; i < stacks.length; i++) copy[i] = stacks[i].copy();
        return copy;
    }

    private void show(List<StationRecipe> recipes) {
        for (StationRecipe recipe : recipes) this.arecipes.add(new Page(recipe));
    }

    @Override
    public void loadTransferRects() {
        Station station = this.station();
        // Not Enough Items opens the first one for the block itself.
        this.transferRects
            .add(new RecipeTransferRect(new Rectangle(station.arrowX, station.arrowY, 24, 18), station.id));
        if (station.burnsFuel) this.transferRects.add(new RecipeTransferRect(new Rectangle(50, 23, 18, 18), "fuel"));
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals(this.station().id)) this.show(
            this.station()
                .all());
        else super.loadCraftingRecipes(outputId, results);
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        this.show(
            this.station()
                .making(result));
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        this.show(
            this.station()
                .using(ingredient));
    }

    @Override
    public String getRecipeName() {
        return this.station().name.get();
    }

    @Override
    public String getOverlayIdentifier() {
        return this.station().id;
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return this.station().screen;
    }

    @Override
    public String getGuiTexture() {
        String texture = this.station().texture;
        return texture != null ? texture : FURNACE;
    }

    @Override
    public void drawBackground(int recipe) {
        Station station = this.station();
        if (station.texture != null) {
            super.drawBackground(recipe);
            return;
        }
        GL11.glColor4f(1, 1, 1, 1);
        bind(SLOTS);
        for (int[] slot : station.slots) drawSlot(slot[0], slot[1]);
        drawSlot(station.resultX, station.resultY);
        bind(ARROWS);
        GUI.drawTexturedModalRect(station.arrowX, station.arrowY, 79, 34, 24, 17);
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
    }

    private static void drawSlot(int x, int y) {
        GUI.drawTexturedModalRect(x - 1, y - 1, 7, 17, 18, 18);
    }

    @Override
    public void drawExtras(int recipe) {
        Station station = this.station();
        if (station.burnsFuel) this.drawProgressBar(51, 25, 176, 0, 14, 14, CYCLE_TICKS, 7);
        if (station.texture == null || station.burnsFuel)
            this.drawProgressBar(station.arrowX, station.arrowY, 176, 14, 24, 16, CYCLE_TICKS, 0);
        String note = ((Page) this.arecipes.get(recipe)).note;
        if (note == null) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        font.drawString(note, 83 - font.getStringWidth(note) / 2, station.resultY + 22, TEXT_COLOR);
        GL11.glColor4f(1, 1, 1, 1);
    }
}
