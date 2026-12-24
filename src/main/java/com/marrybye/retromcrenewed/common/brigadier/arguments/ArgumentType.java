package com.marrybye.retromcrenewed.common.brigadier.arguments;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;

public interface ArgumentType<T> {

    T parse(StringReader var1) throws CommandSyntaxException;

    default <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
        return this.parse(reader);
    }

    default <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return Suggestions.empty();
    }

    default Collection<String> getExamples() {
        return Collections.emptyList();
    }
}
