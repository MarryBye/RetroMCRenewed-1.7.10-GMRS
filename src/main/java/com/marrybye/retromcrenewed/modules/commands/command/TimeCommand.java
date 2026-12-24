package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.TimeArgument;

/**
 * The clock of 26.4 is the time of day of all worlds here, and pausing it is the game rule doDaylightCycle. 1.7.10 has
 * no rate of time.
 */
final class TimeCommand {

    private static final String CLOCK = "minecraft:overworld";
    private static final String TIMELINE = "minecraft:day";
    private static final int DAY = 24000;
    private static final Map<String, Integer> MARKERS = new LinkedHashMap<>();

    static {
        MARKERS.put("minecraft:day", 1000);
        MARKERS.put("minecraft:noon", 6000);
        MARKERS.put("minecraft:night", 13000);
        MARKERS.put("minecraft:midnight", 18000);
    }

    private static final Dynamic2CommandExceptionType ERROR_NO_MARKER = Errors
        .dynamic2("commands.time.no_time_marker_found");
    private static final Dynamic2CommandExceptionType ERROR_ALREADY = Errors
        .dynamic2("commands.time.set.already_at_time");
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_AT_MARKER = Errors
        .dynamic2("commands.time.set.already_at_time_marker");
    private static final DynamicCommandExceptionType ERROR_PAUSED = Errors
        .dynamic("commands.time.pause.already_paused");
    private static final DynamicCommandExceptionType ERROR_RUNNING = Errors
        .dynamic("commands.time.pause.already_running");

    private TimeCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("time", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("set")
                        .then(
                            Commands.argument("time", new TimeArgument(0))
                                .executes(c -> set(c.getSource(), c.getArgument("time", Integer.class))))
                        .then(
                            Commands.argument("timemarker", new NameArgument(NameArgument.Kind.ID))
                                .suggests((c, builder) -> Suggest.ids(MARKERS.keySet(), builder))
                                .executes(c -> setMarker(c.getSource(), NameArgument.get(c, "timemarker")))))
                .then(
                    Commands.literal("add")
                        .then(
                            Commands.argument("time", new TimeArgument(Integer.MIN_VALUE))
                                .executes(c -> add(c.getSource(), c.getArgument("time", Integer.class)))))
                .then(
                    Commands.literal("pause")
                        .executes(c -> pause(c.getSource(), true)))
                .then(
                    Commands.literal("resume")
                        .executes(c -> pause(c.getSource(), false)))
                .then(
                    Commands.literal("query")
                        .then(
                            Commands.literal("time")
                                .executes(c -> {
                                    long time = time();
                                    return answer(
                                        c.getSource(),
                                        time,
                                        Texts.tr("commands.time.query.absolute", CLOCK, time));
                                }))
                        .then(
                            Commands.literal("day")
                                .executes(c -> {
                                    long time = time() % DAY;
                                    return answer(
                                        c.getSource(),
                                        time,
                                        Texts.tr("commands.time.query.timeline", TIMELINE, time));
                                })
                                .then(
                                    Commands.literal("repetition")
                                        .executes(c -> {
                                            long days = time() / DAY;
                                            return answer(
                                                c.getSource(),
                                                days,
                                                Texts.tr("commands.time.query.timeline.repetitions", TIMELINE, days));
                                        })))
                        .then(
                            Commands.literal("gametime")
                                .executes(c -> {
                                    long time = c.getSource()
                                        .getWorld()
                                        .getTotalWorldTime();
                                    return answer(c.getSource(), time, Texts.tr("commands.time.query.gametime", time));
                                }))));
    }

    private static long time() {
        return MinecraftServer.getServer()
            .worldServerForDimension(0)
            .getWorldTime();
    }

    private static int wrap(long ticks) {
        return (int) (ticks % Integer.MAX_VALUE);
    }

    private static int answer(CommandSource source, long value, IChatComponent text) {
        source.sendSuccess(text, false);
        return wrap(value);
    }

    private static void setAll(long time) {
        for (WorldServer world : MinecraftServer.getServer().worldServers) if (world != null) world.setWorldTime(time);
    }

    private static int set(CommandSource source, int time) throws CommandSyntaxException {
        if (time() == time) throw ERROR_ALREADY.create(CLOCK, time);
        setAll(time);
        source.sendSuccess(Texts.tr("commands.time.set.absolute", CLOCK, time), true);
        return time;
    }

    /** Time only moves forward, to the next noon for example. */
    private static int setMarker(CommandSource source, String name) throws CommandSyntaxException {
        String id = Ids.withNamespace(name);
        Integer marker = MARKERS.get(id);
        if (marker == null) throw ERROR_NO_MARKER.create(id, CLOCK);
        long now = time();
        long next = now - now % DAY + marker;
        if (next == now) throw ERROR_ALREADY_AT_MARKER.create(CLOCK, id);
        setAll(next < now ? next + DAY : next);
        source.sendSuccess(Texts.tr("commands.time.set.time_marker", CLOCK, id), true);
        return wrap(time());
    }

    private static int add(CommandSource source, int time) {
        setAll(Math.max(0, time() + time));
        source.sendSuccess(Texts.tr("commands.time.set.absolute", CLOCK, time()), true);
        return wrap(time());
    }

    private static int pause(CommandSource source, boolean paused) throws CommandSyntaxException {
        GameRules rules = source.getServer()
            .worldServerForDimension(0)
            .getGameRules();
        if (rules.getGameRuleBooleanValue("doDaylightCycle") != paused)
            throw (paused ? ERROR_PAUSED : ERROR_RUNNING).create(CLOCK);
        rules.setOrCreateGameRule("doDaylightCycle", String.valueOf(!paused));
        source.sendSuccess(Texts.tr(paused ? "commands.time.pause" : "commands.time.resume", CLOCK), true);
        return 1;
    }
}
