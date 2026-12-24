package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.api.chat.ClickableText;
import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.context.ParsedCommandNode;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;

/** /help, /list and /seed. */
final class InfoCommands {

    private static final SimpleCommandExceptionType ERROR_HELP = Errors.simple("commands.help.failed");

    private InfoCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.literal("help")
                .executes(c -> {
                    CommandDispatcher<CommandSource> all = Commands.getDispatcher();
                    return show(c.getSource(), "/", all.getSmartUsage(all.getRoot(), c.getSource()));
                })
                .then(
                    Commands.argument("command", StringArgumentType.greedyString())
                        .executes(InfoCommands::helpFor)));
        dispatcher.register(
            Commands.literal("list")
                .executes(c -> list(c.getSource(), false))
                .then(
                    Commands.literal("uuids")
                        .executes(c -> list(c.getSource(), true))));
        dispatcher.register(
            Commands.command("seed", CommandSource.GAMEMASTERS)
                .executes(c -> {
                    long seed = c.getSource()
                        .getWorld()
                        .getSeed();
                    c.getSource()
                        .sendSuccess(
                            Texts.tr("commands.seed.success", ClickableText.copyOnClick(String.valueOf(seed))),
                            false);
                    return (int) seed;
                }));
    }

    private static int show(CommandSource source, String prefix, Map<CommandNode<CommandSource>, String> usage) {
        for (String line : usage.values()) source.sendSuccess(new ChatComponentText(prefix + line), false);
        return usage.size();
    }

    private static int helpFor(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        String command = StringArgumentType.getString(context, "command");
        CommandDispatcher<CommandSource> all = Commands.getDispatcher();
        List<ParsedCommandNode<CommandSource>> nodes = all.parse(command, source)
            .getContext()
            .getNodes();
        if (nodes.isEmpty()) throw ERROR_HELP.create();
        CommandNode<CommandSource> last = nodes.get(nodes.size() - 1)
            .getNode();
        return show(source, "/" + command + " ", all.getSmartUsage(last, source));
    }

    private static int list(CommandSource source, boolean ids) {
        List<EntityPlayerMP> players = CommandSource.getPlayers();
        IChatComponent names = new ChatComponentText("");
        String separator = "";
        for (EntityPlayerMP player : players) {
            names.appendText(separator)
                .appendSibling(
                    ids ? Texts.tr(
                        "commands.list.nameAndId",
                        player.getCommandSenderName(),
                        String.valueOf(player.getUniqueID())) : Commands.name(player));
            separator = ", ";
        }
        source.sendSuccess(
            Texts.tr(
                "commands.list.players",
                players.size(),
                source.getServer()
                    .getMaxPlayers(),
                names),
            false);
        return players.size();
    }
}
