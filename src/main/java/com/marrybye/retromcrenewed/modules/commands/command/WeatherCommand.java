package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Random;

import net.minecraft.world.storage.WorldInfo;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.arguments.TimeArgument;

final class WeatherCommand {

    private WeatherCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> command = Commands.command("weather", CommandSource.GAMEMASTERS);
        for (String kind : new String[] { "clear", "rain", "thunder" }) {
            command.then(
                Commands.literal(kind)
                    .executes(c -> set(c.getSource(), kind, -1))
                    .then(
                        Commands.argument("duration", new TimeArgument(1))
                            .executes(c -> set(c.getSource(), kind, c.getArgument("duration", Integer.class)))));
        }
        dispatcher.register(command);
    }

    /** Without a duration it is as long as the weather that comes by itself. */
    private static int set(CommandSource source, String kind, int duration) {
        WorldInfo world = source.getServer()
            .worldServerForDimension(0)
            .getWorldInfo();
        Random random = source.getWorld().rand;
        boolean clear = kind.equals("clear");
        boolean thunder = kind.equals("thunder");
        int time = duration;
        if (time < 0) time = clear ? between(random, 12000, 180000)
            : thunder ? between(random, 3600, 15600) : between(random, 12000, 24000);
        world.setRaining(!clear);
        world.setThundering(thunder);
        world.setRainTime(time);
        world.setThunderTime(time);
        source.sendSuccess(Texts.tr("commands.weather.set." + kind), true);
        return duration;
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
