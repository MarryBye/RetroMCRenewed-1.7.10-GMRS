package com.marrybye.retromcrenewed.api.emi.recipe.handler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiPlayerInventory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.modules.emi.RecipeFilling;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiClient;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipeFiller;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public interface StandardRecipeHandler<T extends Container> extends EmiRecipeHandler<T> {

    /**
     * @return The slots for the recipe handler to source ingredients from.
     *         Typically this should include the player's inventory, and crafting slots.
     */
    List<Slot> getInputSources(T handler);

    /**
     * @return The slots where inputs should be placed to perform crafting.
     */
    List<Slot> getCraftingSlots(T handler);

    /**
     * @return The slots where inputs should be placed to perform crafting for a particular context.
     */
    default List<Slot> getCraftingSlots(EmiRecipe recipe, T handler) {
        return getCraftingSlots(handler);
    }

    /**
     * @return The output slot for recipe handlers that support instant interaction, like crafting tables.
     *         For handlers that have processing time, or where this concept is otherwise inapplicable, null.
     */
    default Slot getOutputSlot(T handler) {
        return null;
    }

    @Override
    default EmiPlayerInventory getInventory(GuiContainer screen) {
        return new EmiPlayerInventory(
            getInputSources((T) screen.inventorySlots).stream()
                .map(Slot::getStack)
                .map(EmiStack::of)
                .collect(Collectors.toList()));
    }

    @Override
    default boolean canCraft(EmiRecipe recipe, EmiCraftContext<T> context) {
        return context.getInventory()
            .canCraft(recipe);
    }

    @Override
    default boolean craft(EmiRecipe recipe, EmiCraftContext<T> context) {

        List<ItemStack> stacks = EmiRecipeFiller.getStacks(this, recipe, context.getScreen(), context.getAmount());
        if (stacks != null) {
            Minecraft.getMinecraft()
                .displayGuiScreen(context.getScreen());
            if (!EmiClient.onServer) {
                return EmiRecipeFiller.clientFill(this, recipe, context.getScreen(), stacks, context.getDestination());
            } else {
                EmiClient.sendFillRecipe(this, context.getScreen(), switch (context.getDestination()) {
                    case NONE -> RecipeFilling.Then.NOTHING;
                    case CURSOR -> RecipeFilling.Then.TO_MOUSE;
                    case INVENTORY -> RecipeFilling.Then.TO_INVENTORY;
                }, stacks, recipe);
            }
            return true;
        }
        return false;
    }

    @Override
    default void render(EmiRecipe recipe, EmiCraftContext<T> context, List<Widget> widgets, DrawContext draw) {
        renderMissing(recipe, context.getInventory(), widgets, draw);
    }

    public static void renderMissing(EmiRecipe recipe, EmiPlayerInventory inv, List<Widget> widgets, DrawContext draw) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        context.enableDepthTest();
        Map<EmiIngredient, Boolean> availableForCrafting = getAvailable(recipe, inv);
        for (Widget w : widgets) {
            if (w instanceof SlotWidget sw) {
                EmiIngredient stack = sw.getStack();
                Bounds bounds = sw.getBounds();
                if (sw.getRecipe() == null && availableForCrafting.containsKey(stack) && !stack.isEmpty()) {
                    if (availableForCrafting.get(stack)) {
                        // context.fill(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 0x4400FF00);
                    } else {
                        context.fill(bounds.x(), bounds.y(), bounds.width(), bounds.height(), 0x44FF0000);
                    }
                }
            }
        }
        context.resetColor();
    }

    static Map<EmiIngredient, Boolean> getAvailable(EmiRecipe recipe, EmiPlayerInventory inventory) {
        Map<EmiIngredient, Boolean> availableForCrafting = new IdentityHashMap<>();
        List<Boolean> list = inventory.getCraftAvailability(recipe);
        List<EmiIngredient> inputs = recipe.getInputs();
        if (list.size() != inputs.size()) {
            return Collections.emptyMap();
        }
        for (int i = 0; i < list.size(); i++) {
            availableForCrafting.put(inputs.get(i), list.get(i));
        }
        return availableForCrafting;
    }
}
