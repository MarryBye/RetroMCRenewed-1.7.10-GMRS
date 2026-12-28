package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.util.AbstractList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiPlayerInventory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiResolutionRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.ItemEmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.bom.ChanceMaterialCost;
import com.marrybye.retromcrenewed.modules.emi.client.bom.FlatMaterialCost;
import com.marrybye.retromcrenewed.modules.emi.client.bom.MaterialNode;

public class EmiFavorites {

    public static List<EmiFavorite> favorites = Lists.newArrayList();
    public static List<EmiFavorite.Synthetic> syntheticFavorites = Lists.newArrayList();
    public static List<EmiFavorite> favoriteSidebar = new CompoundList<>(favorites, syntheticFavorites);

    public static JsonArray save() {
        JsonArray arr = new JsonArray();
        for (EmiFavorite fav : favorites) {
            JsonElement stack = EmiIngredientSerializer.getSerialized(fav.getStack());
            if (stack != null) {
                JsonObject obj = new JsonObject();
                obj.add("stack", stack);
                if (fav.getRecipe() != null && fav.getRecipe()
                    .getId() != null) {
                    obj.addProperty(
                        "recipe",
                        fav.getRecipe()
                            .getId()
                            .toString());
                }
                arr.add(obj);
            }
        }
        return arr;
    }

    public static void load(JsonArray arr) {
        favorites.clear();
        for (JsonElement el : arr) {
            if (el.isJsonObject()) {
                JsonObject json = el.getAsJsonObject();
                EmiRecipe recipe = null;
                if (JsonHelper.hasString(json, "recipe")) {
                    recipe = EmiApi.getRecipeManager()
                        .getRecipe(EmiPort.id(JsonHelper.getString(json, "recipe")));
                }
                if (JsonHelper.hasElement(json, "stack")) {
                    EmiIngredient ingredient = EmiIngredientSerializer.getDeserialized(json.get("stack"));
                    if (ingredient.isEmpty()) {
                        continue;
                    }
                    if (ingredient instanceof EmiStack es) {
                        ingredient = es.copy();
                    }
                    favorites.add(new EmiFavorite(ingredient, recipe));
                }
            }
        }
    }

    public static boolean canFavorite(EmiIngredient stack, EmiRecipe recipe) {
        stack = EmiIngredientSerializer.getDeserialized(EmiIngredientSerializer.getSerialized(stack));
        if (stack.isEmpty()) {
            return false;
        }
        if (recipe != null) {
            return recipe.getId() != null;
        }
        return true;
    }

    private static int indexOf(EmiIngredient stack) {
        for (int i = 0; i < favorites.size(); i++) {
            if (favorites.get(i)
                .strictEquals(stack)
                && favorites.get(i)
                    .getRecipe() == EmiApi.getRecipeContext(stack)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean removeFavorite(EmiIngredient stack) {
        int index = indexOf(stack);
        if (index != -1) {
            favorites.remove(index);
            return true;
        }
        return false;
    }

    public static void addFavorite(EmiIngredient stack) {
        addFavorite(stack, null);
    }

    public static void addFavoriteAt(EmiIngredient stack, int offset) {
        if (stack instanceof EmiFavorite.Synthetic) {
            return;
        }
        if (stack instanceof EmiFavorite.Craftable craftable) {
            stack = craftable.stack;
        }
        EmiFavorite favorite;
        if (stack instanceof EmiFavorite fav) {
            int original = indexOf(stack);
            if (original != -1) {
                if (original < offset) {
                    offset--;
                }
                favorites.remove(original);
            }
            favorite = fav;
        } else {
            stack = EmiIngredientSerializer.getDeserialized(EmiIngredientSerializer.getSerialized(stack));
            if (stack.isEmpty()) {
                return;
            }
            for (int i = 0; i < favorites.size(); i++) {
                EmiFavorite fav = favorites.get(i);
                if (fav.getRecipe() == null && fav.strictEquals(stack)) {
                    favorites.remove(i--);
                }
            }
            favorite = new EmiFavorite(stack, null);
        }
        if (offset < 0) {
            offset = 0;
        }
        if (offset >= favorites.size()) {
            favorites.add(favorite);
        } else {
            favorites.add(offset, favorite);
        }
        EmiPersistentData.save();
    }

    public static void addFavorite(EmiIngredient stack, EmiRecipe context) {
        if (stack instanceof EmiFavorite.Synthetic) {
            return;
        }
        if (stack instanceof EmiFavorite.Craftable craftable) {
            stack = craftable.stack;
        }
        if (stack instanceof EmiFavorite f) {
            if (!removeFavorite(f)) {
                favorites.add(f);
            }
        } else {
            stack = EmiIngredientSerializer.getDeserialized(EmiIngredientSerializer.getSerialized(stack));
            if (stack instanceof EmiStack es && context != null && context.getId() != null) {
                es = es.copy();
                if (es instanceof ItemEmiStack ies) {
                    ies.getItemStack().stackSize = 1;
                }
                if (!es.isEmpty()) {
                    for (int i = 0; i < favorites.size(); i++) {
                        EmiFavorite fav = favorites.get(i);
                        if (fav.getRecipe() == context && fav.strictEquals(es)) {
                            return;
                        }
                    }
                    favorites.add(new EmiFavorite(es, context));
                }
            } else {
                if (stack.isEmpty()) {
                    return;
                }
                for (int i = 0; i < favorites.size(); i++) {
                    EmiFavorite fav = favorites.get(i);
                    if (fav.getRecipe() == null && fav.strictEquals(stack)) {
                        return;
                    }
                }
                favorites.add(new EmiFavorite(stack, null));
            }
        }
        EmiPersistentData.save();
    }

    public static void updateSynthetic(EmiPlayerInventory inv) {
        syntheticFavorites.clear();
        if (BoM.tree != null && BoM.craftingMode) {
            BoM.tree.calculateCost();
            Map<EmiIngredient, FlatMaterialCost> originalCosts = Maps.newHashMap(BoM.tree.cost.costs);
            Map<EmiIngredient, ChanceMaterialCost> chancedCosts = Maps.newHashMap(BoM.tree.cost.chanceCosts);
            Map<EmiRecipe, Long> originalBatches = new LinkedHashMap<>();
            Map<EmiRecipe, Long> originalAmounts = new LinkedHashMap<>();
            EmiPlayerInventory emptyInventory = new EmiPlayerInventory(Immutable.listOf());
            emptyInventory.inventory.clear();
            BoM.tree.calculateProgress(emptyInventory);
            countRecipes(originalBatches, originalAmounts, BoM.tree.goal);
            BoM.tree.calculateProgress(inv);
            Map<EmiRecipe, Long> batches = new LinkedHashMap<>();
            Map<EmiRecipe, Long> amounts = new LinkedHashMap<>();
            countRecipes(batches, amounts, BoM.tree.goal);
            boolean hasSomething = false;
            for (Map.Entry<EmiRecipe, Long> entry : batches.entrySet()) {
                EmiRecipe recipe = entry.getKey();
                long amount = amounts.getOrDefault(recipe, 0L);
                long batch = entry.getValue();
                if (amount == 0) {
                    continue;
                }
                hasSomething = true;
                int state = 0;
                if (inv.canCraft(recipe, batch)) {
                    state = 2;
                } else if (inv.canCraft(recipe)) {
                    state = 1;
                }
                syntheticFavorites.add(
                    new EmiFavorite.Synthetic(
                        recipe,
                        batch,
                        amount,
                        originalAmounts.getOrDefault(recipe, amount),
                        state));
            }
            if (!hasSomething) {
                BoM.craftingMode = false;
            } else {
                for (FlatMaterialCost cost : BoM.tree.cost.costs.values()) {
                    if (cost.amount > 0) {
                        syntheticFavorites.add(
                            new EmiFavorite.Synthetic(
                                cost.ingredient,
                                cost.amount,
                                originalCosts.getOrDefault(cost.ingredient, cost).amount));
                    }
                }
                for (ChanceMaterialCost cost : BoM.tree.cost.chanceCosts.values()) {
                    if (cost.getEffectiveAmount() > 0) {
                        long needed = cost.getEffectiveAmount();
                        if (chancedCosts.containsKey(cost.ingredient)) {
                            ChanceMaterialCost original = chancedCosts.get(cost.ingredient);
                            long done = (long) Math.ceil(original.amount * original.chance - cost.amount * cost.chance);
                            needed = original.getEffectiveAmount() - done;
                        }
                        if (needed > 0) {
                            syntheticFavorites.add(new EmiFavorite.Synthetic(cost.ingredient, needed, needed));
                        }
                    }
                }
            }
        }
    }

    public static void countRecipes(Map<EmiRecipe, Long> batches, Map<EmiRecipe, Long> amounts, MaterialNode node) {
        if (node.recipe instanceof EmiResolutionRecipe recipe) {
            countRecipes(batches, amounts, node.children.get(0));
            return;
        }
        // Include empty costs for proper sorting
        if (node.recipe != null) {
            long amount = node.neededBatches;
            if (batches.containsKey(node.recipe)) {
                // Remove?
                amount += batches.get(node.recipe);
                batches.remove(node.recipe);
            }
            batches.put(node.recipe, amount);
            amount = node.totalNeeded;
            if (amounts.containsKey(node.recipe)) {
                // Remove?
                amount += amounts.get(node.recipe);
                amounts.remove(node.recipe);
            }
            amounts.put(node.recipe, amount);
            for (MaterialNode child : node.children) {
                countRecipes(batches, amounts, child);
            }
        }
    }

    private static class CompoundList<T> extends AbstractList<T> {

        private List<? extends T> a, b;

        public CompoundList(List<? extends T> a, List<? extends T> b) {
            this.a = a;
            this.b = b;
        }

        @Override
        public T get(int index) {
            if (index >= a.size()) {
                return b.get(index - a.size());
            }
            return a.get(index);
        }

        @Override
        public int size() {
            return a.size() + b.size();
        }
    }
}
