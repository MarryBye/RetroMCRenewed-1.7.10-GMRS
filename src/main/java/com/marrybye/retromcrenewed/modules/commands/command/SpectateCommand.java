package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.spectator.Cameras;

/** /spectate */
final class SpectateCommand {

    private static final SimpleCommandExceptionType ERROR_SELF = Errors.simple("commands.spectate.self");
    private static final DynamicCommandExceptionType ERROR_NOT_SPECTATOR = Errors
        .dynamic("commands.spectate.not_spectator");
    private static final DynamicCommandExceptionType ERROR_CANNOT_SPECTATE = Errors
        .dynamic("commands.spectate.cannot_spectate");

    private SpectateCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("spectate", CommandSource.GAMEMASTERS)
                .executes(
                    c -> spectate(
                        c.getSource(),
                        null,
                        c.getSource()
                            .getPlayerOrThrow()))
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .executes(
                            c -> spectate(
                                c.getSource(),
                                EntityArgument.getEntity(c, "target"),
                                c.getSource()
                                    .getPlayerOrThrow()))
                        .then(
                            Commands.argument("player", EntityArgument.player())
                                .executes(
                                    c -> spectate(
                                        c.getSource(),
                                        EntityArgument.getEntity(c, "target"),
                                        EntityArgument.getPlayer(c, "player"))))));
    }

    private static int spectate(CommandSource source, Entity target, EntityPlayerMP player)
        throws CommandSyntaxException {
        if (player == target) throw ERROR_SELF.create();
        if (!GameModes.isSpectator(player)) throw ERROR_NOT_SPECTATOR.create(Commands.name(player));
        if (target != null && !Cameras.canWatch(target)) throw ERROR_CANNOT_SPECTATE.create(Commands.name(target));
        Cameras.set(player, target);
        source.sendSuccess(
            target == null ? Texts.tr("commands.spectate.success.stopped")
                : Texts.tr("commands.spectate.success.started", Commands.name(target)),
            false);
        return 1;
    }
}
