package com.marrybye.retromcrenewed.bridges.mods.machines;

import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ores.IOreMachine;
import com.marrybye.retromcrenewed.modules.ores.OreMachines;

/**
 * Immersive Engineering's Crusher. Like IC2 it registers its own recipes against ore-dictionary names, so an input
 * one of those already covers is skipped.
 */
public final class Crusher implements IOreMachine {

    /** What Immersive Engineering charges for its own ore -&gt; 2 dust recipes. */
    private static final int ENERGY = 6000;

    private final Method addRecipe;
    private final Method findRecipe;

    private Crusher(Method addRecipe, Method findRecipe) {
        this.addRecipe = addRecipe;
        this.findRecipe = findRecipe;
    }

    public static IOreMachine create() {
        Method addRecipe = OreMachines.findMethod(
            "blusunrize.immersiveengineering.api.crafting.CrusherRecipe",
            "addRecipe",
            ItemStack.class,
            Object.class,
            int.class);
        if (addRecipe == null) return null;

        Method findRecipe = OreMachines
            .findMethod("blusunrize.immersiveengineering.api.crafting.CrusherRecipe", "findRecipe", ItemStack.class);
        return new Crusher(addRecipe, findRecipe);
    }

    @Override
    public String name() {
        return "Immersive Engineering Crusher";
    }

    @Override
    public boolean add(ItemStack input, ItemStack output) throws Exception {
        if (findRecipe != null && findRecipe.invoke(null, input) != null) return false;

        addRecipe.invoke(null, output, input, Integer.valueOf(ENERGY));
        return true;
    }
}
