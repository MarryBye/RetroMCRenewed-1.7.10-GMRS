package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import io.netty.buffer.ByteBuf;

/** An argument type that the server can describe to the client, see ArgumentTypes. */
public abstract class ModArgument<T> implements ArgumentType<T> {

    @Override
    public abstract T parse(StringReader reader) throws CommandSyntaxException;

    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return builder.buildFuture();
    }

    @Override
    public final <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context,
        SuggestionsBuilder builder) {
        return suggest((SuggestionContext) context.getSource(), context, builder);
    }

    /** What the client needs in order to create the same argument. */
    protected void write(ByteBuf out) {}

    protected final boolean isValid(String text) {
        try {
            parse(new StringReader(text));
            return true;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }
}
