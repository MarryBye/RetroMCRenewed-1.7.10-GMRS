package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

/**
 * A convenience type for easy implementation of {@link EmiRecipe}
 */
public abstract class BasicEmiRecipe implements EmiRecipe {

    protected List<EmiIngredient> inputs = Lists.newArrayList();
    protected List<EmiIngredient> catalysts = Lists.newArrayList();
    protected List<EmiStack> outputs = Lists.newArrayList();
    protected EmiRecipeCategory category;
    protected ResourceLocation id;
    protected int width, height;

    public BasicEmiRecipe(EmiRecipeCategory category, ResourceLocation id, int width, int height) {
        this.category = category;
        this.id = id;
        this.width = width;
        this.height = height;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return catalysts;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return width;
    }

    @Override
    public int getDisplayHeight() {
        return height;
    }
}
