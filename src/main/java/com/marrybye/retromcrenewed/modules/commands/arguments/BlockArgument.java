package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.block.BlockInput;
import com.marrybye.retromcrenewed.modules.commands.block.BlockParser;

/** A block to place, or to compare with: then only what is given has to match. */
public final class BlockArgument extends ModArgument<BlockInput> {

    public static BlockInput get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, BlockInput.class);
    }

    @Override
    public BlockInput parse(StringReader reader) throws CommandSyntaxException {
        return BlockParser.parse(reader);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return BlockParser.suggest(source, context, builder);
    }
}
