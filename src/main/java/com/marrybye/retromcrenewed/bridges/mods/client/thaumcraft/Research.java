package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.common.compat.Reading;

/** The researches of Thaumcraft and of its addons. */
final class Research {

    private static final String CATEGORIES = "thaumcraft.api.research.ResearchCategories";
    private static final String KNOWLEDGE = "thaumcraft.api.ThaumcraftApiHelper";

    private static Map<String, EmiRecipe> pages = Collections.emptyMap();

    private Research() {}

    static List<Object> getAll() {
        Map<String, Object> categories = Reading.getStatic(CATEGORIES, "researchCategories");
        List<Object> all = new ArrayList<>();
        for (Object category : categories.values()) all.addAll(
            Reading.<Map<String, Object>>get(category, "research")
                .values());
        return all;
    }

    static Object find(String key) {
        return Reading.callStatic(CATEGORIES, "getResearch", key);
    }

    static boolean exists(String key) {
        return find(key) != null;
    }

    static String getName(String key) {
        Object research = find(key);
        return research == null ? key : Reading.call(research, "getName");
    }

    static String getCategory(Object research) {
        return Reading.callStatic(CATEGORIES, "getCategoryName", Reading.<String>get(research, "category"));
    }

    static boolean isKnown(String key) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player != null
            && Reading.<Boolean>callStatic(KNOWLEDGE, "isResearchComplete", player.getCommandSenderName(), key);
    }

    static boolean is(Object research, String property) {
        return Reading.<Boolean>call(research, "is" + property);
    }

    /** The recipes that its pages show, whatever kind they are. */
    static List<Object> getRecipes(Object research) {
        List<Object> recipes = new ArrayList<>();
        Object[] shown = Reading.call(research, "getPages");
        if (shown == null) return recipes;
        for (Object page : shown) {
            Object recipe = page == null ? null : Reading.get(page, "recipe");
            if (recipe instanceof Object[]several) Collections.addAll(recipes, several);
            else if (recipe != null) recipes.add(recipe);
        }
        return recipes;
    }

    /** Things that a player has to examine first. */
    static List<ItemStack> getItemTriggers(Object research) {
        List<ItemStack> items = new ArrayList<>();
        ItemStack[] triggers = Reading.call(research, "getItemTriggers");
        if (triggers != null) for (ItemStack stack : triggers) if (stack != null) items.add(stack);
        return items;
    }

    static List<String> getEntityTriggers(Object research) {
        List<String> names = new ArrayList<>();
        String[] triggers = Reading.call(research, "getEntityTriggers");
        if (triggers != null)
            for (String name : triggers) names.add(StatCollector.translateToLocal("entity." + name + ".name"));
        return names;
    }

    static List<AspectStack> getAspectTriggers(Object research) {
        List<AspectStack> aspects = new ArrayList<>();
        Object[] triggers = Reading.call(research, "getAspectTriggers");
        if (triggers != null)
            for (Object aspect : triggers) if (aspect != null) aspects.add(new AspectStack(aspect, 1));
        return aspects;
    }

    static List<String> getParents(Object research) {
        List<String> parents = new ArrayList<>();
        for (String field : new String[] { "parents", "parentsHidden" }) {
            String[] keys = Reading.get(research, field);
            if (keys != null) for (String key : keys) if (exists(key) && !parents.contains(key)) parents.add(key);
        }
        return parents;
    }

    static void setPages(Map<String, EmiRecipe> all) {
        pages = new HashMap<>(all);
    }

    static EmiRecipe getPage(String key) {
        return pages.get(key);
    }
}
