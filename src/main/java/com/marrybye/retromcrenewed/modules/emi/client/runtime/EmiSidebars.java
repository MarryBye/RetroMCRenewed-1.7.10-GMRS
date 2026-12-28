package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.util.List;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.SidebarType;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiStackList;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;

public class EmiSidebars {

    public static List<EmiIngredient> craftables = Immutable.listOf();
    public static List<EmiIngredient> lookupHistory = Lists.newArrayList();
    public static List<EmiIngredient> craftHistory = Lists.newArrayList();

    public static List<? extends EmiIngredient> getStacks(SidebarType type) {
        return switch (type) {
            case INDEX -> EmiConfig.editMode ? EmiStackList.stacks : EmiStackList.filteredStacks;
            case CRAFTABLES -> craftables;
            case FAVORITES -> EmiFavorites.favoriteSidebar;
            case LOOKUP_HISTORY -> lookupHistory;
            case CRAFT_HISTORY -> craftHistory;
            case EMPTY -> Immutable.listOf();
            default -> Immutable.listOf();
        };
    }

    public static void lookup(EmiIngredient stack) {
        if (!stack.isEmpty()) {
            if (lookupHistory.size() >= 1 && lookupHistory.get(0)
                .equals(stack)) {
                return;
            }
            lookupHistory.remove(stack);
            lookupHistory.add(0, stack);
            EmiPersistentData.save();
            EmiScreenManager.repopulatePanels(SidebarType.LOOKUP_HISTORY);
        }
    }

    /** The player took the result out of this grid. */
    public static void craft(InventoryCrafting grid) {
        IRecipe crafting = ProxyRecipeManager.getFirst(grid);
        EmiRecipe recipe = crafting == null ? null
            : EmiApi.getRecipeManager()
                .getRecipe(ProxyRecipeManager.getId(crafting));
        if (recipe != null) {
            craft(recipe);
        }
    }

    public static void craft(EmiRecipe recipe) {
        if (!recipe.getOutputs()
            .isEmpty()) {
            if (!craftHistory.isEmpty() && EmiApi.getRecipeContext(craftHistory.get(0))
                .equals(recipe)) {
                return;
            }
            EmiIngredient stack = new EmiFavorite.Craftable(recipe);
            craftHistory.removeIf(
                i -> i instanceof EmiFavorite.Craftable c && c.getRecipe()
                    .equals(recipe));
            craftHistory.add(0, stack);
            EmiPersistentData.save();
            EmiScreenManager.repopulatePanels(SidebarType.CRAFT_HISTORY);
        }
    }

    public static void save(JsonObject json) {
        JsonArray arr = new JsonArray();
        for (int i = 0; i < 1024; i++) {
            if (i >= lookupHistory.size()) {
                break;
            }
            EmiIngredient stack = lookupHistory.get(i);
            JsonElement el = EmiIngredientSerializer.getSerialized(stack);
            if (el != null && !el.isJsonNull()) {
                arr.add(el);
            }
        }
        json.add("lookup_history", arr);

        arr = new JsonArray();
        for (int i = 0; i < 1024; i++) {
            if (i >= craftHistory.size()) {
                break;
            }
            EmiIngredient stack = craftHistory.get(i);
            EmiRecipe recipe = EmiApi.getRecipeContext(stack);
            if (recipe != null && recipe.getId() != null) {
                arr.add(
                    new JsonPrimitive(
                        recipe.getId()
                            .toString()));
            }
        }
        json.add("craft_history", arr);
    }

    public static void load(JsonObject json) {
        lookupHistory.clear();
        if (JsonHelper.hasArray(json, "lookup_history")) {
            for (JsonElement el : JsonHelper.getArray(json, "lookup_history")) {
                EmiIngredient stack = EmiIngredientSerializer.getDeserialized(el);
                if (!stack.isEmpty()) {
                    lookupHistory.add(stack);
                }
            }
        }

        craftHistory.clear();
        if (JsonHelper.hasArray(json, "craft_history")) {
            for (JsonElement el : JsonHelper.getArray(json, "craft_history")) {
                if (JsonHelper.isString(el)) {
                    String s = el.getAsString();
                    if (/* Identifier.isValid(s) */ true) { // The identifier class from retroEMI doesn't even check,
                                                            // just passes true so...
                        ResourceLocation id = EmiPort.id(s);
                        EmiRecipe recipe = EmiApi.getRecipeManager()
                            .getRecipe(id);
                        if (recipe != null) {
                            craftHistory.add(new EmiFavorite.Craftable(recipe));
                        }
                    }
                }
            }
        }
    }
}
