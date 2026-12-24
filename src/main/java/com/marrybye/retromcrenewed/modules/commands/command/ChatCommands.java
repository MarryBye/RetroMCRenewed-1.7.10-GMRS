package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.MessageArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.TextArgument;

/** /say, /me, /msg, /teammsg and /tellraw. */
final class ChatCommands {

    private static final SimpleCommandExceptionType ERROR_NO_TEAM = Errors.simple("commands.teammsg.failed.noteam");

    private ChatCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("say", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("message", new MessageArgument())
                        .executes(c -> broadcast(c, "chat.type.announcement"))));
        dispatcher.register(
            Commands.literal("me")
                .then(
                    Commands.argument("action", new MessageArgument())
                        .executes(c -> broadcast(c, "chat.type.emote"))));
        LiteralCommandNode<CommandSource> message = dispatcher.register(
            Commands.literal("msg")
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .then(
                            Commands.argument("message", new MessageArgument())
                                .executes(ChatCommands::whisper))));
        dispatcher.register(
            Commands.literal("tell")
                .redirect(message));
        dispatcher.register(
            Commands.literal("w")
                .redirect(message));
        LiteralCommandNode<CommandSource> team = dispatcher.register(
            Commands.literal("teammsg")
                .then(
                    Commands.argument("message", new MessageArgument())
                        .executes(ChatCommands::tellTeam)));
        dispatcher.register(
            Commands.literal("tm")
                .redirect(team));
        dispatcher.register(
            Commands.command("tellraw", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .then(
                            Commands.argument("message", new TextArgument())
                                .executes(c -> {
                                    int count = 0;
                                    for (EntityPlayerMP player : EntityArgument.getPlayers(c, "targets")) {
                                        player.addChatMessage(TextArgument.get(c, "message"));
                                        count++;
                                    }
                                    return count;
                                }))));
    }

    private static int broadcast(CommandContext<CommandSource> context, String type) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        IChatComponent text = MessageArgument.get(context, type.endsWith("emote") ? "action" : "message");
        source.getServer()
            .getConfigurationManager()
            .sendChatMsg(new ChatComponentTranslation(type, source.getDisplayName(), text));
        return 1;
    }

    private static IChatComponent whisperText(String key, IChatComponent name, IChatComponent message) {
        IChatComponent text = Texts.tr(key, name, message);
        text.getChatStyle()
            .setColor(EnumChatFormatting.GRAY)
            .setItalic(true);
        return text;
    }

    private static int whisper(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        List<EntityPlayerMP> players = EntityArgument.getPlayers(context, "targets");
        IChatComponent message = MessageArgument.get(context, "message");
        for (EntityPlayerMP player : players) {
            source.sendMessage(
                whisperText("commands.message.display.outgoing", Commands.name(player), message.createCopy()));
            player.addChatMessage(
                whisperText("commands.message.display.incoming", source.getDisplayName(), message.createCopy()));
        }
        return players.size();
    }

    private static int tellTeam(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        Entity entity = source.getEntityOrThrow();
        Team team = entity instanceof EntityPlayer sender ? sender.getTeam() : null;
        if (!(team instanceof ScorePlayerTeam players)) throw ERROR_NO_TEAM.create();
        IChatComponent name = new ChatComponentText("[" + players.func_96669_c() + "]");
        name.getChatStyle()
            .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Texts.tr("chat.type.team.hover")))
            .setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/teammsg "));
        IChatComponent message = MessageArgument.get(context, "message");
        int count = 0;
        for (EntityPlayerMP player : CommandSource.getPlayers()) {
            if (player.getTeam() != team) continue;
            player.addChatMessage(
                Texts.tr(
                    player == entity ? "chat.type.team.sent" : "chat.type.team.text",
                    name,
                    source.getDisplayName(),
                    message));
            count++;
        }
        return count;
    }
}
