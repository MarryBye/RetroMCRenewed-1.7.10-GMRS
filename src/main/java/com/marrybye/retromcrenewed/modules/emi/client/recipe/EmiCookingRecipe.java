package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidRegistry;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.recipe.CookingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.FluidUnit;

public class EmiCookingRecipe implements EmiRecipe {

    private final ResourceLocation id;
    private final EmiRecipeCategory category;
    private final EmiIngredient input;
    private final EmiStack output;
    private final CookingRecipe recipe;
    private final int fuelMultiplier;
    private final boolean infiniBurn;

    public EmiCookingRecipe(CookingRecipe recipe, EmiRecipeCategory category, int fuelMultiplier, boolean infiniBurn) {
        this.id = recipe.getId();
        this.category = category;
        input = recipe.getIngredients();
        output = EmiStack.of(recipe.getOutput());
        if (input.getEmiStacks()
            .get(0)
            .getItemStack()
            .isItemEqual(new ItemStack(Blocks.sponge, 1, 1))) {
            input.getEmiStacks()
                .get(0)
                .setRemainder(EmiStack.of(FluidRegistry.WATER, FluidUnit.BUCKET));
        }
        this.recipe = recipe;
        this.fuelMultiplier = fuelMultiplier;
        this.infiniBurn = infiniBurn;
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
        return Immutable.listOf(input);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(output);
    }

    @Override
    public int getDisplayWidth() {
        return 82;
    }

    @Override
    public int getDisplayHeight() {
        return 38;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addFillingArrow(24, 5, 50 * recipe.getCookingTime())
            .tooltip((mx, my) -> {
                return Immutable.listOf(
                    TooltipComponent
                        .of(EmiPort.ordered(EmiPort.translatable("emi.cooking.time", recipe.getCookingTime() / 20f))));
            });
        if (infiniBurn) {
            widgets.addTexture(EmiTexture.FULL_FLAME, 1, 24);
        } else {
            widgets.addTexture(EmiTexture.EMPTY_FLAME, 1, 24);
            widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 1, 24, 4000 / fuelMultiplier, false, true, true);
        }
        widgets.addText(
            EmiPort.ordered(EmiPort.translatable("emi.cooking.experience", recipe.getExperience())),
            26,
            28,
            -1,
            true);
        widgets.addSlot(input, 0, 4);
        widgets.addSlot(output, 56, 0)
            .large(true)
            .recipeContext(this);
    }
}
