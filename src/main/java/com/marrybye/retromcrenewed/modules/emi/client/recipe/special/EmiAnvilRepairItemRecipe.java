package com.marrybye.retromcrenewed.modules.emi.client.recipe.special;

import java.util.List;
import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;

public class EmiAnvilRepairItemRecipe implements EmiRecipe {

    private final Item tool;
    private final ResourceLocation id;
    private final int uniq = EmiUtil.RANDOM.nextInt();

    public EmiAnvilRepairItemRecipe(Item tool, ResourceLocation id) {
        this.tool = tool;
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
        return Immutable.listOf(EmiStack.of(tool), EmiStack.of(tool));
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(EmiStack.of(tool));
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
        int notUniq = uniq;
        widgets.addGeneratedSlot(r -> getItem(r, 0), notUniq, 0, 0);
        widgets.addGeneratedSlot(r -> getItem(r, 1), notUniq, 49, 0);
        widgets.addGeneratedSlot(r -> getItem(r, 2), notUniq, 107, 0)
            .recipeContext(this);
    }

    protected EmiStack getItem(Random random, int item) {
        List<ItemStack> items = Lists.newArrayList();
        items.add(getTool(random));
        items.add(getTool(random));
        items.add(getMergeItems(items));

        return EmiStack.of(items.get(item));
    }

    private ItemStack getMergeItems(List<ItemStack> items) {
        ItemStack item = new ItemStack(tool);
        int maxDamage = item.getMaxDamage();
        int damage = items.get(0)
            .getItemDamage() - (21 * maxDamage) / 20
            + items.get(1)
                .getItemDamage();
        if (damage > 0) {
            item.setItemDamage(damage);
        }
        return item;
    }

    private ItemStack getTool(Random r) {
        ItemStack stack = new ItemStack(tool);
        if (stack.getMaxDamage() <= 0) {
            return stack;
        }
        int d = r.nextInt(stack.getMaxDamage());
        stack.setItemDamage(d);
        return stack;
    }
}
