package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiIngredientRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiResolutionRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.TagEmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.VanillaPlugin;

public class EmiTagRecipe extends EmiIngredientRecipe {

    private final List<EmiStack> stacks;
    private final EmiIngredient ingredient;
    public final TagKey<?> key;

    public EmiTagRecipe(TagKey<?> key) {
        this.key = key;
        this.ingredient = new TagEmiIngredient(key, 1);
        this.stacks = ingredient.getEmiStacks();
    }

    @Override
    protected EmiIngredient getIngredient() {
        return ingredient;
    }

    @Override
    protected List<EmiStack> getStacks() {
        return stacks;
    }

    @Override
    protected EmiRecipe getRecipeContext(EmiStack stack, int offset) {
        return new EmiResolutionRecipe(ingredient, stack);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaPlugin.TAG;
    }

    @Override
    public ResourceLocation getId() {
        return EmiPort.id(
            "emi",
            "/tag/" + key.getTag()
                .getResourcePath() + "/" + EmiUtil.subId(key.id()));
    }
}
