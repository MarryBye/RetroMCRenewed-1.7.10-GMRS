package com.marrybye.retromcrenewed.modules.workstations.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** What the smithing table can do. */
public final class SmithingRecipes {

    private static final NetheriteUpgrade NETHERITE = new NetheriteUpgrade();
    private static final List<SmithingRecipe> RECIPES = new ArrayList<>();

    static {
        RECIPES.add(NETHERITE);
    }

    private SmithingRecipes() {}

    public static void add(SmithingRecipe recipe) {
        RECIPES.add(recipe);
    }

    /** An upgrade with netherite. */
    public static void add(Item base, Item result) {
        NETHERITE.results.put(base, result);
    }

    public static List<SmithingRecipe> getAll() {
        return Collections.unmodifiableList(RECIPES);
    }

    /** The item that every upgrade with netherite needs besides the ingot. */
    public static void setTemplate(Item item) {
        NETHERITE.template = item;
    }

    public static boolean isTemplate(ItemStack stack) {
        return stack != null && RECIPES.stream()
            .anyMatch(recipe -> recipe.isTemplate(stack));
    }

    public static boolean isBase(ItemStack stack) {
        return stack != null && RECIPES.stream()
            .anyMatch(recipe -> recipe.isBase(stack));
    }

    public static boolean isAddition(ItemStack stack) {
        return stack != null && RECIPES.stream()
            .anyMatch(recipe -> recipe.isAddition(stack));
    }

    public static ItemStack getResult(ItemStack template, ItemStack base, ItemStack addition) {
        if (template == null || base == null || addition == null) return null;
        for (SmithingRecipe recipe : RECIPES) {
            if (recipe.isTemplate(template) && recipe.isBase(base) && recipe.isAddition(addition))
                return recipe.craft(template, base, addition);
        }
        return null;
    }
}
