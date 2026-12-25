package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.BoolArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.TextParser;
import com.marrybye.retromcrenewed.modules.commands.arguments.ChoiceArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.ScoreHolderArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.TextArgument;

/** Without the rules for name tags, death messages and collisions, which teams of 1.7.10 do not have. */
final class TeamCommand {

    private static final SimpleCommandExceptionType ERROR_EXISTS = Errors.simple("commands.team.add.duplicate");
    private static final SimpleCommandExceptionType ERROR_EMPTY = Errors.simple("commands.team.empty.unchanged");
    private static final SimpleCommandExceptionType ERROR_NAME = Errors.simple("commands.team.option.name.unchanged");
    private static final SimpleCommandExceptionType ERROR_COLOR = Errors.simple("commands.team.option.color.unchanged");

    private TeamCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        List<String> colors = new ArrayList<>();
        for (EnumChatFormatting color : EnumChatFormatting.values())
            if (color.isColor()) colors.add(color.getFriendlyName());
        RequiredArgumentBuilder<CommandSource, String> options = team();
        options.then(
            Commands.literal("displayName")
                .then(
                    Commands.argument("displayName", new TextArgument())
                        .executes(TeamCommand::rename)))
            .then(
                Commands.literal("color")
                    .then(
                        Commands.literal("reset")
                            .executes(c -> color(c, null)))
                    .then(
                        Commands.argument("value", new ChoiceArgument("argument.color.invalid", colors))
                            .executes(
                                c -> color(
                                    c,
                                    EnumChatFormatting.getValueByName(c.getArgument("value", String.class))))))
            .then(
                Commands.literal("prefix")
                    .then(
                        Commands.argument("prefix", new TextArgument())
                            .executes(c -> affix(c, "prefix"))))
            .then(
                Commands.literal("suffix")
                    .then(
                        Commands.argument("suffix", new TextArgument())
                            .executes(c -> affix(c, "suffix"))));
        for (String option : new String[] { "friendlyFire", "seeFriendlyInvisibles" }) options.then(
            Commands.literal(option)
                .then(
                    Commands.argument("allowed", BoolArgumentType.bool())
                        .executes(c -> flag(c, option))));
        dispatcher.register(
            Commands.command("team", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("list")
                        .executes(c -> listTeams(c.getSource()))
                        .then(team().executes(TeamCommand::listMembers)))
                .then(
                    Commands.literal("add")
                        .then(
                            Commands.argument("team", StringArgumentType.word())
                                .executes(c -> add(c, StringArgumentType.getString(c, "team")))
                                .then(
                                    Commands.argument("displayName", new TextArgument())
                                        .executes(c -> add(c, text(c, "displayName"))))))
                .then(
                    Commands.literal("remove")
                        .then(team().executes(c -> {
                            ScorePlayerTeam team = NameArgument.getTeam(c, "team");
                            Scoreboard board = Scores.board(c.getSource());
                            board.removeTeam(team);
                            c.getSource()
                                .sendSuccess(Texts.tr("commands.team.remove.success", Scores.name(team)), true);
                            return board.getTeams()
                                .size();
                        })))
                .then(
                    Commands.literal("empty")
                        .then(team().executes(TeamCommand::empty)))
                .then(
                    Commands.literal("join")
                        .then(
                            team().executes(
                                c -> join(
                                    c,
                                    Collections.singleton(
                                        ScoreHolderArgument.nameOf(
                                            c.getSource()
                                                .getEntityOrThrow()))))
                                .then(
                                    Commands.argument("members", new ScoreHolderArgument(true))
                                        .executes(c -> join(c, ScoreHolderArgument.getNames(c, "members"))))))
                .then(
                    Commands.literal("leave")
                        .then(
                            Commands.argument("members", new ScoreHolderArgument(true))
                                .executes(TeamCommand::leave)))
                .then(
                    Commands.literal("modify")
                        .then(options)));
    }

    private static RequiredArgumentBuilder<CommandSource, String> team() {
        return Commands.argument("team", new NameArgument(NameArgument.Kind.TEAM));
    }

    private static String text(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return TextParser.toFormattedText(TextArgument.get(context, name));
    }

    private static int listTeams(CommandSource source) {
        List<IChatComponent> names = new ArrayList<>();
        for (Object team : Scores.board(source)
            .getTeams()) names.add(Scores.name((ScorePlayerTeam) team));
        source.sendSuccess(
            names.isEmpty() ? Texts.tr("commands.team.list.teams.empty")
                : Texts.tr("commands.team.list.teams.success", names.size(), Scores.join(names)),
            false);
        return names.size();
    }

    private static List<String> members(ScorePlayerTeam team) {
        List<String> members = new ArrayList<>();
        for (Object member : team.getMembershipCollection()) members.add((String) member);
        return members;
    }

    private static int listMembers(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        List<String> members = members(team);
        context.getSource()
            .sendSuccess(
                members.isEmpty() ? Texts.tr("commands.team.list.members.empty", Scores.name(team))
                    : Texts.tr(
                        "commands.team.list.members.success",
                        Scores.name(team),
                        members.size(),
                        Commands.list(members)),
                false);
        return members.size();
    }

    private static int add(CommandContext<CommandSource> context, String displayName) throws CommandSyntaxException {
        String name = Scores.cut(StringArgumentType.getString(context, "team"), 16);
        Scoreboard board = Scores.board(context.getSource());
        if (board.getTeam(name) != null) throw ERROR_EXISTS.create();
        ScorePlayerTeam team = board.createTeam(name);
        team.setTeamName(Scores.cut(displayName, 32));
        context.getSource()
            .sendSuccess(Texts.tr("commands.team.add.success", Scores.name(team)), true);
        return board.getTeams()
            .size();
    }

    private static int empty(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        List<String> members = members(team);
        if (members.isEmpty()) throw ERROR_EMPTY.create();
        for (String member : members) Scores.board(context.getSource())
            .removePlayerFromTeam(member, team);
        context.getSource()
            .sendSuccess(Texts.tr("commands.team.empty.success", members.size(), Scores.name(team)), true);
        return members.size();
    }

    private static int join(CommandContext<CommandSource> context, Collection<String> members)
        throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        ResponseTracker<String> tracker = new ResponseTracker<>();
        for (String member : members) {
            Scores.board(context.getSource())
                .func_151392_a(member, team.getRegisteredName());
            tracker.track(member);
        }
        return tracker.sendFeedback(
            context.getSource(),
            true,
            member -> Texts.tr("commands.team.join.success.single", Scores.holder(member), Scores.name(team)),
            count -> Texts.tr("commands.team.join.success.multiple", count, Scores.name(team)));
    }

    private static int leave(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ResponseTracker<String> tracker = new ResponseTracker<>();
        for (String member : ScoreHolderArgument.getNames(context, "members")) tracker.track(
            member,
            Scores.board(context.getSource())
                .removePlayerFromTeams(member));
        return tracker.sendFeedback(
            context.getSource(),
            true,
            member -> Texts.tr("commands.team.leave.success.single", Scores.holder(member)),
            count -> Texts.tr("commands.team.leave.success.multiple", count));
    }

    private static int rename(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        String name = Scores.cut(text(context, "displayName"), 32);
        if (team.func_96669_c()
            .equals(name)) throw ERROR_NAME.create();
        team.setTeamName(name);
        context.getSource()
            .sendSuccess(Texts.tr("commands.team.option.name.success", Scores.name(team)), true);
        return 0;
    }

    private static int flag(CommandContext<CommandSource> context, String option) throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        boolean allowed = BoolArgumentType.getBool(context, "allowed");
        boolean fire = option.equals("friendlyFire");
        String key = "commands.team.option." + (fire ? "friendlyfire" : option) + ".";
        if ((fire ? team.getAllowFriendlyFire() : team.func_98297_h()) == allowed)
            throw Errors.simple(key + (allowed ? "alreadyEnabled" : "alreadyDisabled"))
                .create();
        if (fire) team.setAllowFriendlyFire(allowed);
        else team.setSeeFriendlyInvisiblesEnabled(allowed);
        context.getSource()
            .sendSuccess(Texts.tr(key + (allowed ? "enabled" : "disabled"), Scores.name(team)), true);
        return 0;
    }

    /** Teams of 1.7.10 have no colour: it is the one with which the prefix begins. */
    private static String colorOf(ScorePlayerTeam team) {
        String prefix = team.getColorPrefix();
        return prefix.matches("(?s)\u00a7[0-9a-f].*") ? prefix.substring(0, 2) : "";
    }

    private static String prefixOf(ScorePlayerTeam team) {
        String color = colorOf(team);
        String prefix = team.getColorPrefix()
            .substring(color.length());
        return !color.isEmpty() && prefix.endsWith(color) ? prefix.substring(0, prefix.length() - 2) : prefix;
    }

    private static void setPrefix(ScorePlayerTeam team, String color, String prefix) {
        String end = prefix.indexOf('\u00a7') < 0 ? "" : color;
        team.setNamePrefix(color + Scores.cut(prefix, 16 - color.length() - end.length()) + end);
    }

    private static int color(CommandContext<CommandSource> context, EnumChatFormatting color)
        throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        String code = color == null ? "" : color.toString();
        if (colorOf(team).equals(code)) throw ERROR_COLOR.create();
        setPrefix(team, code, prefixOf(team));
        if (team.getColorSuffix()
            .isEmpty()) team.setNameSuffix(EnumChatFormatting.RESET.toString());
        context.getSource()
            .sendSuccess(
                color == null ? Texts.tr("commands.team.option.color.clear.success", Scores.name(team))
                    : Texts.tr("commands.team.option.color.success", Scores.name(team), color.getFriendlyName()),
                true);
        return 0;
    }

    private static int affix(CommandContext<CommandSource> context, String option) throws CommandSyntaxException {
        ScorePlayerTeam team = NameArgument.getTeam(context, "team");
        String text = text(context, option);
        if (option.equals("prefix")) setPrefix(team, colorOf(team), text);
        else team.setNameSuffix(Scores.cut(text, 16));
        context.getSource()
            .sendSuccess(Texts.tr("commands.team.option." + option + ".success", text), false);
        return 1;
    }
}
