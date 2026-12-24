package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import io.netty.buffer.ByteBuf;

/** A time in days, seconds or ticks. */
public final class TimeArgument extends ModArgument<Integer> {

    private static final SimpleCommandExceptionType ERROR_UNIT = Errors.simple("argument.time.invalid_unit");
    private static final Dynamic2CommandExceptionType ERROR_TOO_LOW = Errors
        .dynamic2("argument.time.tick_count_too_low");

    private final int minimum;

    public TimeArgument(int minimum) {
        this.minimum = minimum;
    }

    static TimeArgument read(ByteBuf in) {
        return new TimeArgument(in.readInt());
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeInt(this.minimum);
    }

    @Override
    public Integer parse(StringReader reader) throws CommandSyntaxException {
        double value = reader.readDouble();
        int factor = switch (reader.readUnquotedString()) {
            case "d" -> 24000;
            case "s" -> 20;
            case "t", "" -> 1;
            default -> 0;
        };
        if (factor == 0) throw ERROR_UNIT.createWithContext(reader);
        long ticks = Math.round(value * factor);
        if (ticks < this.minimum) throw ERROR_TOO_LOW.createWithContext(reader, this.minimum, ticks);
        return (int) Math.min(ticks, Integer.MAX_VALUE);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        StringReader reader = new StringReader(builder.getRemaining());
        try {
            reader.readFloat();
        } catch (CommandSyntaxException e) {
            return builder.buildFuture();
        }
        return Suggest.strings(builder.createOffset(builder.getStart() + reader.getCursor()), "d", "s", "t");
    }
}
