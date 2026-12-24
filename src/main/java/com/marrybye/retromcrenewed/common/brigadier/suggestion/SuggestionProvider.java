package com.marrybye.retromcrenewed.common.brigadier.suggestion;

import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface SuggestionProvider<S> {

    CompletableFuture<Suggestions> getSuggestions(CommandContext<S> var1, SuggestionsBuilder var2)
        throws CommandSyntaxException;
}
