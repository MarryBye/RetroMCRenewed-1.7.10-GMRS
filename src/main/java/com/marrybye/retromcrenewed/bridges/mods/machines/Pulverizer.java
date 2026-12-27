package com.marrybye.retromcrenewed.bridges.mods.machines;

import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ores.IOreMachine;
import com.marrybye.retromcrenewed.modules.ores.OreMachines;

/** Thermal Expansion's Pulverizer, through the CoFH API helper. It ignores an input it already has a recipe for. */
public final class Pulverizer implements IOreMachine {

    /** Thermal Expansion pulverizes its own ores at 4000 RF; ours cost the same. */
    private static final int ENERGY = 4000;

    private final Method addRecipe;

    private Pulverizer(Method addRecipe) {
        this.addRecipe = addRecipe;
    }

    public static IOreMachine create() {
        Method addRecipe = OreMachines.findMethod(
            "cofh.api.modhelpers.ThermalExpansionHelper",
            "addPulverizerRecipe",
            int.class,
            ItemStack.class,
            ItemStack.class);
        return addRecipe == null ? null : new Pulverizer(addRecipe);
    }

    @Override
    public String name() {
        return "Thermal Expansion Pulverizer";
    }

    @Override
    public boolean add(ItemStack input, ItemStack output) throws Exception {
        addRecipe.invoke(null, Integer.valueOf(ENERGY), input, output);
        return true;
    }
}
