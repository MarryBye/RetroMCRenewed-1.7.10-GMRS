package com.marrybye.retromcrenewed.modules.emisupport.client.handler;

import java.util.List;
import java.util.function.BiPredicate;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiCraftContext;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.StandardRecipeHandler;

/** Puts the ingredients into a station whose first slots are for them, followed by the result and the inventory. */
public class StationHandler<T extends Container> implements StandardRecipeHandler<T> {

    private static final int INVENTORY = 36;

    private final BiPredicate<T, EmiRecipeCategory> fits;
    private final int inputs;
    /** Whether the result is there at once and not only after some time. */
    private final boolean isInstant;
    private final EmiRecipeCategory[] categories;

    public StationHandler(int inputs, boolean isInstant, EmiRecipeCategory... categories) {
        this(inputs, isInstant, (container, category) -> true, categories);
    }

    /** @param fits for containers that several stations share */
    public StationHandler(int inputs, boolean isInstant, BiPredicate<T, EmiRecipeCategory> fits,
        EmiRecipeCategory... categories) {
        this.inputs = inputs;
        this.isInstant = isInstant;
        this.fits = fits;
        this.categories = categories;
    }

    @SuppressWarnings("unchecked")
    private static List<Slot> slots(Container container) {
        return container.inventorySlots;
    }

    @Override
    public List<Slot> getInputSources(T container) {
        List<Slot> all = slots(container);
        List<Slot> sources = new java.util.ArrayList<>(all.subList(0, this.inputs));
        sources.addAll(all.subList(all.size() - INVENTORY, all.size()));
        return sources;
    }

    @Override
    public List<Slot> getCraftingSlots(T container) {
        return slots(container).subList(0, this.inputs);
    }

    @Override
    public Slot getOutputSlot(T container) {
        return this.isInstant ? slots(container).get(this.inputs) : null;
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        for (EmiRecipeCategory category : this.categories) if (recipe.getCategory() == category) return true;
        return false;
    }

    @Override
    public boolean canCraft(EmiRecipe recipe, EmiCraftContext<T> context) {
        return this.fits.test(context.getScreenHandler(), recipe.getCategory())
            && StandardRecipeHandler.super.canCraft(recipe, context);
    }
}
