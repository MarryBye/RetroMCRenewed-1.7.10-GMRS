package com.marrybye.retromcrenewed.bridges.mods.machines;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.modules.ores.IOreMachine;
import com.marrybye.retromcrenewed.modules.ores.OreMachines;

/**
 * IndustrialCraft 2's Macerator. IC2 registers its own ore recipes against ore-dictionary names, which already
 * covers this mod's blocks for the materials IC2 knows, so an input that already has a recipe is left alone.
 */
public final class Macerator implements IOreMachine {

    private final Object manager;
    private final Constructor<?> inputCtor;
    private final Method addRecipe;
    private final Method getOutputFor;
    /** Newer IC2 builds take an extra "overwrite an existing recipe" flag between the metadata and the outputs. */
    private final boolean hasOverwriteFlag;

    private Macerator(Object manager, Constructor<?> inputCtor, Method addRecipe, Method getOutputFor,
        boolean hasOverwriteFlag) {
        this.manager = manager;
        this.inputCtor = inputCtor;
        this.addRecipe = addRecipe;
        this.getOutputFor = getOutputFor;
        this.hasOverwriteFlag = hasOverwriteFlag;
    }

    public static IOreMachine create() {
        try {
            Field maceratorField = Class.forName("ic2.api.recipe.Recipes")
                .getField("macerator");
            Object manager = maceratorField.get(null);
            if (manager == null) return null;

            Class<?> inputClass = Class.forName("ic2.api.recipe.RecipeInputItemStack");
            Constructor<?> inputCtor = inputClass.getConstructor(ItemStack.class);

            // Resolved on the public interface rather than on the manager's own (package-private) class, which
            // would not be callable. Its signature gained a flag between IC2 builds, so match it by shape.
            Method addRecipe = null;
            boolean overwriteFlag = false;
            for (Method candidate : Class.forName("ic2.api.recipe.IMachineRecipeManager")
                .getMethods()) {
                if (!candidate.getName()
                    .equals("addRecipe")) continue;

                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length < 3) continue;
                if (!parameters[0].isAssignableFrom(inputClass)) continue;
                if (parameters[parameters.length - 1] != ItemStack[].class) continue;

                if (parameters.length == 3) {
                    addRecipe = candidate;
                    overwriteFlag = false;
                    break;
                }
                if (parameters.length == 4 && parameters[2] == boolean.class) {
                    addRecipe = candidate;
                    overwriteFlag = true;
                }
            }
            if (addRecipe == null) return null;

            Method getOutputFor = OreMachines
                .findMethod("ic2.api.recipe.IMachineRecipeManager", "getOutputFor", ItemStack.class, boolean.class);

            return new Macerator(manager, inputCtor, addRecipe, getOutputFor, overwriteFlag);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public String name() {
        return "IC2 Macerator";
    }

    @Override
    public boolean add(ItemStack input, ItemStack output) throws Exception {
        if (getOutputFor != null && getOutputFor.invoke(manager, input, Boolean.FALSE) != null) return false;

        Object recipeInput = inputCtor.newInstance(input);
        ItemStack[] outputs = new ItemStack[] { output };
        if (hasOverwriteFlag) {
            addRecipe.invoke(manager, recipeInput, (NBTTagCompound) null, Boolean.FALSE, outputs);
        } else {
            addRecipe.invoke(manager, recipeInput, (NBTTagCompound) null, outputs);
        }
        return true;
    }
}
