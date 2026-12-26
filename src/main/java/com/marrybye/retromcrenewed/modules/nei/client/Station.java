package com.marrybye.retromcrenewed.modules.nei.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

/** A block with recipes of its own and how its page looks. */
final class Station {

    private static final int WIDTH = 166;
    private static final int SLOT = 18;
    /** From the last ingredient to the result, as in the screens of 26.4. */
    private static final int RESULT_DISTANCE = 36;
    private static final int ROW_Y = 4;

    final String id;
    final Supplier<String> name;
    private final Supplier<List<StationRecipe>> source;
    private List<StationRecipe> recipes;
    /** Recipes for one item that are not in the list, since there would be too many. Null if there are none. */
    Function<ItemStack, List<StationRecipe>> making = stack -> null;
    Function<ItemStack, List<StationRecipe>> using = stack -> null;

    /** A picture of the size of a page, or null for a row of slots. */
    String texture;
    int[][] slots;
    int resultX;
    int resultY = ROW_Y;
    int arrowX;
    int arrowY = ROW_Y - 1;
    boolean hasNotes;
    boolean burnsFuel;
    /** The screen with an arrow that opens the recipes, and the place of the page in it. */
    Class<? extends GuiContainer> screen;
    int screenX = 5;
    int screenY = 11;

    Station(String id, Supplier<String> name, int inputs, Supplier<List<StationRecipe>> source) {
        this.id = id;
        this.name = name;
        this.source = source;
        int left = (WIDTH - (inputs - 1) * SLOT - RESULT_DISTANCE - 2 * SLOT) / 2 + 1;
        this.slots = new int[inputs][];
        for (int i = 0; i < inputs; i++) this.slots[i] = new int[] { left + i * SLOT, ROW_Y };
        this.resultX = left + inputs * SLOT + RESULT_DISTANCE;
        this.arrowX = this.resultX - RESULT_DISTANCE + 5;
    }

    /** @param x place of the first slot in the screen */
    Station opensFrom(Class<? extends GuiContainer> screen, int x, int y) {
        this.screen = screen;
        this.screenX = x - this.slots[0][0];
        this.screenY = y - this.slots[0][1];
        return this;
    }

    Station withNotes() {
        this.hasNotes = true;
        return this;
    }

    Station looksLike(String texture, int arrowX, int resultX, int resultY, int[]... slots) {
        this.texture = "textures/gui/container/" + texture + ".png";
        this.slots = slots;
        this.arrowX = arrowX;
        this.arrowY = 23;
        this.resultX = resultX;
        this.resultY = resultY;
        return this;
    }

    int getHeight() {
        return this.texture != null ? 65 : this.hasNotes ? 38 : 26;
    }

    synchronized List<StationRecipe> all() {
        if (this.recipes == null) this.recipes = Collections.unmodifiableList(this.source.get());
        return this.recipes;
    }

    List<StationRecipe> making(ItemStack result) {
        List<StationRecipe> special = this.making.apply(result);
        return special != null ? special : this.filter(recipe -> recipe.making(result));
    }

    List<StationRecipe> using(ItemStack ingredient) {
        List<StationRecipe> special = this.using.apply(ingredient);
        return special != null ? special : this.filter(recipe -> recipe.using(ingredient));
    }

    private List<StationRecipe> filter(Function<StationRecipe, StationRecipe> filter) {
        List<StationRecipe> found = new ArrayList<>();
        for (StationRecipe recipe : this.all()) {
            StationRecipe part = filter.apply(recipe);
            if (part != null) found.add(part);
        }
        return found;
    }
}
