package com.marrybye.retromcrenewed.modules.emi.client.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.github.bsideup.jabel.Desugar;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeManager;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiResolutionRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;

import cpw.mods.fml.common.FMLCommonHandler;

public class RecipeDefaults {

    public final List<ResourceLocation> added = Lists.newArrayList();
    public final List<Resolution> resolutions = Lists.newArrayList();
    public final List<Tag> tags = Lists.newArrayList();

    public void add(ResourceLocation id) {
        added.add(id);
    }

    public void add(ResourceLocation id, JsonArray arr) {
        List array = new ArrayList<>(Collections.singleton(arr));
        resolutions.add(new Resolution(id, array));
    }

    public void addTag(JsonElement tag, JsonElement stack) {
        tags.add(new Tag(tag, stack));
    }

    public void remove(ResourceLocation id) {
        added.remove(id);
        resolutions.removeIf(r -> r.recipe.equals(id));
    }

    public void clear() {
        added.clear();
        resolutions.clear();
        tags.clear();
    }

    public Map<EmiIngredient, EmiRecipe> bake() {
        Map<EmiIngredient, EmiRecipe> map = Maps.newHashMap();
        if (!FMLCommonHandler.instance()
            .getSide()
            .isServer()) {
            Minecraft client = Minecraft.getMinecraft();
            if (client.theWorld == null) {
                return map;
            }
        }
        EmiRecipeManager manager = EmiApi.getRecipeManager();
        addOnlyRecipes(manager, map);
        for (ResourceLocation id : added) {
            EmiRecipe recipe = manager.getRecipe(id);
            if (recipe != null) {
                for (EmiIngredient stack : recipe.getOutputs()) {
                    map.put(stack, recipe);
                }
            }
        }
        for (Resolution r : resolutions) {
            EmiRecipe recipe = manager.getRecipe(r.recipe);
            if (recipe != null) {
                for (JsonElement el : r.stacks) {
                    EmiIngredient stack = EmiIngredientSerializer.getDeserialized(el);
                    if (!stack.isEmpty()) {
                        map.put(stack, recipe);
                    }
                }
            }
        }
        for (Tag t : tags) {
            EmiIngredient tag = EmiIngredientSerializer.getDeserialized(t.tag);
            EmiIngredient stack = EmiIngredientSerializer.getDeserialized(t.stack);
            if (!tag.isEmpty() && !stack.isEmpty()
                && stack.getEmiStacks()
                    .size() == 1
                && new HashSet<>(tag.getEmiStacks()).containsAll(stack.getEmiStacks())) {
                map.put(
                    tag,
                    new EmiResolutionRecipe(
                        tag,
                        stack.getEmiStacks()
                            .get(0)));
            }
        }
        return map;
    }

    /** Of things that are made in one way only there is nothing to choose. */
    private static void addOnlyRecipes(EmiRecipeManager manager, Map<EmiIngredient, EmiRecipe> map) {
        Map<EmiIngredient, EmiRecipe> found = Maps.newHashMap();
        for (EmiRecipe recipe : manager.getRecipes()) {
            if (!recipe.supportsRecipeTree()) continue;
            for (EmiStack output : recipe.getOutputs())
                // Null if there are several.
                found.put(output, found.containsKey(output) ? null : recipe);
        }
        for (Map.Entry<EmiIngredient, EmiRecipe> entry : found.entrySet())
            if (entry.getValue() != null && !isTakenApart(manager, entry.getKey(), entry.getValue()))
                map.put(entry.getKey(), entry.getValue());
    }

    /** Whether the recipe only undoes another one, as ingots out of their block. */
    private static boolean isTakenApart(EmiRecipeManager manager, EmiIngredient output, EmiRecipe recipe) {
        for (EmiIngredient input : recipe.getInputs())
            for (EmiStack stack : input.getEmiStacks()) for (EmiRecipe maker : manager.getRecipesByOutput(stack))
                for (EmiIngredient part : maker.getInputs()) if (part.getEmiStacks()
                    .containsAll(output.getEmiStacks())) return true;
        return false;
    }

    @Desugar
    public static record Resolution(ResourceLocation recipe, List<JsonElement> stacks) {}

    @Desugar
    public static record Tag(JsonElement tag, JsonElement stack) {}
}
