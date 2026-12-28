package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class EmiBrewingRecipe implements EmiRecipe {

    private static final ResourceLocation BACKGROUND = EmiPort
        .id("minecraft", "textures/gui/container/brewing_stand.png");
    private final EmiIngredient input, ingredient;
    private final EmiStack output, input3, output3;
    private final ResourceLocation id;

    public EmiBrewingRecipe(EmiStack input, EmiIngredient ingredient, EmiStack output, ResourceLocation id) {
        this.input = input;
        this.ingredient = ingredient;
        this.output = output;
        this.input3 = input.copy()
            .setAmount(3);
        this.output3 = output.copy()
            .setAmount(3);
        this.id = id;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaEmiRecipeCategories.BREWING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Immutable.listOf(input3, ingredient);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(output3);
    }

    @Override
    public int getDisplayWidth() {
        return 64;
    }

    @Override
    public int getDisplayHeight() {
        return 55;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(BACKGROUND, 0, 0, 64, 55, 55, 15);
        widgets.addAnimatedTexture(BACKGROUND, 42, 0, 9, 28, 176, 0, 1000 * 20, false, false, false)
            .tooltip(
                (mx, my) -> {
                    return Immutable
                        .listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("emi.cooking.time", 20))));
                });
        widgets.addAnimatedTexture(BACKGROUND, 10, -1, 12, 29, 185, 0, 700, false, true, false);
        widgets.addSlot(input, 0, 30)
            .drawBack(false);
        widgets.addSlot(ingredient, 23, 1)
            .drawBack(false);
        widgets.addSlot(output, 46, 30)
            .drawBack(false)
            .recipeContext(this);
    }
}
