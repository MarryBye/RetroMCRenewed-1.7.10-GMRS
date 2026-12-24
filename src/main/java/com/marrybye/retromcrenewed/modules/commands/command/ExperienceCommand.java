package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.function.Function;
import java.util.function.IntFunction;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;

final class ExperienceCommand {

    private static final SimpleCommandExceptionType ERROR_POINTS = Errors
        .simple("commands.experience.set.points.invalid");

    private ExperienceCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralCommandNode<CommandSource> command = dispatcher.register(
            Commands.command("experience", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("add")
                        .then(
                            Commands.argument("target", EntityArgument.players())
                                .then(
                                    withUnits(
                                        Commands.argument("amount", IntegerArgumentType.integer())
                                            .executes(c -> add(c, false)),
                                        ExperienceCommand::add))))
                .then(
                    Commands.literal("set")
                        .then(
                            Commands.argument("target", EntityArgument.players())
                                .then(
                                    withUnits(
                                        Commands.argument("amount", IntegerArgumentType.integer(0))
                                            .executes(c -> set(c, false)),
                                        ExperienceCommand::set))))
                .then(
                    Commands.literal("query")
                        .then(
                            withUnits(
                                Commands.argument("target", EntityArgument.player()),
                                ExperienceCommand::query))));
        dispatcher.register(
            Commands.command("xp", CommandSource.GAMEMASTERS)
                .redirect(command));
    }

    private interface Action {

        int run(CommandContext<CommandSource> context, boolean levels) throws CommandSyntaxException;
    }

    private static ArgumentBuilder<CommandSource, ?> withUnits(ArgumentBuilder<CommandSource, ?> parent,
        Action action) {
        return parent.then(
            Commands.literal("points")
                .executes(c -> action.run(c, false)))
            .then(
                Commands.literal("levels")
                    .executes(c -> action.run(c, true)));
    }

    private static int query(CommandContext<CommandSource> context, boolean levels) throws CommandSyntaxException {
        EntityPlayerMP player = EntityArgument.getPlayer(context, "target");
        int result = levels ? player.experienceLevel : MathHelper.floor_float(player.experience * player.xpBarCap());
        context.getSource()
            .sendSuccess(
                Texts.tr("commands.experience.query." + (levels ? "levels" : "points"), Commands.name(player), result),
                false);
        return result;
    }

    private static int add(CommandContext<CommandSource> context, boolean levels) throws CommandSyntaxException {
        int amount = IntegerArgumentType.getInteger(context, "amount");
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : EntityArgument.getPlayers(context, "target")) {
            if (levels) player.addExperienceLevel(amount);
            else addPoints(player, amount);
            tracker.track(player);
        }
        return answer(context, tracker, "add", levels, amount, null);
    }

    /** As Player.giveExperiencePoints, because addExperience of 1.7.10 cannot take points away. */
    private static void addPoints(EntityPlayerMP player, int amount) {
        player.addScore(amount);
        player.experience += (float) amount / player.xpBarCap();
        player.experienceTotal = (int) Math
            .max(0L, Math.min(Integer.MAX_VALUE, (long) player.experienceTotal + amount));
        while (player.experience < 0.0F) {
            float missing = player.experience * player.xpBarCap();
            if (player.experienceLevel > 0) {
                player.addExperienceLevel(-1);
                player.experience = 1.0F + missing / player.xpBarCap();
            } else {
                player.addExperienceLevel(-1);
                player.experience = 0.0F;
            }
        }
        while (player.experience >= 1.0F) {
            player.experience = (player.experience - 1.0F) * player.xpBarCap();
            player.addExperienceLevel(1);
            player.experience /= player.xpBarCap();
        }
    }

    private static int set(CommandContext<CommandSource> context, boolean levels) throws CommandSyntaxException {
        int amount = IntegerArgumentType.getInteger(context, "amount");
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : EntityArgument.getPlayers(context, "target")) {
            boolean valid = levels || amount < player.xpBarCap();
            if (levels) player.experienceLevel = amount;
            else if (valid) player.experience = Math.min((float) amount / player.xpBarCap(), 1.0F);
            // The total is what the server compares before it tells the client.
            if (valid) player.addExperienceLevel(0);
            if (valid) player.playerNetServerHandler.sendPacket(
                new S1FPacketSetExperience(player.experience, player.experienceTotal, player.experienceLevel));
            tracker.track(player, valid);
        }
        return answer(context, tracker, "set", levels, amount, ERROR_POINTS);
    }

    private static int answer(CommandContext<CommandSource> context, ResponseTracker<EntityPlayerMP> tracker,
        String action, boolean levels, int amount, SimpleCommandExceptionType onZero) throws CommandSyntaxException {
        String key = "commands.experience." + action + (levels ? ".levels" : ".points") + ".success.";
        Function<EntityPlayerMP, IChatComponent> single = player -> Texts
            .tr(key + "single", amount, Commands.name(player));
        IntFunction<IChatComponent> multiple = count -> Texts.tr(key + "multiple", amount, count);
        return onZero == null ? tracker.sendFeedback(context.getSource(), true, single, multiple)
            : tracker.sendFeedback(context.getSource(), true, onZero, single, multiple);
    }
}
