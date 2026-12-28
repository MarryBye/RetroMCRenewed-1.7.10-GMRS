package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;

public class EmiFuelRecipe implements EmiRecipe {

    private final EmiIngredient stack;
    private final int time;
    private final ResourceLocation id;

    public EmiFuelRecipe(EmiIngredient stack, int time, ResourceLocation id) {
        this.stack = stack;
        this.time = time;
        this.id = id;
        if (stack.getEmiStacks()
            .get(0)
            .getItemStack()
            .getItem()
            .equals(Items.lava_bucket)) {
            stack.getEmiStacks()
                .get(0)
                .setRemainder(EmiStack.of(Items.bucket));
        }
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaEmiRecipeCategories.FUEL;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Immutable.listOf(stack);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf();
    }

    @Override
    public int getDisplayWidth() {
        return 144;
    }

    @Override
    public int getDisplayHeight() {
        return 18;
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.EMPTY_FLAME, 1, 1);
        widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 1, 1, 1000 * time / 20, false, true, true);
        widgets.addSlot(stack, 18, 0)
            .recipeContext(this);
        widgets.addText(
            EmiPort.translatable("emi.fuel_time.items", EmiRenderHelper.TEXT_FORMAT.format(time / 200f)),
            38,
            5,
            -1,
            true);
    }
}
