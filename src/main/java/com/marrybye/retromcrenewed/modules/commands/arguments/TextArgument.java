package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import net.minecraft.nbt.NBTBase;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.TextParser;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

/** A text with colours, events and others, see TextParser. ComponentArgument in 26.4. */
public final class TextArgument extends ModArgument<TextArgument.Component> {

    public static final class Component {

        private final NBTBase data;

        Component(NBTBase data) {
            this.data = data;
        }
    }

    private static final String EXAMPLE = "{text:\"\",translate:\"\",with:[\"\"],selector:\"\",score:{name:\"\","
        + "objective:\"\"},extra:[{text:\"\"}],color:\"\",bold:1b,italic:1b,underlined:1b,strikethrough:1b,"
        + "obfuscated:1b,insertion:\"\",click_event:{action:\"\",command:\"\",url:\"\",value:\"\"},"
        + "hover_event:{action:\"\",value:\"\"}}";

    public static IChatComponent get(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return TextParser.parse(context.getArgument(name, Component.class).data, context.getSource());
    }

    @Override
    public Component parse(StringReader reader) throws CommandSyntaxException {
        return new Component(
            new SnbtReader(reader).withMixedLists()
                .readValue());
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        SnbtReader open = new SnbtReader(reader).withMixedLists();
        try {
            open.readValue();
        } catch (CommandSyntaxException e) {
            // The text is not finished.
        }
        return NbtHints.suggest(source, context, open, builder, () -> {
            try {
                return SnbtReader.readCompound(new StringReader(EXAMPLE));
            } catch (CommandSyntaxException e) {
                throw new IllegalStateException(e);
            }
        });
    }
}
