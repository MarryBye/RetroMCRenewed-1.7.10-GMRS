package com.marrybye.retromcrenewed.modules.emi.client.handler;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.StandardRecipeHandler;
import com.marrybye.retromcrenewed.mixins.early.emi.InventoryCraftingAccessor;

public class CoercedRecipeHandler<T extends Container> implements StandardRecipeHandler<T> {

    private SlotCrafting output;
    private InventoryCrafting inv;

    public CoercedRecipeHandler(SlotCrafting output, InventoryCrafting crafting) {
        this.output = output;
        this.inv = crafting;
    }

    @Override
    public Slot getOutputSlot(Container handler) {
        return output;
    }

    @Override
    public List<Slot> getInputSources(Container handler) {
        Minecraft client = Minecraft.getMinecraft();
        List<Slot> slots = Lists.newArrayList();
        if (output != null) {
            for (Slot slot : (List<Slot>) handler.inventorySlots) {
                if (slot.canTakeStack(client.thePlayer) && slot != output) {
                    slots.add(slot);
                }
            }
        }
        return slots;
    }

    @Override
    public List<Slot> getCraftingSlots(Container handler) {
        List<Slot> slots = Lists.newArrayList();
        int width = ((InventoryCraftingAccessor) inv).getWidth();
        int height = inv.getSizeInventory() / width;
        for (int i = 0; i < 9; i++) {
            slots.add(null);
        }
        for (Slot slot : handler.inventorySlots) { // Something about this is broken, not sure what
            if (slot.inventory == inv && slot.getSlotIndex() < width * height && slot.getSlotIndex() >= 0) {
                int index = slot.getSlotIndex();
                index = index * 3 / width;
                slots.set(index, slot);
            }
        }
        return slots;
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        if (recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING && recipe.supportsRecipeTree()) {
            if (recipe instanceof EmiCraftingRecipe crafting) {
                int width = ((InventoryCraftingAccessor) inv).getWidth();
                int height = inv.getSizeInventory() / width;
                return crafting.canFit(width, height);
            }
            return true;
        }
        return false;
    }
}
