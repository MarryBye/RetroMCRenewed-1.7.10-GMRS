package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;

/** What the plugins have registered. */
public final class NeiPages {

    /** Something that recipes of a page are made with. */
    private static final class Station {

        final ItemStack stack;
        final Class<?> handler;
        final String name;

        Station(ItemStack stack, Class<?> handler, String name) {
            this.stack = stack;
            this.handler = handler;
            this.name = name;
        }
    }

    private static final Map<Class<?>, String> MODS = new HashMap<>();
    private static final List<Station> STATIONS = new ArrayList<>();
    private static final Map<String, EmiRecipeCategory> CATEGORIES = new HashMap<>();

    private NeiPages() {}

    public static void onRegistered(IRecipeHandler handler) {
        MODS.putIfAbsent(handler.getClass(), NeiMods.getCurrent());
    }

    /** Either the class or the name of the page is given. */
    public static void addStation(ItemStack stack, Class<?> handler, String name) {
        if (stack != null && stack.getItem() != null) STATIONS.add(new Station(stack, handler, name));
    }

    public static void removeStation(ItemStack stack, String name) {
        STATIONS.removeIf(station -> name.equals(station.name) && ItemStack.areItemStacksEqual(station.stack, stack));
    }

    /** Either the class or the name of the page can be null. */
    public static List<ItemStack> getStations(Class<?> handler, String name) {
        List<ItemStack> found = new ArrayList<>();
        for (Station station : STATIONS)
            if (handler != null && station.handler == handler || name != null && name.equals(station.name))
                found.add(station.stack);
        return found;
    }

    static NeiPage create(IRecipeHandler handler) {
        NeiPage page = new NeiPage(handler, MODS.getOrDefault(handler.getClass(), "neiplugins"));
        List<String> names = page.getNames();
        for (Station station : STATIONS)
            if (station.handler == handler.getClass() || names.contains(station.name)) page.stations.add(station.stack);
        return page;
    }

    static void clear() {
        CATEGORIES.clear();
        CATEGORIES.put("crafting", VanillaEmiRecipeCategories.CRAFTING);
        CATEGORIES.put("crafting2x2", VanillaEmiRecipeCategories.CRAFTING);
        CATEGORIES.put("smelting", VanillaEmiRecipeCategories.SMELTING);
        CATEGORIES.put("fuel", VanillaEmiRecipeCategories.FUEL);
        CATEGORIES.put("brewing", VanillaEmiRecipeCategories.BREWING);
    }

    static void setCategory(NeiPage page, EmiRecipeCategory category) {
        for (String name : page.getNames()) CATEGORIES.putIfAbsent(name, category);
    }

    /** Null if there is none. */
    static EmiRecipeCategory getCategory(String name) {
        return CATEGORIES.get(name);
    }

    public static boolean open(String id, Object[] arguments, boolean uses) {
        if (id.equals("item") && arguments.length > 0 && arguments[0] instanceof ItemStack stack) {
            if (uses) EmiApi.displayUses(EmiStack.of(stack));
            else EmiApi.displayRecipes(EmiStack.of(stack));
            return true;
        }
        EmiRecipeCategory category = getCategory(id);
        if (category == null) return false;
        EmiApi.displayRecipeCategory(category);
        return true;
    }
}
