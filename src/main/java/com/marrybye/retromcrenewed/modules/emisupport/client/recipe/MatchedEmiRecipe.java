package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

/** One page for many combinations, which it shows one after the other: each ingredient together with its result. */
public class MatchedEmiRecipe extends StationEmiRecipe {

    /** A list for every slot, with as many things as there are results. Null in it is an empty slot. */
    private final List<List<ItemStack>> choices;
    private final List<ItemStack> results;
    private final int seed;

    public MatchedEmiRecipe(EmiRecipeCategory category, ResourceLocation id, List<List<ItemStack>> choices,
        List<ItemStack> results) {
        super(
            category,
            id,
            choices.stream()
                .map(MatchedEmiRecipe::all)
                .collect(Collectors.toList()),
            kinds(results));
        this.choices = choices;
        this.results = results;
        this.seed = id.hashCode();
    }

    private static List<EmiStack> kinds(List<ItemStack> stacks) {
        return stacks.stream()
            .map(EmiStack::of)
            .distinct()
            .collect(Collectors.toList());
    }

    private static EmiIngredient all(List<ItemStack> stacks) {
        return EmiIngredient.of(kinds(stacks));
    }

    /** All slots of a page get the same random numbers. */
    private EmiStack pick(List<ItemStack> stacks, Random random) {
        return EmiStack.of(stacks.get(random.nextInt(this.results.size())));
    }

    @Override
    protected SlotWidget addInput(WidgetHolder widgets, int index, int x, int y) {
        List<ItemStack> stacks = this.choices.get(index);
        return widgets.addGeneratedSlot(random -> pick(stacks, random), this.seed, x, y);
    }

    @Override
    protected SlotWidget addOutput(WidgetHolder widgets, int x, int y) {
        return widgets.addGeneratedSlot(random -> pick(this.results, random), this.seed, x, y);
    }

    /** The result depends on what is used, so nothing can be counted. */
    @Override
    public boolean supportsRecipeTree() {
        return false;
    }
}
