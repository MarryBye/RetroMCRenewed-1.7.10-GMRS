package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.world.WorldSettings;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

public final class GameModeArgument extends ModArgument<WorldSettings.GameType> {

    private static final DynamicCommandExceptionType ERROR_INVALID = Errors.dynamic("argument.gamemode.invalid");

    public static WorldSettings.GameType get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, WorldSettings.GameType.class);
    }

    public static List<String> names() {
        List<String> names = new ArrayList<>();
        for (WorldSettings.GameType mode : WorldSettings.GameType.values()) {
            if (mode != WorldSettings.GameType.NOT_SET) names.add(mode.getName());
        }
        return names;
    }

    public static WorldSettings.GameType byName(String name) {
        for (WorldSettings.GameType mode : WorldSettings.GameType.values()) {
            if (mode != WorldSettings.GameType.NOT_SET && mode.getName()
                .equals(name)) return mode;
        }
        return null;
    }

    /** The numbers and letters of 1.7.10 still work, but are not suggested. */
    private static WorldSettings.GameType byOldName(String name) {
        for (WorldSettings.GameType mode : WorldSettings.GameType.values()) {
            if (mode == WorldSettings.GameType.NOT_SET) continue;
            if (name.equals(String.valueOf(mode.getID())) || name.equals(
                mode.getName()
                    .substring(0, 1)))
                return mode;
        }
        return null;
    }

    @Override
    public WorldSettings.GameType parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        WorldSettings.GameType mode = byName(name);
        if (mode == null) mode = byOldName(name);
        if (mode == null) throw ERROR_INVALID.createWithContext(reader, name);
        return mode;
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return Suggest.strings(names(), builder);
    }
}
