package com.marrybye.retromcrenewed.bridges.mods.machines;

import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ores.IOreMachine;
import com.marrybye.retromcrenewed.modules.ores.OreMachines;

/**
 * Mekanism's Enrichment Chamber - the first step of its ore-processing chain, and the one it only ever sets up for
 * the eight materials of its own {@code Resource} enum plus a handful of hard-coded names.
 */
public final class EnrichmentChamber implements IOreMachine {

    private final Method addRecipe;

    private EnrichmentChamber(Method addRecipe) {
        this.addRecipe = addRecipe;
    }

    public static IOreMachine create() {
        // mekanism.api.recipe.RecipeHelper only reflects into this very method and swallows every error it hits,
        // so go for the real one first and keep the (deprecated) API wrapper as the fallback.
        Method addRecipe = OreMachines.findMethod(
            "mekanism.common.recipe.RecipeHandler",
            "addEnrichmentChamberRecipe",
            ItemStack.class,
            ItemStack.class);
        if (addRecipe == null) {
            addRecipe = OreMachines.findMethod(
                "mekanism.api.recipe.RecipeHelper",
                "addEnrichmentChamberRecipe",
                ItemStack.class,
                ItemStack.class);
        }
        return addRecipe == null ? null : new EnrichmentChamber(addRecipe);
    }

    @Override
    public String name() {
        return "Mekanism Enrichment Chamber";
    }

    @Override
    public boolean add(ItemStack input, ItemStack output) throws Exception {
        // Mekanism keys its recipes by input, so a material it handles itself simply keeps one recipe either way.
        addRecipe.invoke(null, input, output);
        return true;
    }
}
