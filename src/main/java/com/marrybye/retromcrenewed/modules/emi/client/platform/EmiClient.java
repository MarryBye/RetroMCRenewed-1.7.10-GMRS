package com.marrybye.retromcrenewed.modules.emi.client.platform;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.StandardRecipeHandler;
import com.marrybye.retromcrenewed.modules.emi.RecipeFilling;
import com.marrybye.retromcrenewed.modules.emi.network.EmiNetwork;
import com.marrybye.retromcrenewed.modules.emi.network.FillRecipeMessage;

public class EmiClient {

    /** The server has this module as well. */
    public static boolean onServer = false;

    public static <T extends Container> void sendFillRecipe(StandardRecipeHandler<T> handler, GuiContainer screen,
        RecipeFilling.Then then, List<ItemStack> stacks, EmiRecipe recipe) {
        T screenHandler = (T) screen.inventorySlots;
        List<Slot> crafting = handler.getCraftingSlots(recipe, screenHandler);
        Slot output = handler.getOutputSlot(screenHandler);
        EmiNetwork.CHANNEL.sendToServer(
            new FillRecipeMessage(
                screenHandler,
                then,
                handler.getInputSources(screenHandler),
                crafting,
                output,
                stacks));
    }
}
