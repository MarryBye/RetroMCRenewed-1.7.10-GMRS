package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.EntityAnchor;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.Vec2;
import com.marrybye.retromcrenewed.modules.commands.arguments.ChoiceArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.Coordinates;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.RotationArgument;

/** /teleport and /rotate. */
final class TeleportCommands {

    private static final SimpleCommandExceptionType ERROR_POSITION = Errors.simple("commands.teleport.invalidPosition");

    /** Where to look: null leaves the rotation. */
    private interface Target {

        Vec3 get(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private interface Action {

        int run(CommandContext<CommandSource> context, Target target) throws CommandSyntaxException;
    }

    private TeleportCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralCommandNode<CommandSource> teleport = dispatcher.register(
            Commands.command("teleport", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("location", PositionArgument.vec3())
                        .executes(c -> toPosition(c, self(c), null, null)))
                .then(
                    Commands.argument("destination", EntityArgument.entity())
                        .executes(c -> toEntity(c, self(c))))
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .then(
                            Commands.argument("location", PositionArgument.vec3())
                                .executes(c -> toPosition(c, targets(c), null, null))
                                .then(
                                    Commands.argument("rotation", new RotationArgument())
                                        .executes(
                                            c -> toPosition(c, targets(c), RotationArgument.get(c, "rotation"), null)))
                                .then(facing((c, target) -> toPosition(c, targets(c), null, target))))
                        .then(
                            Commands.argument("destination", EntityArgument.entity())
                                .executes(c -> toEntity(c, targets(c))))));
        dispatcher.register(
            Commands.command("tp", CommandSource.GAMEMASTERS)
                .redirect(teleport));
        dispatcher.register(
            Commands.command("rotate", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.argument("rotation", new RotationArgument())
                                .executes(c -> rotate(c, null)))
                        .then(facing(TeleportCommands::rotate))));
    }

    private static LiteralArgumentBuilder<CommandSource> facing(Action action) {
        return Commands.literal("facing")
            .then(
                Commands.literal("entity")
                    .then(
                        Commands.argument("facingEntity", EntityArgument.entity())
                            .executes(
                                c -> action.run(
                                    c,
                                    context -> EntityAnchor.FEET.apply(EntityArgument.getEntity(c, "facingEntity"))))
                            .then(
                                Commands.argument("facingAnchor", ChoiceArgument.anchor())
                                    .executes(
                                        c -> action.run(
                                            c,
                                            context -> ChoiceArgument.getAnchor(c, "facingAnchor")
                                                .apply(EntityArgument.getEntity(c, "facingEntity")))))))
            .then(
                Commands.argument("facingLocation", PositionArgument.vec3())
                    .executes(c -> action.run(c, context -> PositionArgument.getVec3(c, "facingLocation"))));
    }

    private static List<? extends Entity> self(CommandContext<CommandSource> context) throws CommandSyntaxException {
        return Collections.singletonList(
            context.getSource()
                .getEntityOrThrow());
    }

    private static List<? extends Entity> targets(CommandContext<CommandSource> context) throws CommandSyntaxException {
        return EntityArgument.getEntities(context, "targets");
    }

    private static int toEntity(CommandContext<CommandSource> context, List<? extends Entity> entities)
        throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "destination");
        Vec3 position = CommandSource.feet(target);
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : entities) {
            Teleports.teleport(
                entity,
                (WorldServer) target.worldObj,
                position.xCoord,
                position.yCoord,
                position.zCoord,
                target.rotationYaw,
                target.rotationPitch);
            tracker.track(entity);
        }
        return tracker.sendFeedback(
            context.getSource(),
            true,
            entity -> Texts.tr("commands.teleport.success.entity.single", Commands.name(entity), Commands.name(target)),
            count -> Texts.tr("commands.teleport.success.entity.multiple", count, Commands.name(target)));
    }

    private static int toPosition(CommandContext<CommandSource> context, List<? extends Entity> entities,
        Coordinates rotation, Target facing) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        Vec3 position = PositionArgument.getVec3(context, "location");
        if (!PositionArgument.isInBorder(position.xCoord, position.zCoord)) throw ERROR_POSITION.create();
        Vec2 angles = rotation == null ? null : rotation.getRotation(source);
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : entities) {
            Entity moved = Teleports.teleport(
                entity,
                source.getWorld(),
                position.xCoord,
                position.yCoord,
                position.zCoord,
                angles == null ? entity.rotationYaw : angles.y,
                angles == null ? entity.rotationPitch : angles.x);
            if (facing != null) Teleports.lookAt(moved, facing.get(context));
            tracker.track(entity);
        }
        String x = format(position.xCoord);
        String y = format(position.yCoord);
        String z = format(position.zCoord);
        return tracker.sendFeedback(
            source,
            true,
            entity -> Texts.tr("commands.teleport.success.location.single", Commands.name(entity), x, y, z),
            count -> Texts.tr("commands.teleport.success.location.multiple", count, x, y, z));
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%f", value);
    }

    private static int rotate(CommandContext<CommandSource> context, Target facing) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "target");
        if (facing != null) {
            Teleports.lookAt(entity, facing.get(context));
        } else {
            Vec2 rotation = RotationArgument.get(context, "rotation")
                .getRotation(context.getSource());
            Teleports.rotate(entity, rotation.y, rotation.x);
        }
        context.getSource()
            .sendSuccess(Texts.tr("commands.rotate.success", Commands.name(entity)), true);
        return 1;
    }
}
