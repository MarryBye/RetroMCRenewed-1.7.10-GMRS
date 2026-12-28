package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;

public class EmiAnvilRecipe implements EmiRecipe {

    private final EmiStack tool;
    private final EmiIngredient resource;
    private final ResourceLocation id;
    private final int uniq = EmiUtil.RANDOM.nextInt();

    public EmiAnvilRecipe(EmiStack tool, EmiIngredient resource, ResourceLocation id) {
        this.tool = tool;
        this.resource = resource;
        this.id = id;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaEmiRecipeCategories.ANVIL_REPAIRING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Immutable.listOf(tool, resource);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(tool);
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return 125;
    }

    @Override
    public int getDisplayHeight() {
        return 18;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.PLUS, 27, 3);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 75, 1);
        widgets.addGeneratedSlot(r -> getTool(r, false), uniq, 0, 0);
        widgets.addSlot(resource, 49, 0);
        widgets.addGeneratedSlot(r -> getTool(r, true), uniq, 107, 0)
            .recipeContext(this);
    }

    private EmiStack getTool(Random r, boolean repaired) {
        ItemStack stack = tool.getItemStack()
            .copy();
        if (stack.getMaxDamage() <= 0) {
            return tool;
        }
        int d = r.nextInt(stack.getMaxDamage());
        if (repaired) {
            d -= stack.getMaxDamage() / 4;
            if (d <= 0) {
                return tool;
            }
        }
        stack.setItemDamage(d);
        return EmiStack.of(stack);
    }
}
