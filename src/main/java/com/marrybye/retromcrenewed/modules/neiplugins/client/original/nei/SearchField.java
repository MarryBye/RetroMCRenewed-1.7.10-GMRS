package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.function.Function;
import java.util.regex.Pattern;

import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiSearch;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.ItemFilter;

/** The search of EMI. */
public class SearchField {

    public static final SearchTokenParser searchParser = new SearchTokenParser();

    public static class SearchParserProvider implements SearchTokenParser.ISearchParserProvider {

        private final char prefix;
        private final EnumChatFormatting color;
        private final Function<String, ItemFilter> filters;

        /** The function is made for a pattern or for a text, depending on the version of Not Enough Items. */
        @SuppressWarnings("unchecked")
        public SearchParserProvider(char prefix, String name, EnumChatFormatting color, Function<?, ?> filters) {
            this.prefix = prefix;
            this.color = color;
            this.filters = (Function<String, ItemFilter>) filters;
        }

        @Override
        public ItemFilter getFilter(String text) {
            return SearchTokenParser.toFilter(this.filters, text);
        }

        @Override
        public char getPrefix() {
            return this.prefix;
        }

        @Override
        public EnumChatFormatting getHighlightedColor() {
            return this.color;
        }

        @Override
        public SearchTokenParser.SearchMode getSearchMode() {
            return SearchTokenParser.SearchMode.PREFIX;
        }
    }

    /** The field of EMI gets its keys and its focus from its own screen. */
    public boolean handleKeyPress(int key, char letter) {
        return false;
    }

    public void setFocus(boolean focus) {
        if (!focus) NeiSearch.unfocus();
    }

    public boolean focused() {
        return NeiSearch.isFocused();
    }

    public void setText(String text) {
        NeiSearch.setText(text);
    }

    public static ItemFilter getFilter(String text) {
        return searchParser.getFilter(text);
    }

    public static String getEscapedSearchText(String text) {
        return text;
    }

    public static Pattern getPattern(String text) {
        return Pattern.compile(Pattern.quote(text), Pattern.CASE_INSENSITIVE);
    }

    public String text() {
        return NeiSearch.getText();
    }

    public ItemFilter getFilter() {
        return searchParser.getFilter(this.text());
    }

    /** Whether slots are darkened that do not fit. */
    public static boolean searchInventories() {
        return false;
    }
}
