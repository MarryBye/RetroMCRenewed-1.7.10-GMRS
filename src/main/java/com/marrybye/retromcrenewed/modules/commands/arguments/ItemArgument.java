package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.item.ItemInput;
import com.marrybye.retromcrenewed.modules.commands.item.ItemParser;

public final class ItemArgument extends ModArgument<ItemInput> {

    public static ItemInput get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, ItemInput.class);
    }

    @Override
    public ItemInput parse(StringReader reader) throws CommandSyntaxException {
        return ItemParser.parse(reader);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return ItemParser.suggest(source, context, builder, false);
    }
}
