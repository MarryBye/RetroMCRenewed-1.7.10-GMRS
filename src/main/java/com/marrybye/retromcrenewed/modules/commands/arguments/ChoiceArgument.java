package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.EntityAnchor;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

/** One of some fixed words: colours, slots, operations and others. */
public final class ChoiceArgument extends ModArgument<String> {

    private final String errorKey;
    private final List<String> choices;

    public ChoiceArgument(String errorKey, String... choices) {
        this(errorKey, Arrays.asList(choices));
    }

    public ChoiceArgument(String errorKey, List<String> choices) {
        this.errorKey = errorKey;
        this.choices = choices;
    }

    public static ChoiceArgument anchor() {
        return new ChoiceArgument("argument.anchor.invalid", "feet", "eyes");
    }

    public static EntityAnchor getAnchor(CommandContext<CommandSource> context, String name) {
        return "eyes".equals(context.getArgument(name, String.class)) ? EntityAnchor.EYES : EntityAnchor.FEET;
    }

    static ChoiceArgument read(ByteBuf in) {
        String key = ByteBufUtils.readUTF8String(in);
        String[] choices = new String[in.readShort()];
        for (int i = 0; i < choices.length; i++) choices[i] = ByteBufUtils.readUTF8String(in);
        return new ChoiceArgument(key, choices);
    }

    @Override
    protected void write(ByteBuf out) {
        ByteBufUtils.writeUTF8String(out, this.errorKey);
        out.writeShort(this.choices.size());
        for (String choice : this.choices) ByteBufUtils.writeUTF8String(out, choice);
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') reader.skip();
        String word = reader.getString()
            .substring(start, reader.getCursor());
        if (this.choices.contains(word)) return word;
        reader.setCursor(start);
        throw new CommandSyntaxException(
            Errors.dynamic(this.errorKey),
            Texts.message(this.errorKey, word),
            reader.getString(),
            start);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return Suggest.strings(this.choices, builder);
    }
}
