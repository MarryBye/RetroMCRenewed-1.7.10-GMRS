package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.item.ItemParser;

public final class ItemPredicateArgument extends ModArgument<Predicate<ItemStack>> {

    @SuppressWarnings("unchecked")
    public static Predicate<ItemStack> get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, Predicate.class);
    }

    @Override
    public Predicate<ItemStack> parse(StringReader reader) throws CommandSyntaxException {
        return ItemParser.parsePredicate(reader);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return ItemParser.suggest(source, context, builder, true);
    }
}
