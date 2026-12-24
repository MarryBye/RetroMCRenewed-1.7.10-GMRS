package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collection;
import java.util.Collections;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameModeArgument;

/** /gamemode and /defaultgamemode. */
final class GameModeCommands {

    private GameModeCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("gamemode", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("gamemode", new GameModeArgument())
                        .executes(
                            c -> setMode(
                                c,
                                Collections.singleton(
                                    c.getSource()
                                        .getPlayerOrThrow())))
                        .then(
                            Commands.argument("target", EntityArgument.players())
                                .executes(c -> setMode(c, EntityArgument.getPlayers(c, "target"))))));
        dispatcher.register(
            Commands.command("defaultgamemode", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("gamemode", new GameModeArgument())
                        .executes(GameModeCommands::setDefault)));
    }

    private static int setMode(CommandContext<CommandSource> context, Collection<EntityPlayerMP> players) {
        CommandSource source = context.getSource();
        WorldSettings.GameType mode = GameModeArgument.get(context, "gamemode");
        IChatComponent name = Texts.tr("gameMode." + mode.getName());
        int count = 0;
        for (EntityPlayerMP player : players) {
            if (player.theItemInWorldManager.getGameType() == mode) continue;
            player.setGameType(mode);
            player.fallDistance = 0.0F;
            count++;
            if (source.getEntity() == player) {
                source.sendSuccess(Texts.tr("commands.gamemode.success.self", name), true);
            } else {
                player.addChatMessage(Texts.tr("gameMode.changed", name));
                source.sendSuccess(Texts.tr("commands.gamemode.success.other", Commands.name(player), name), true);
            }
        }
        return count;
    }

    private static int setDefault(CommandContext<CommandSource> context) {
        CommandSource source = context.getSource();
        WorldSettings.GameType mode = GameModeArgument.get(context, "gamemode");
        MinecraftServer server = source.getServer();
        server.setGameType(mode);
        int count = 0;
        if (server.getForceGamemode()) for (EntityPlayerMP player : CommandSource.getPlayers()) {
            if (player.theItemInWorldManager.getGameType() == mode) continue;
            player.setGameType(mode);
            count++;
        }
        source.sendSuccess(Texts.tr("commands.defaultgamemode.success", Texts.tr("gameMode." + mode.getName())), true);
        return count;
    }
}
