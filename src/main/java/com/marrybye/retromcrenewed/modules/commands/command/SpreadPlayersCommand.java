package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.BoolArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.FloatArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;

final class SpreadPlayersCommand {

    private static final int MAX_ITERATIONS = 10000;
    private static final Dynamic2CommandExceptionType ERROR_HEIGHT = Errors
        .dynamic2("commands.spreadplayers.failed.invalid.height");

    private SpreadPlayersCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("spreadplayers", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("center", PositionArgument.vec2())
                        .then(
                            Commands.argument("spreadDistance", FloatArgumentType.floatArg(0.0F))
                                .then(
                                    withTargets(
                                        Commands.argument("maxRange", FloatArgumentType.floatArg(1.0F)),
                                        c -> c.getSource()
                                            .getWorld()
                                            .getHeight()).then(
                                                Commands.literal("under")
                                                    .then(
                                                        withTargets(
                                                            Commands
                                                                .argument("maxHeight", IntegerArgumentType.integer()),
                                                            c -> IntegerArgumentType.getInteger(c, "maxHeight"))))))));
    }

    private static ArgumentBuilder<CommandSource, ?> withTargets(ArgumentBuilder<CommandSource, ?> parent,
        Function<CommandContext<CommandSource>, Integer> height) {
        return parent.then(
            Commands.argument("respectTeams", BoolArgumentType.bool())
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .executes(c -> spread(c, height.apply(c)))));
    }

    private static Team team(Entity entity) {
        return entity instanceof EntityPlayer player ? player.getTeam() : null;
    }

    private static int spread(CommandContext<CommandSource> context, int maxHeight) throws CommandSyntaxException {
        Vec3 center = PositionArgument.getVec3(context, "center");
        float distance = FloatArgumentType.getFloat(context, "spreadDistance");
        float range = FloatArgumentType.getFloat(context, "maxRange");
        boolean teams = BoolArgumentType.getBool(context, "respectTeams");
        List<? extends Entity> entities = EntityArgument.getEntities(context, "targets");
        WorldServer world = context.getSource()
            .getWorld();
        if (maxHeight < 0) throw ERROR_HEIGHT.create(maxHeight, 0);

        Random random = new Random();
        double minX = center.xCoord - range;
        double minZ = center.zCoord - range;
        double maxX = center.xCoord + range;
        double maxZ = center.zCoord + range;
        Set<Team> allTeams = new HashSet<>();
        for (Entity entity : entities) allTeams.add(team(entity));
        Place[] places = new Place[teams ? allTeams.size() : entities.size()];
        for (int i = 0; i < places.length; i++) {
            places[i] = new Place();
            places[i].randomize(random, minX, minZ, maxX, maxZ);
        }

        String kind = teams ? "teams" : "entities";
        boolean unfinished = true;
        double closest = 0.0;
        for (int i = 0; i < MAX_ITERATIONS && unfinished; i++) {
            unfinished = false;
            closest = Float.MAX_VALUE;
            for (Place place : places) {
                int near = 0;
                Place average = new Place();
                for (Place other : places) {
                    if (other == place) continue;
                    double apart = place.distance(other);
                    closest = Math.min(apart, closest);
                    if (apart >= distance) continue;
                    near++;
                    average.x += other.x - place.x;
                    average.z += other.z - place.z;
                }
                if (near > 0) {
                    average.x /= near;
                    average.z /= near;
                    double length = Math.sqrt(average.x * average.x + average.z * average.z);
                    if (length > 0.0) {
                        place.x -= average.x / length;
                        place.z -= average.z / length;
                    } else {
                        place.randomize(random, minX, minZ, maxX, maxZ);
                    }
                    unfinished = true;
                }
                unfinished |= place.clamp(minX, minZ, maxX, maxZ);
            }
            if (!unfinished) for (Place place : places) if (!place.isSafe(world, maxHeight)) {
                place.randomize(random, minX, minZ, maxX, maxZ);
                unfinished = true;
            }
        }
        if (closest == Float.MAX_VALUE) closest = 0.0;
        if (unfinished) throw new SimpleCommandExceptionType(
            Texts.message(
                "commands.spreadplayers.failed." + kind,
                places.length,
                (float) center.xCoord,
                (float) center.zCoord,
                format(closest))).create();

        double sum = 0.0;
        int next = 0;
        Map<Team, Place> teamPlaces = new HashMap<>();
        for (Entity entity : entities) {
            Place place = teams ? teamPlaces.get(team(entity)) : null;
            if (place == null) {
                place = places[next++];
                teamPlaces.put(team(entity), place);
            }
            Teleports.teleport(
                entity,
                world,
                MathHelper.floor_double(place.x) + 0.5,
                place.height(world, maxHeight),
                MathHelper.floor_double(place.z) + 0.5,
                entity.rotationYaw,
                entity.rotationPitch);
            double nearest = Double.MAX_VALUE;
            for (Place other : places) if (other != place) nearest = Math.min(nearest, place.distance(other));
            sum += nearest;
        }
        context.getSource()
            .sendSuccess(
                Texts.tr(
                    "commands.spreadplayers.success." + kind,
                    places.length,
                    (float) center.xCoord,
                    (float) center.zCoord,
                    format(places.length < 2 ? 0.0 : sum / entities.size())),
                true);
        return places.length;
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static final class Place {

        double x;
        double z;

        double distance(Place other) {
            double dx = this.x - other.x;
            double dz = this.z - other.z;
            return Math.sqrt(dx * dx + dz * dz);
        }

        boolean clamp(double minX, double minZ, double maxX, double maxZ) {
            double newX = Math.max(minX, Math.min(maxX, this.x));
            double newZ = Math.max(minZ, Math.min(maxZ, this.z));
            boolean changed = newX != this.x || newZ != this.z;
            this.x = newX;
            this.z = newZ;
            return changed;
        }

        void randomize(Random random, double minX, double minZ, double maxX, double maxZ) {
            this.x = minX + random.nextDouble() * (maxX - minX);
            this.z = minZ + random.nextDouble() * (maxZ - minZ);
        }

        private Block block(World world, int y) {
            return world.getBlock(MathHelper.floor_double(this.x), y, MathHelper.floor_double(this.z));
        }

        /** The highest block with two blocks of air above. */
        int height(World world, int maxHeight) {
            boolean air2 = block(world, maxHeight + 1).getMaterial() == Material.air;
            boolean air1 = block(world, maxHeight).getMaterial() == Material.air;
            for (int y = maxHeight - 1; y >= 0; y--) {
                boolean air = block(world, y).getMaterial() == Material.air;
                if (!air && air1 && air2) return y + 1;
                air2 = air1;
                air1 = air;
            }
            return maxHeight + 1;
        }

        boolean isSafe(World world, int maxHeight) {
            int y = height(world, maxHeight) - 1;
            Material material = block(world, y).getMaterial();
            return y < maxHeight && !material.isLiquid() && material != Material.fire;
        }
    }
}
