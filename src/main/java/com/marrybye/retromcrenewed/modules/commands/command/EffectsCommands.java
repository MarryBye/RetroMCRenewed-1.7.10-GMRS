package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.FloatArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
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
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;

/** What only the client shows: /playsound and /particle. 1.7.10 has no kinds of sounds and names of particles. */
final class EffectsCommands {

    private static final SimpleCommandExceptionType ERROR_TOO_FAR = Errors.simple("commands.playsound.failed");
    private static final SimpleCommandExceptionType ERROR_PARTICLE = Errors.simple("commands.particle.failed");
    private static final String[] SOURCES = { "master", "music", "record", "weather", "block", "hostile", "neutral",
        "player", "ambient", "voice", "ui" };
    /** Particles that a server of 1.7.10 can send. */
    private static final String[] PARTICLES = { "hugeexplosion", "largeexplode", "fireworksSpark", "bubble",
        "suspended", "depthsuspend", "townaura", "crit", "magicCrit", "smoke", "mobSpell", "mobSpellAmbient", "spell",
        "instantSpell", "witchMagic", "note", "portal", "enchantmenttable", "explode", "flame", "lava", "footstep",
        "splash", "wake", "largesmoke", "cloud", "reddust", "snowballpoof", "dripWater", "dripLava", "snowshovel",
        "slime", "heart", "angryVillager", "happyVillager" };

    private EffectsCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        // The client knows the sounds, so it suggests them itself.
        RequiredArgumentBuilder<CommandSource, String> sound = Commands
            .argument("sound", new NameArgument(NameArgument.Kind.SOUND))
            .executes(c -> playSound(c, caller(c), position(c), 1.0F, 1.0F, 0.0F));
        for (String source : SOURCES) {
            sound.then(
                Commands.literal(source)
                    .executes(c -> playSound(c, caller(c), position(c), 1.0F, 1.0F, 0.0F))
                    .then(
                        Commands.argument("targets", EntityArgument.players())
                            .executes(c -> playSound(c, targets(c), position(c), 1.0F, 1.0F, 0.0F))
                            .then(
                                Commands.argument("pos", PositionArgument.vec3())
                                    .executes(c -> playSound(c, targets(c), pos(c), 1.0F, 1.0F, 0.0F))
                                    .then(
                                        Commands.argument("volume", FloatArgumentType.floatArg(0.0F))
                                            .executes(
                                                c -> playSound(c, targets(c), pos(c), number(c, "volume"), 1.0F, 0.0F))
                                            .then(
                                                Commands.argument("pitch", FloatArgumentType.floatArg(0.0F, 2.0F))
                                                    .executes(
                                                        c -> playSound(
                                                            c,
                                                            targets(c),
                                                            pos(c),
                                                            number(c, "volume"),
                                                            number(c, "pitch"),
                                                            0.0F))
                                                    .then(
                                                        Commands
                                                            .argument(
                                                                "minVolume",
                                                                FloatArgumentType.floatArg(0.0F, 1.0F))
                                                            .executes(
                                                                c -> playSound(
                                                                    c,
                                                                    targets(c),
                                                                    pos(c),
                                                                    number(c, "volume"),
                                                                    number(c, "pitch"),
                                                                    number(c, "minVolume")))))))));
        }
        dispatcher.register(
            Commands.command("playsound", CommandSource.GAMEMASTERS)
                .then(sound));

        RequiredArgumentBuilder<CommandSource, Integer> count = Commands
            .argument("count", IntegerArgumentType.integer(0))
            .executes(c -> particle(c, false, CommandSource.getPlayers()));
        for (boolean force : new boolean[] { true, false }) count.then(
            Commands.literal(force ? "force" : "normal")
                .executes(c -> particle(c, force, CommandSource.getPlayers()))
                .then(
                    Commands.argument("viewers", EntityArgument.players())
                        .executes(c -> particle(c, force, EntityArgument.getPlayers(c, "viewers")))));
        dispatcher.register(
            Commands.command("particle", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("name", StringArgumentType.word())
                        .suggests((c, builder) -> Suggest.strings(builder, PARTICLES))
                        .executes(
                            c -> particle(
                                c,
                                position(c),
                                Vec3.createVectorHelper(0, 0, 0),
                                0.0F,
                                0,
                                false,
                                CommandSource.getPlayers()))
                        .then(
                            Commands.argument("pos", PositionArgument.vec3())
                                .executes(
                                    c -> particle(
                                        c,
                                        pos(c),
                                        Vec3.createVectorHelper(0, 0, 0),
                                        0.0F,
                                        0,
                                        false,
                                        CommandSource.getPlayers()))
                                .then(
                                    Commands.argument("delta", PositionArgument.exactVec3())
                                        .then(
                                            Commands.argument("speed", FloatArgumentType.floatArg(0.0F))
                                                .then(count))))));
    }

    private static List<EntityPlayerMP> caller(CommandContext<CommandSource> context) {
        EntityPlayerMP player = context.getSource()
            .getPlayer();
        return player == null ? Collections.emptyList() : Collections.singletonList(player);
    }

    private static List<EntityPlayerMP> targets(CommandContext<CommandSource> context) throws CommandSyntaxException {
        return EntityArgument.getPlayers(context, "targets");
    }

    private static Vec3 position(CommandContext<CommandSource> context) {
        return context.getSource()
            .getPosition();
    }

    private static Vec3 pos(CommandContext<CommandSource> context) {
        return PositionArgument.getVec3(context, "pos");
    }

    private static float number(CommandContext<CommandSource> context, String name) {
        return FloatArgumentType.getFloat(context, name);
    }

    private static int playSound(CommandContext<CommandSource> context, List<EntityPlayerMP> players, Vec3 position,
        float volume, float pitch, float minVolume) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        String sound = NameArgument.get(context, "sound");
        double range = volume > 1.0F ? 16.0F * volume : 16.0F;
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : players) {
            if (player.worldObj != source.getWorld()) continue;
            double dx = position.xCoord - player.posX;
            double dy = position.yCoord - player.posY;
            double dz = position.zCoord - player.posZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double x = position.xCoord;
            double y = position.yCoord;
            double z = position.zCoord;
            float loudness = volume;
            if (distance > range) {
                if (minVolume <= 0.0F) continue;
                x = player.posX + dx / distance * 2.0;
                y = player.posY + dy / distance * 2.0;
                z = player.posZ + dz / distance * 2.0;
                loudness = minVolume;
            }
            player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(sound, x, y, z, loudness, pitch));
            tracker.track(player);
        }
        return tracker.sendFeedback(
            source,
            true,
            ERROR_TOO_FAR,
            player -> Texts.tr("commands.playsound.success.single", sound, Commands.name(player)),
            count -> Texts.tr("commands.playsound.success.multiple", sound, count));
    }

    private static int particle(CommandContext<CommandSource> context, boolean force, List<EntityPlayerMP> players)
        throws CommandSyntaxException {
        return particle(
            context,
            pos(context),
            PositionArgument.getVec3(context, "delta"),
            number(context, "speed"),
            IntegerArgumentType.getInteger(context, "count"),
            force,
            players);
    }

    private static int particle(CommandContext<CommandSource> context, Vec3 position, Vec3 delta, float speed,
        int count, boolean force, List<EntityPlayerMP> players) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        double range = force ? 512.0 : 32.0;
        int result = 0;
        for (EntityPlayerMP player : players) {
            if (player.worldObj != context.getSource()
                .getWorld() || player.getDistanceSq(position.xCoord, position.yCoord, position.zCoord) > range * range)
                continue;
            player.playerNetServerHandler.sendPacket(
                new S2APacketParticles(
                    name,
                    (float) position.xCoord,
                    (float) position.yCoord,
                    (float) position.zCoord,
                    (float) delta.xCoord,
                    (float) delta.yCoord,
                    (float) delta.zCoord,
                    speed,
                    count));
            result++;
        }
        if (result == 0) throw ERROR_PARTICLE.create();
        context.getSource()
            .sendSuccess(Texts.tr("commands.particle.success", name), true);
        return result;
    }
}
