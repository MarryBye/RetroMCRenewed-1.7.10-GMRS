package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.List;
import java.util.ListIterator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.crafting.CraftingManager;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiDragDropHandler;
import com.marrybye.retromcrenewed.api.emi.EmiExclusionArea;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.EmiScreenBoundsProvider;
import com.marrybye.retromcrenewed.api.emi.EmiStackProvider;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeDecorator;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.Comparison;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.modules.emi.client.data.EmiAlias;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiHidden;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadLog;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenBase;

public class EmiRegistryImpl implements EmiRegistry {

    @Override
    public <T extends GuiScreen> void addScreenBoundsProvider(Class<T> clazz, EmiScreenBoundsProvider<T> provider) {
        EmiScreenBase.addScreenBoundsProvider(clazz, provider);
    }

    @Override
    public void addGenericScreenBoundsProvider(EmiScreenBoundsProvider<GuiScreen> provider) {
        EmiScreenBase.addGenericScreenBoundsProvider(provider);
    }

    @Override
    public boolean isStackDisabled(EmiIngredient stack) {
        return EmiHidden.isDisabled(stack);
    }

    @Override
    public CraftingManager getRecipeManager() {
        return ProxyRecipeManager.getRaw();
    }

    @Override
    public void addCategory(EmiRecipeCategory category) {
        EmiRecipes.addCategory(category);
    }

    @Override
    public void addWorkstation(EmiRecipeCategory category, EmiIngredient workstation) {
        EmiRecipes.addWorkstation(category, workstation);
    }

    @Override
    public void addRecipe(EmiRecipe recipe) {
        if (recipe.getInputs() == null) {
            EmiReloadLog.warn("Recipe " + recipe.getId() + " provides null inputs and cannot be added");
        } else if (recipe.getOutputs() == null) {
            EmiReloadLog.warn("Recipe " + recipe.getId() + " provides null outputs and cannot be added");
        } else {
            EmiRecipes.addRecipe(recipe);
        }
    }

    @Override
    public void removeRecipes(Predicate<EmiRecipe> predicate) {
        EmiRecipes.invalidators.add(predicate);
    }

    @Override
    public void addDeferredRecipes(Consumer<Consumer<EmiRecipe>> consumer) {
        EmiRecipes.lateRecipes.add(consumer);
    }

    @Override
    public void addEmiStack(EmiStack stack) {
        EmiStackList.stacks.add(stack);
    }

    @Override
    public void addEmiStackAfter(EmiStack stack, Predicate<EmiStack> predicate) {
        ListIterator<EmiStack> listIterator = EmiStackList.stacks.listIterator();
        while (listIterator.hasNext()) {
            EmiStack candidate = listIterator.next();
            if (predicate.test(candidate)) {
                listIterator.add(stack);
                return;
            }
        }
    }

    @Override
    public void removeEmiStacks(Predicate<EmiStack> predicate) {
        EmiStackList.invalidators.add(predicate);
    }

    @Override
    public <T extends EmiIngredient> void addIngredientSerializer(Class<T> clazz,
        EmiIngredientSerializer<T> serializer) {
        EmiIngredientSerializers.BY_CLASS.put(clazz, serializer);
        EmiIngredientSerializers.BY_TYPE.put(serializer.getType(), serializer);
    }

    @Override
    public <T extends GuiScreen> void addExclusionArea(Class<T> clazz, EmiExclusionArea<T> area) {
        EmiExclusionAreas.fromClass.computeIfAbsent(clazz, c -> Lists.newArrayList())
            .add(area);
    }

    @Override
    public void addGenericExclusionArea(EmiExclusionArea<GuiScreen> area) {
        EmiExclusionAreas.generic.add(area);
    }

    @Override
    public <T extends GuiScreen> void addDragDropHandler(Class<T> clazz, EmiDragDropHandler<T> handler) {
        EmiDragDropHandlers.fromClass.computeIfAbsent(clazz, c -> Lists.newArrayList())
            .add(handler);
    }

    @Override
    public void addGenericDragDropHandler(EmiDragDropHandler<GuiScreen> handler) {
        EmiDragDropHandlers.generic.add(handler);
    }

    @Override
    public <T extends GuiScreen> void addStackProvider(Class<T> clazz, EmiStackProvider<T> provider) {
        EmiStackProviders.fromClass.computeIfAbsent(clazz, c -> Lists.newArrayList())
            .add(provider);
    }

    @Override
    public void addGenericStackProvider(EmiStackProvider<GuiScreen> provider) {
        EmiStackProviders.generic.add(provider);
    }

    @Override
    public <T extends Container> void addRecipeHandler(Class<T> type,
        com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiRecipeHandler<T> handler) {
        EmiRecipeFiller.handlers.computeIfAbsent(type, (c) -> Lists.newArrayList())
            .add(handler);
    }

    @Override
    public void setDefaultComparison(Object key, Function<Comparison, Comparison> comparison) {
        EmiComparisonDefaults.comparisons.put(key, comparison.apply(EmiComparisonDefaults.get(key)));
    }

    @Override
    public void addAlias(EmiIngredient stack, Text text) {
        EmiStackList.registryAliases.add(new EmiAlias.Baked(Immutable.listOf(stack), Immutable.listOf(text)));
    }

    @Override
    public void addRecipeArea(Class<? extends GuiContainer> clazz, Bounds bounds, EmiRecipeCategory category) {
        EmiRecipeAreas.add(clazz, bounds, category);
    }

    @Override
    public void addStackTooltip(Function<EmiStack, List<TooltipComponent>> source) {
        EmiStackTooltips.add(source);
    }

    @Override
    public void addRecipeDecorator(EmiRecipeDecorator decorator) {
        EmiRecipes.decorators.add(decorator);
    }
}
