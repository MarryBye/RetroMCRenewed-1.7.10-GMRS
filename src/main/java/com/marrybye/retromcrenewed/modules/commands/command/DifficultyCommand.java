package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Locale;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.EnumDifficulty;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;

final class DifficultyCommand {

    private static final DynamicCommandExceptionType ERROR_SAME = Errors.dynamic("commands.difficulty.failure");

    private DifficultyCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> command = Commands.command("difficulty", CommandSource.GAMEMASTERS)
            .executes(c -> {
                EnumDifficulty difficulty = c.getSource()
                    .getWorld().difficultySetting;
                c.getSource()
                    .sendSuccess(Texts.tr("commands.difficulty.query", name(difficulty)), false);
                return difficulty.getDifficultyId();
            });
        for (EnumDifficulty difficulty : EnumDifficulty.values()) {
            command.then(
                Commands.literal(
                    difficulty.name()
                        .toLowerCase(Locale.ROOT))
                    .executes(c -> set(c.getSource(), difficulty)));
        }
        dispatcher.register(command);
    }

    private static IChatComponent name(EnumDifficulty difficulty) {
        return new ChatComponentTranslation(difficulty.getDifficultyResourceKey());
    }

    private static int set(CommandSource source, EnumDifficulty difficulty) throws CommandSyntaxException {
        if (source.getWorld().difficultySetting == difficulty) throw ERROR_SAME.create(name(difficulty));
        source.getServer()
            .func_147139_a(difficulty);
        source.sendSuccess(Texts.tr("commands.difficulty.success", name(difficulty)), true);
        return 0;
    }
}
