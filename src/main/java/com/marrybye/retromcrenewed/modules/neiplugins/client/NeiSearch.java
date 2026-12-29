package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.function.Predicate;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;
import com.marrybye.retromcrenewed.modules.emi.client.search.EmiSearch;

/** The search of EMI for mods that use the one of Not Enough Items in their own screens. */
public final class NeiSearch {

    private NeiSearch() {}

    public static String getText() {
        return EmiApi.getSearchText();
    }

    public static void setText(String text) {
        EmiApi.setSearchText(text);
    }

    public static boolean isFocused() {
        return EmiApi.isSearchFocused();
    }

    public static void unfocus() {
        EmiScreenManager.search.setFocused(false);
    }

    public static Predicate<ItemStack> compile(String text) {
        EmiSearch.CompiledQuery query = new EmiSearch.CompiledQuery(text);
        return stack -> query.isEmpty() || query.test(EmiStack.of(stack));
    }
}
