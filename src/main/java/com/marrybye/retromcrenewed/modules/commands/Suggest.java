package com.marrybye.retromcrenewed.modules.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import com.google.common.base.CharMatcher;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.registry.Ids;

/** Filters suggestions by what is already typed, like the static methods of SuggestionContext in 26.4. */
public final class Suggest {

    private static final CharMatcher SPLITTERS = CharMatcher.anyOf("._/");

    private Suggest() {}

    public static CompletableFuture<Suggestions> strings(Iterable<String> values, SuggestionsBuilder builder) {
        String typed = lower(builder.getRemaining());
        for (String value : values) {
            if (matches(typed, lower(value))) builder.suggest(value);
        }
        return builder.buildFuture();
    }

    public static CompletableFuture<Suggestions> strings(SuggestionsBuilder builder, String... values) {
        return strings(Arrays.asList(values), builder);
    }

    /** Names of the form namespace:path. Without a namespace, what is typed may belong to either part. */
    public static CompletableFuture<Suggestions> ids(Iterable<String> ids, SuggestionsBuilder builder) {
        return ids(ids, builder, "", "");
    }

    public static CompletableFuture<Suggestions> ids(Iterable<String> ids, SuggestionsBuilder builder, String prefix,
        String suffix) {
        String typed = lower(builder.getRemaining());
        if (!typed.isEmpty() && !prefix.isEmpty()) {
            if (!typed.startsWith(prefix)) return builder.buildFuture();
            typed = typed.substring(prefix.length());
        }
        if (typed.startsWith("\"")) typed = typed.substring(1);
        for (String id : ids) {
            if (matchesId(typed, lower(id))) builder.suggest(prefix + Ids.quoteIfRequired(id) + suffix);
        }
        return builder.buildFuture();
    }

    public static boolean matchesId(String typed, String id) {
        int colon = id.indexOf(':');
        if (typed.indexOf(':') >= 0 || colon < 0) return matches(typed, id);
        return matches(typed, id.substring(0, colon)) || matches(typed, id.substring(colon + 1));
    }

    public static boolean matches(String typed, String value) {
        int index = 0;
        while (!value.startsWith(typed, index)) {
            int splitter = SPLITTERS.indexIn(value, index);
            if (splitter < 0) return false;
            index = splitter + 1;
        }
        return true;
    }

    public static CompletableFuture<Suggestions> coordinates(String typed,
        Collection<SuggestionContext.TextCoordinates> all, SuggestionsBuilder builder, Predicate<String> validator) {
        List<String> result = new ArrayList<>();
        String[] fields = typed.isEmpty() ? new String[0] : typed.split(" ");
        for (SuggestionContext.TextCoordinates place : all) {
            String x = fields.length > 0 ? fields[0] : place.x;
            String y = fields.length > 1 ? fields[1] : place.y;
            String full = x + " " + y + " " + place.z;
            if (fields.length > 2 || !validator.test(full)) continue;
            if (fields.length == 0) result.add(x);
            if (fields.length <= 1) result.add(x + " " + y);
            result.add(full);
        }
        return strings(result, builder);
    }

    public static CompletableFuture<Suggestions> coordinatesXZ(String typed,
        Collection<SuggestionContext.TextCoordinates> all, SuggestionsBuilder builder, Predicate<String> validator) {
        List<String> result = new ArrayList<>();
        String[] fields = typed.isEmpty() ? new String[0] : typed.split(" ");
        for (SuggestionContext.TextCoordinates place : all) {
            String x = fields.length > 0 ? fields[0] : place.x;
            String full = x + " " + place.z;
            if (fields.length > 1 || !validator.test(full)) continue;
            if (fields.length == 0) result.add(x);
            result.add(full);
        }
        return strings(result, builder);
    }

    private static String lower(String text) {
        return text.toLowerCase(Locale.ROOT);
    }
}
