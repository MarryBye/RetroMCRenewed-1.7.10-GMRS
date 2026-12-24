package com.marrybye.retromcrenewed.modules.commands.command;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.Bounds;
import com.marrybye.retromcrenewed.modules.commands.arguments.RangeArgument;

/** Without named sequences, which belong to the loot tables of 26.4. */
final class RandomCommand {

    private static final SimpleCommandExceptionType ERROR_LARGE = Errors
        .simple("commands.random.error.range_too_large");
    private static final SimpleCommandExceptionType ERROR_SMALL = Errors
        .simple("commands.random.error.range_too_small");

    private RandomCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> command = Commands.literal("random");
        for (boolean announce : new boolean[] { false, true }) command.then(
            Commands.literal(announce ? "roll" : "value")
                .then(
                    Commands.argument("range", new RangeArgument(true))
                        .executes(c -> sample(c.getSource(), c.getArgument("range", Bounds.class), announce))));
        dispatcher.register(command);
    }

    private static int sample(CommandSource source, Bounds range, boolean announce) throws CommandSyntaxException {
        int min = range.min == null ? Integer.MIN_VALUE : range.min.intValue();
        int max = range.max == null ? Integer.MAX_VALUE : range.max.intValue();
        long span = (long) max - min;
        if (span == 0) throw ERROR_SMALL.create();
        if (span >= Integer.MAX_VALUE) throw ERROR_LARGE.create();
        int value = min + source.getWorld().rand.nextInt((int) span + 1);
        if (announce) source.getServer()
            .getConfigurationManager()
            .sendChatMsg(Texts.tr("commands.random.roll", source.getDisplayName(), value, min, max));
        else source.sendSuccess(Texts.tr("commands.random.sample.success", value), false);
        return value;
    }
}
