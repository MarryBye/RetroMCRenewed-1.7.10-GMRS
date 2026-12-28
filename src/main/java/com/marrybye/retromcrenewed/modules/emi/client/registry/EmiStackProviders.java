package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.EmiStackProvider;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStackInteraction;
import com.marrybye.retromcrenewed.mixins.early.emi.SlotCraftingAccessor;
import com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

public class EmiStackProviders {

    public static Map<Class<?>, List<EmiStackProvider<?>>> fromClass = Maps.newHashMap();
    public static List<EmiStackProvider<?>> generic = Lists.newArrayList();

    public static void clear() {
        fromClass.clear();
        generic.clear();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static EmiStackInteraction getStackAt(GuiScreen screen, int x, int y, boolean notClick) {
        if (fromClass.containsKey(screen.getClass())) {
            for (EmiStackProvider provider : fromClass.get(screen.getClass())) {
                EmiStackInteraction stack = provider.getStackAt(screen, x, y);
                if (!stack.isEmpty() && (notClick || stack.isClickable())) {
                    return stack;
                }
            }
        }
        for (EmiStackProvider handler : generic) {
            EmiStackInteraction stack = handler.getStackAt(screen, x, y);
            if (!stack.isEmpty() && (notClick || stack.isClickable())) {
                return stack;
            }
        }
        if (notClick && screen instanceof GuiContainerAccessor handled) {
            Slot s = handled.getTheSlot();
            if (s != null) {
                ItemStack stack = s.getStack();
                if (!ItemStacks.isEmpty(stack)) {
                    if (s instanceof SlotCrafting craf) {
                        // Emi be making assumptions
                        try {
                            InventoryCrafting inv = (InventoryCrafting) ((SlotCraftingAccessor) craf).getCraftMatrix();
                            IRecipe crafting = ProxyRecipeManager.getFirst(inv);
                            if (crafting != null) {
                                ResourceLocation id = ProxyRecipeManager.getId(crafting);
                                EmiRecipe recipe = EmiApi.getRecipeManager()
                                    .getRecipe(id);
                                if (recipe != null) {
                                    return new EmiStackInteraction(EmiStack.of(stack), recipe, false);
                                }
                            }
                        } catch (Exception e) {}
                    }
                    return new EmiStackInteraction(EmiStack.of(stack));
                }
            }
        }
        return EmiStackInteraction.EMPTY;
    }
}
