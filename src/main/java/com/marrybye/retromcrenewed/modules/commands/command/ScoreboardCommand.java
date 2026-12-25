package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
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

/** Without triggers, formats of numbers and names of single scores, which the scoreboard of 1.7.10 does not have. */
final class ScoreboardCommand {

    private static final SimpleCommandExceptionType ERROR_EXISTS = Errors
        .simple("commands.scoreboard.objectives.add.duplicate");
    private static final SimpleCommandExceptionType ERROR_SLOT_EMPTY = Errors
        .simple("commands.scoreboard.objectives.display.alreadyEmpty");
    private static final SimpleCommandExceptionType ERROR_SLOT_SET = Errors
        .simple("commands.scoreboard.objectives.display.alreadySet");
    private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = Errors
        .dynamic2("commands.scoreboard.players.get.null");
    private static final SimpleCommandExceptionType ERROR_DIVIDE_BY_ZERO = Errors.simple("arguments.operation.div0");

    /** The place is the number of the slot. */
    private static final List<String> SLOTS = Arrays.asList("list", "sidebar", "below_name");

    private ScoreboardCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("scoreboard", CommandSource.GAMEMASTERS)
                .then(objectives())
                .then(players()));
    }

    private static NameArgument objective() {
        return new NameArgument(NameArgument.Kind.OBJECTIVE);
    }

    private static RequiredArgumentBuilder<CommandSource, ScoreHolderArgument.Holders> targets() {
        return Commands.argument("targets", new ScoreHolderArgument(true));
    }

    private static LiteralArgumentBuilder<CommandSource> objectives() {
        return Commands.literal("objectives")
            .then(
                Commands.literal("list")
                    .executes(c -> listObjectives(c.getSource())))
            .then(
                Commands.literal("add")
                    .then(
                        Commands.argument("objective", StringArgumentType.word())
                            .then(
                                Commands.argument("criteria", new NameArgument(NameArgument.Kind.CRITERIA))
                                    .executes(c -> add(c, StringArgumentType.getString(c, "objective")))
                                    .then(
                                        Commands.argument("displayName", new TextArgument())
                                            .executes(c -> add(c, text(c, "displayName")))))))
            .then(
                Commands.literal("modify")
                    .then(
                        Commands.argument("objective", objective())
                            .then(
                                Commands.literal("displayname")
                                    .then(
                                        Commands.argument("displayName", new TextArgument())
                                            .executes(ScoreboardCommand::rename)))))
            .then(
                Commands.literal("remove")
                    .then(
                        Commands.argument("objective", objective())
                            .executes(c -> {
                                ScoreObjective objective = NameArgument.getObjective(c, "objective");
                                Scoreboard board = Scores.board(c.getSource());
                                board.func_96519_k(objective);
                                c.getSource()
                                    .sendSuccess(
                                        Texts.tr(
                                            "commands.scoreboard.objectives.remove.success",
                                            Scores.name(objective)),
                                        true);
                                return board.getScoreObjectives()
                                    .size();
                            })))
            .then(
                Commands.literal("setdisplay")
                    .then(
                        Commands.argument("slot", new ChoiceArgument("argument.scoreboardDisplaySlot.invalid", SLOTS))
                            .executes(c -> display(c, null))
                            .then(
                                Commands.argument("objective", objective())
                                    .executes(c -> display(c, NameArgument.getObjective(c, "objective"))))));
    }

    private static String text(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return TextParser.toFormattedText(TextArgument.get(context, name));
    }

    private static int listObjectives(CommandSource source) {
        List<IChatComponent> names = new ArrayList<>();
        for (Object objective : Scores.board(source)
            .getScoreObjectives()) names.add(Scores.name((ScoreObjective) objective));
        source.sendSuccess(
            names.isEmpty() ? Texts.tr("commands.scoreboard.objectives.list.empty")
                : Texts.tr("commands.scoreboard.objectives.list.success", names.size(), Scores.join(names)),
            false);
        return names.size();
    }

    private static int add(CommandContext<CommandSource> context, String displayName) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "objective");
        Scoreboard board = Scores.board(context.getSource());
        if (board.getObjective(name) != null) throw ERROR_EXISTS.create();
        // The message to the clients has room for 16 letters.
        ScoreObjective objective = board
            .addScoreObjective(Scores.cut(name, 16), NameArgument.getCriteria(context, "criteria"));
        objective.setDisplayName(Scores.cut(displayName, 32));
        context.getSource()
            .sendSuccess(Texts.tr("commands.scoreboard.objectives.add.success", Scores.name(objective)), true);
        return board.getScoreObjectives()
            .size();
    }

    private static int rename(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ScoreObjective objective = NameArgument.getObjective(context, "objective");
        String name = Scores.cut(text(context, "displayName"), 32);
        if (!objective.getDisplayName()
            .equals(name)) {
            objective.setDisplayName(name);
            context.getSource()
                .sendSuccess(
                    Texts.tr(
                        "commands.scoreboard.objectives.modify.displayname",
                        objective.getName(),
                        Scores.name(objective)),
                    true);
        }
        return 0;
    }

    private static int display(CommandContext<CommandSource> context, ScoreObjective objective)
        throws CommandSyntaxException {
        String slot = context.getArgument("slot", String.class);
        Scoreboard board = Scores.board(context.getSource());
        if (board.func_96539_a(SLOTS.indexOf(slot)) == objective)
            throw (objective == null ? ERROR_SLOT_EMPTY : ERROR_SLOT_SET).create();
        board.func_96530_a(SLOTS.indexOf(slot), objective);
        context.getSource()
            .sendSuccess(
                objective == null ? Texts.tr("commands.scoreboard.objectives.display.cleared", slot)
                    : Texts.tr("commands.scoreboard.objectives.display.set", slot, objective.getDisplayName()),
                true);
        return 0;
    }

    private static LiteralArgumentBuilder<CommandSource> players() {
        return Commands.literal("players")
            .then(
                Commands.literal("list")
                    .executes(c -> listHolders(c.getSource()))
                    .then(
                        Commands.argument("target", new ScoreHolderArgument(false))
                            .executes(c -> listScores(c.getSource(), ScoreHolderArgument.getName(c, "target")))))
            .then(
                Commands.literal("set")
                    .then(
                        targets().then(
                            Commands.argument("objective", objective())
                                .then(
                                    Commands.argument("score", IntegerArgumentType.integer())
                                        .executes(c -> change(c, "set"))))))
            .then(
                Commands.literal("get")
                    .then(
                        Commands.argument("target", new ScoreHolderArgument(false))
                            .then(
                                Commands.argument("objective", objective())
                                    .executes(ScoreboardCommand::get))))
            .then(
                Commands.literal("add")
                    .then(
                        targets().then(
                            Commands.argument("objective", objective())
                                .then(
                                    Commands.argument("score", IntegerArgumentType.integer(0))
                                        .executes(c -> change(c, "add"))))))
            .then(
                Commands.literal("remove")
                    .then(
                        targets().then(
                            Commands.argument("objective", objective())
                                .then(
                                    Commands.argument("score", IntegerArgumentType.integer(0))
                                        .executes(c -> change(c, "remove"))))))
            .then(
                Commands.literal("reset")
                    .then(
                        targets().executes(c -> reset(c, null))
                            .then(
                                Commands.argument("objective", objective())
                                    .executes(c -> reset(c, NameArgument.getObjective(c, "objective"))))))
            .then(
                Commands.literal("operation")
                    .then(
                        targets().then(
                            Commands.argument("targetObjective", objective())
                                .then(
                                    Commands
                                        .argument(
                                            "operation",
                                            new ChoiceArgument(
                                                "arguments.operation.invalid",
                                                "=",
                                                "+=",
                                                "-=",
                                                "*=",
                                                "/=",
                                                "%=",
                                                "<",
                                                ">",
                                                "><"))
                                        .then(
                                            Commands.argument("source", new ScoreHolderArgument(true))
                                                .then(
                                                    Commands.argument("sourceObjective", objective())
                                                        .executes(ScoreboardCommand::operate)))))));
    }

    private static int listHolders(CommandSource source) {
        List<IChatComponent> names = new ArrayList<>();
        for (Object name : Scores.board(source)
            .getObjectiveNames()) names.add(Scores.holder((String) name));
        source.sendSuccess(
            names.isEmpty() ? Texts.tr("commands.scoreboard.players.list.empty")
                : Texts.tr("commands.scoreboard.players.list.success", names.size(), Scores.join(names)),
            false);
        return names.size();
    }

    private static int listScores(CommandSource source, String holder) {
        Collection<?> scores = Scores.board(source)
            .func_96510_d(holder)
            .values();
        IChatComponent name = Scores.holder(holder);
        source.sendSuccess(
            scores.isEmpty() ? Texts.tr("commands.scoreboard.players.list.entity.empty", name)
                : Texts.tr("commands.scoreboard.players.list.entity.success", name, scores.size()),
            false);
        for (Object value : scores) {
            Score score = (Score) value;
            source.sendSuccess(
                Texts.tr(
                    "commands.scoreboard.players.list.entity.entry",
                    Scores.name(score.func_96645_d()),
                    score.getScorePoints()),
                false);
        }
        return scores.size();
    }

    private static int get(CommandContext<CommandSource> context) throws CommandSyntaxException {
        String holder = ScoreHolderArgument.getName(context, "target");
        ScoreObjective objective = NameArgument.getObjective(context, "objective");
        Score score = Scores.find(Scores.board(context.getSource()), holder, objective);
        if (score == null) throw ERROR_NO_VALUE.create(objective.getName(), Scores.holder(holder));
        context.getSource()
            .sendSuccess(
                Texts.tr(
                    "commands.scoreboard.players.get.success",
                    Scores.holder(holder),
                    score.getScorePoints(),
                    Scores.name(objective)),
                false);
        return score.getScorePoints();
    }

    private static int change(CommandContext<CommandSource> context, String action) throws CommandSyntaxException {
        ScoreObjective objective = NameArgument.getWritableObjective(context, "objective");
        int value = IntegerArgumentType.getInteger(context, "score");
        Scoreboard board = Scores.board(context.getSource());
        Collection<String> holders = ScoreHolderArgument.getNames(context, "targets");
        int total = 0;
        for (String holder : holders) {
            Score score = board.func_96529_a(holder, objective);
            score.setScorePoints(
                action.equals("set") ? value : score.getScorePoints() + (action.equals("add") ? value : -value));
            total += score.getScorePoints();
        }
        String key = "commands.scoreboard.players." + action + ".success.";
        IChatComponent name = Scores.name(objective);
        boolean single = holders.size() == 1;
        Object who = single ? Scores.holder(
            holders.iterator()
                .next())
            : holders.size();
        IChatComponent text;
        if (action.equals("set")) text = Texts.tr(key + (single ? "single" : "multiple"), name, who, value);
        else if (single) text = Texts.tr(key + "single", value, name, who, total);
        else text = Texts.tr(key + "multiple", value, name, who);
        context.getSource()
            .sendSuccess(text, true);
        return total;
    }

    private static int reset(CommandContext<CommandSource> context, ScoreObjective objective)
        throws CommandSyntaxException {
        Scoreboard board = Scores.board(context.getSource());
        ResponseTracker<String> tracker = new ResponseTracker<>();
        for (String holder : ScoreHolderArgument.getNames(context, "targets")) {
            if (objective == null) board.func_96515_c(holder);
            else Scores.reset(board, holder, objective);
            tracker.track(holder);
        }
        if (objective == null) return tracker.sendFeedback(
            context.getSource(),
            true,
            holder -> Texts.tr("commands.scoreboard.players.reset.all.single", Scores.holder(holder)),
            count -> Texts.tr("commands.scoreboard.players.reset.all.multiple", count));
        IChatComponent name = Scores.name(objective);
        return tracker.sendFeedback(
            context.getSource(),
            true,
            holder -> Texts.tr("commands.scoreboard.players.reset.specific.single", name, Scores.holder(holder)),
            count -> Texts.tr("commands.scoreboard.players.reset.specific.multiple", name, count));
    }

    private static int operate(CommandContext<CommandSource> context) throws CommandSyntaxException {
        ScoreObjective targetObjective = NameArgument.getWritableObjective(context, "targetObjective");
        ScoreObjective sourceObjective = NameArgument.getObjective(context, "sourceObjective");
        String operation = context.getArgument("operation", String.class);
        Scoreboard board = Scores.board(context.getSource());
        Collection<String> targets = ScoreHolderArgument.getNames(context, "targets");
        Collection<String> sources = ScoreHolderArgument.getNames(context, "source");
        int total = 0;
        for (String target : targets) {
            Score score = board.func_96529_a(target, targetObjective);
            for (String from : sources) {
                Score other = board.func_96529_a(from, sourceObjective);
                int a = score.getScorePoints();
                int b = other.getScorePoints();
                if (b == 0 && (operation.equals("/=") || operation.equals("%="))) throw ERROR_DIVIDE_BY_ZERO.create();
                if (operation.equals("><")) other.setScorePoints(a);
                score.setScorePoints(switch (operation) {
                    case "+=" -> a + b;
                    case "-=" -> a - b;
                    case "*=" -> a * b;
                    case "/=" -> Math.floorDiv(a, b);
                    case "%=" -> Math.floorMod(a, b);
                    case "<" -> Math.min(a, b);
                    case ">" -> Math.max(a, b);
                    default -> b;
                });
            }
            total += score.getScorePoints();
        }
        IChatComponent name = Scores.name(targetObjective);
        context.getSource()
            .sendSuccess(
                targets.size() == 1
                    ? Texts.tr(
                        "commands.scoreboard.players.operation.success.single",
                        name,
                        Scores.holder(
                            targets.iterator()
                                .next()),
                        total)
                    : Texts.tr("commands.scoreboard.players.operation.success.multiple", name, targets.size()),
                true);
        return total;
    }
}
