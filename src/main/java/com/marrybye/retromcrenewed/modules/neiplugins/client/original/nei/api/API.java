package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPages;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.OffsetPositioner;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.SearchTokenParser;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.config.Option;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiCraftingRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiUsageRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.ICraftingHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IUsageHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.RecipeInfo;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.StackInfo;

public class API {

    /** Read by our side. */
    public static final List<INEIGuiHandler> guiHandlers = new ArrayList<>();
    /** Other names of items in the search, read by our side. */
    public static final Map<ItemStack, String[]> aliases = new LinkedHashMap<>();

    public static void registerRecipeHandler(ICraftingHandler handler) {
        NeiPages.onRegistered(handler);
        GuiCraftingRecipe.registerRecipeHandler(handler);
    }

    public static void registerUsageHandler(IUsageHandler handler) {
        NeiPages.onRegistered(handler);
        GuiUsageRecipe.registerUsageHandler(handler);
    }

    public static void registerGuiOverlay(Class<? extends GuiContainer> classz, String ident) {
        registerGuiOverlay(classz, ident, 5, 11);
    }

    public static void registerGuiOverlay(Class<? extends GuiContainer> classz, String ident, int x, int y) {
        registerGuiOverlay(classz, ident, new OffsetPositioner(x, y));
    }

    public static void registerGuiOverlay(Class<? extends GuiContainer> classz, String ident,
        IStackPositioner positioner) {
        RecipeInfo.registerGuiOverlay(classz, ident, positioner);
    }

    public static void registerGuiOverlayHandler(Class<? extends GuiContainer> classz, IOverlayHandler handler,
        String ident) {
        RecipeInfo.registerOverlayHandler(classz, handler, ident);
    }

    public static void setGuiOffset(Class<? extends GuiContainer> classz, int x, int y) {
        RecipeInfo.setGuiOffset(classz, x, y);
    }

    public static void registerNEIGuiHandler(INEIGuiHandler handler) {
        guiHandlers.add(handler);
    }

    /** Hides the items with a certain name, like {@code Baubles:Ring}. */
    public static void hideItem(String name) {
        if (Item.itemRegistry.getObject(name) instanceof Item item)
            hideItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
    }

    public static void hideItem(ItemStack item) {
        if (item != null && item.getItem() != null) ItemInfo.hidden.add(item);
    }

    public static void addItemListEntry(ItemStack item) {
        if (item != null && item.getItem() != null) ItemInfo.added.add(item);
    }

    public static void setItemListEntries(Item item, Iterable<ItemStack> items) {
        List<ItemStack> list = new ArrayList<>();
        if (items != null) items.forEach(list::add);
        ItemInfo.replaced.put(item, list);
    }

    public static void addItemVariant(Item item, ItemStack variant) {
        addItemListEntry(variant);
    }

    public static void addRecipeCatalyst(ItemStack stack, IRecipeHandler handler) {
        NeiPages.addStation(stack, handler.getClass(), null);
    }

    public static void addRecipeCatalyst(ItemStack stack, IRecipeHandler handler, int priority) {
        addRecipeCatalyst(stack, handler);
    }

    public static void addRecipeCatalyst(ItemStack stack, String ident) {
        NeiPages.addStation(stack, null, ident);
    }

    public static void addRecipeCatalyst(ItemStack stack, String ident, int priority) {
        addRecipeCatalyst(stack, ident);
    }

    public static void addRecipeCatalyst(ItemStack stack, Class<? extends IRecipeHandler> handler) {
        NeiPages.addStation(stack, handler, null);
    }

    public static void addRecipeCatalyst(List<ItemStack> stacks, Class<? extends IRecipeHandler> handler) {
        for (ItemStack stack : stacks) addRecipeCatalyst(stack, handler);
    }

    public static void addRecipeCatalyst(List<ItemStack> stacks, String ident) {
        for (ItemStack stack : stacks) addRecipeCatalyst(stack, ident);
    }

    public static void removeRecipeCatalyst(ItemStack stack, String ident) {
        NeiPages.removeStation(stack, ident);
    }

    public static void setAliases(ItemStack stack, String... names) {
        if (stack != null && stack.getItem() != null) aliases.put(stack, names);
    }

    public static void registerStackStringifyHandler(IStackStringifyHandler handler) {
        StackInfo.stackStringifyHandlers.add(handler);
    }

    // What follows changes only the panels of Not Enough Items, which are not there.

    public static void setOverrideName(ItemStack item, String name) {}

    public static void registerBookmarkContainerHandler(Class<? extends GuiContainer> gui,
        IBookmarkContainerHandler handler) {}

    public static void addKeyBind(String ident, int defaultKey) {}

    public static void addHashBind(String ident, int defaultKey) {}

    public static void registerHighlightIdentifier(Block block, IHighlightHandler handler) {}

    public static void registerHighlightHandler(IHighlightHandler handler, ItemInfo.Layout... layouts) {}

    public static void addFastTransferExemptSlot(Class<? extends Slot> slotClass) {}

    public static void addItemFilter(ItemFilter.ItemFilterProvider provider) {}

    public static void addSubset(String name, ItemFilter filter) {}

    public static void addSubset(String name, Iterable<ItemStack> items) {}

    public static void addOption(Option option) {}

    public static void addSearchProvider(SearchTokenParser.ISearchParserProvider provider) {}

    public static void registerFluidRenderer(Fluid fluid, IFluidRenderer renderer) {}

    public static void registerRecipeOutputMatcher(IRecipeOutputMatcher.Provider matcher) {}
}
