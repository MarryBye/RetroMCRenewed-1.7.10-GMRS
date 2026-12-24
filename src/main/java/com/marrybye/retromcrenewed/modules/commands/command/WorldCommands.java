package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.GameRules;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.BoolArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Dimensions;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;

/** /gamerule, /spawnpoint and /setworldspawn. Spawn points of 1.7.10 have no rotation. */
final class WorldCommands {

    private static final Dynamic2CommandExceptionType ERROR_SAME = Errors.dynamic2("commands.gamerule.not_set");

    private WorldCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> gamerule = Commands.command("gamerule", CommandSource.GAMEMASTERS);
        GameRules rules = MinecraftServer.getServer()
            .worldServerForDimension(0)
            .getGameRules();
        for (String name : rules.getRules()) {
            String value = rules.getGameRuleStringValue(name);
            ArgumentType<?> type = value.equals("true") || value.equals("false") ? BoolArgumentType.bool()
                : value.matches("-?\\d+") ? IntegerArgumentType.integer() : StringArgumentType.greedyString();
            gamerule.then(
                Commands.literal(name)
                    .executes(c -> query(c.getSource(), name))
                    .then(
                        Commands.argument("value", type)
                            .executes(c -> set(c, name))));
        }
        dispatcher.register(gamerule);
        dispatcher.register(
            Commands.command("spawnpoint", CommandSource.GAMEMASTERS)
                .executes(
                    c -> setSpawn(
                        c.getSource(),
                        Collections.singletonList(
                            c.getSource()
                                .getPlayerOrThrow()),
                        here(c)))
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .executes(c -> setSpawn(c.getSource(), EntityArgument.getPlayers(c, "targets"), here(c)))
                        .then(
                            Commands.argument("pos", PositionArgument.blockPos())
                                .executes(
                                    c -> setSpawn(
                                        c.getSource(),
                                        EntityArgument.getPlayers(c, "targets"),
                                        PositionArgument.getBlock(c, "pos"))))));
        dispatcher.register(
            Commands.command("setworldspawn", CommandSource.GAMEMASTERS)
                .executes(c -> setWorldSpawn(c.getSource(), here(c)))
                .then(
                    Commands.argument("pos", PositionArgument.blockPos())
                        .executes(c -> setWorldSpawn(c.getSource(), PositionArgument.getBlock(c, "pos")))));
    }

    private static ChunkCoordinates here(CommandContext<CommandSource> context) {
        Vec3 position = context.getSource()
            .getPosition();
        return new ChunkCoordinates(
            MathHelper.floor_double(position.xCoord),
            MathHelper.floor_double(position.yCoord),
            MathHelper.floor_double(position.zCoord));
    }

    private static int result(String value) {
        return value.equals("true") ? 1 : value.matches("-?\\d{1,9}") ? Integer.parseInt(value) : 0;
    }

    private static int query(CommandSource source, String name) {
        String value = source.getWorld()
            .getGameRules()
            .getGameRuleStringValue(name);
        source.sendSuccess(Texts.tr("commands.gamerule.query", name, value), false);
        return result(value);
    }

    private static int set(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        String value = String.valueOf(context.getArgument("value", Object.class));
        GameRules rules = context.getSource()
            .getWorld()
            .getGameRules();
        if (value.equals(rules.getGameRuleStringValue(name))) throw ERROR_SAME.create(name, value);
        rules.setOrCreateGameRule(name, value);
        context.getSource()
            .sendSuccess(Texts.tr("commands.gamerule.set", name, value), true);
        return result(value);
    }

    private static int setSpawn(CommandSource source, List<EntityPlayerMP> players, ChunkCoordinates pos) {
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : players) {
            player.setSpawnChunk(pos, true, source.getWorld().provider.dimensionId);
            tracker.track(player);
        }
        String dimension = Dimensions.id(source.getWorld());
        return tracker.sendFeedback(
            source,
            true,
            player -> Texts.tr(
                "commands.spawnpoint.success.single",
                pos.posX,
                pos.posY,
                pos.posZ,
                0.0F,
                0.0F,
                dimension,
                Commands.name(player)),
            count -> Texts.tr(
                "commands.spawnpoint.success.multiple",
                pos.posX,
                pos.posY,
                pos.posZ,
                0.0F,
                0.0F,
                dimension,
                count));
    }

    private static int setWorldSpawn(CommandSource source, ChunkCoordinates pos) {
        source.getWorld()
            .setSpawnLocation(pos.posX, pos.posY, pos.posZ);
        source.getServer()
            .getConfigurationManager()
            .sendPacketToAllPlayersInDimension(
                new S05PacketSpawnPosition(pos.posX, pos.posY, pos.posZ),
                source.getWorld().provider.dimensionId);
        source.sendSuccess(
            Texts.tr(
                "commands.setworldspawn.success",
                pos.posX,
                pos.posY,
                pos.posZ,
                0.0F,
                0.0F,
                Dimensions.id(source.getWorld())),
            true);
        return 1;
    }
}
