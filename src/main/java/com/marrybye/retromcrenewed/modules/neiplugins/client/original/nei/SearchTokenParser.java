package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiSearch;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.ItemFilter;

/** Mods look for items as the player does, so EMI answers. */
public class SearchTokenParser {

    /** When something is searched without its sign. */
    public enum SearchMode {
        ALWAYS,
        PREFIX,
        NEVER
    }

    /** A sign before a word that looks for something else than names. EMI has its own. */
    public interface ISearchParserProvider {

        ItemFilter getFilter(String text);

        char getPrefix();

        EnumChatFormatting getHighlightedColor();

        SearchMode getSearchMode();
    }

    public ItemFilter getFilter(String text) {
        return NeiSearch.compile(text)::test;
    }

    public ItemFilter getFilter(String text, boolean isUsual) {
        return this.getFilter(text);
    }

    public void clearCache() {}

    public char getRedefinedPrefix(char prefix) {
        return prefix;
    }

    /** The names of the interface that plugins give as a function. */
    static ItemFilter toFilter(Function<String, ItemFilter> filters, String text) {
        ItemFilter filter = filters.apply(text);
        return filter == null ? (ItemStack stack) -> false : filter;
    }
}
