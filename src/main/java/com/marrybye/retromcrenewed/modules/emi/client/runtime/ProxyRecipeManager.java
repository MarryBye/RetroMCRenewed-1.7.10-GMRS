package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.util.SyntheticIdentifier;

public class ProxyRecipeManager {

    private static final Minecraft client = Minecraft.getMinecraft();
    private static Map<IRecipe, ResourceLocation> recipeIds = Immutable.mapOf();

    public static boolean isAvailable() {
        return getRaw() != null;
    }

    public static CraftingManager getRaw() {
        World world = client.theWorld;
        if (world == null) {
            return null;
        }
        return CraftingManager.getInstance();
    }

    public static ResourceLocation getId(IRecipe recipe) {
        return recipeIds.get(recipe);
    }

    public static boolean hasId(ResourceLocation id) {
        return recipeIds.containsValue(id);
    }

    public static IRecipe getRecipe(ResourceLocation id) {
        IRecipe recipe = getRecipeEntry(id);
        if (recipe == null) {
            return null;
        }
        return recipe;
    }

    public static IRecipe getRecipeEntry(ResourceLocation id) {
        CraftingManager raw = getRaw();
        if (raw == null || id == null) {
            return null;
        }
        for (Map.Entry<IRecipe, ResourceLocation> entry : recipeIds.entrySet()) {
            if (id.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static Stream<IRecipe> streamMatches(InventoryCrafting inventory) {
        CraftingManager raw = getRaw();
        if (raw == null) {
            return Stream.empty();
        }
        return ((List<IRecipe>) raw.getRecipeList()).stream()
            .filter(recipe -> recipe.matches(inventory, client.theWorld));
    }

    public static List<IRecipe> getMatches(InventoryCrafting inventory) {
        return streamMatches(inventory).collect(Collectors.toList());
    }

    public static IRecipe getFirst(InventoryCrafting inventory) {
        CraftingManager raw = getRaw();
        if (raw == null) {
            return null;
        }
        return ((List<IRecipe>) raw.getRecipeList()).stream()
            .filter(recipe -> recipe.matches(inventory, client.theWorld))
            .findFirst()
            .orElse(null);
    }

    public static void bakeIds() {
        CraftingManager raw = getRaw();
        if (raw == null) {
            return;
        }
        recipeIds = new IdentityHashMap<>();
        for (IRecipe recipe : (List<IRecipe>) raw.getRecipeList()) {
            recipeIds.put(recipe, SyntheticIdentifier.generateId(recipe));
        }
    }
}
