package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.DoubleFunction;
import java.util.function.UnaryOperator;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.DoubleArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.EntityAnchor;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResultCallback;
import com.marrybye.retromcrenewed.modules.commands.Vec2;
import com.marrybye.retromcrenewed.modules.commands.arguments.BlockArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.Bounds;
import com.marrybye.retromcrenewed.modules.commands.arguments.ChoiceArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameIdArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NbtPathArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.RangeArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.RotationArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.ScoreHolderArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.SwizzleArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtPath;

/**
 * Without what 1.7.10 has nothing for: boss bars, functions, predicates, stopwatches and slots.
 */
final class ExecuteCommand {

    private static final Dynamic2CommandExceptionType ERROR_TOO_BIG = Errors.dynamic2("commands.execute.blocks.toobig");
    private static final SimpleCommandExceptionType ERROR_FAILED = Errors.simple("commands.execute.conditional.fail");
    private static final DynamicCommandExceptionType ERROR_FAILED_COUNT = Errors
        .dynamic("commands.execute.conditional.fail_count");

    private interface Condition {

        boolean test(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private interface Counter {

        int count(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private interface Comparison {

        boolean test(int a, int b);
    }

    private interface Each {

        CommandSource apply(CommandSource source, Entity entity) throws CommandSyntaxException;
    }

    private ExecuteCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralCommandNode<CommandSource> execute = dispatcher
            .register(Commands.command("execute", CommandSource.GAMEMASTERS));
        LiteralArgumentBuilder<CommandSource> on = Commands.literal("on");
        relation(on, execute, "owner", e -> e instanceof IEntityOwnable pet ? pet.getOwner() : null);
        relation(on, execute, "leasher", e -> e instanceof EntityLiving mob ? mob.getLeashedToEntity() : null);
        relation(on, execute, "target", ExecuteCommand::targetOf);
        relation(on, execute, "attacker", e -> e instanceof EntityLivingBase living ? living.getAITarget() : null);
        relation(on, execute, "vehicle", e -> e.ridingEntity);
        relation(on, execute, "controller", e -> e.riddenByEntity);
        relation(on, execute, "origin", ExecuteCommand::originOf);
        relation(on, execute, "passengers", e -> e.riddenByEntity);
        dispatcher.register(
            Commands.command("execute", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("run")
                        .redirect(
                            Commands.getDispatcher()
                                .getRoot()))
                .then(conditions(execute, Commands.literal("if"), true))
                .then(conditions(execute, Commands.literal("unless"), false))
                .then(
                    Commands.literal("as")
                        .then(forEach(execute, CommandSource::withEntity)))
                .then(
                    Commands.literal("at")
                        .then(
                            forEach(
                                execute,
                                (source, entity) -> source.withWorld((WorldServer) entity.worldObj)
                                    .withPosition(CommandSource.feet(entity))
                                    .withRotation(new Vec2(entity.rotationPitch, entity.rotationYaw)))))
                .then(
                    Commands.literal("store")
                        .then(store(execute, Commands.literal("result"), true))
                        .then(store(execute, Commands.literal("success"), false)))
                .then(
                    Commands.literal("positioned")
                        .then(
                            Commands.argument("pos", PositionArgument.vec3())
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .withPosition(PositionArgument.getVec3(c, "pos"))
                                        .withAnchor(EntityAnchor.FEET)))
                        .then(
                            Commands.literal("as")
                                .then(
                                    forEach(
                                        execute,
                                        (source, entity) -> source.withPosition(CommandSource.feet(entity)))))
                        .then(
                            Commands.literal("over")
                                .then(
                                    Commands
                                        .argument(
                                            "heightmap",
                                            new ChoiceArgument(
                                                "argument.enum.invalid",
                                                "world_surface",
                                                "motion_blocking",
                                                "motion_blocking_no_leaves",
                                                "ocean_floor"))
                                        .redirect(execute, ExecuteCommand::positionedOver))))
                .then(
                    Commands.literal("rotated")
                        .then(
                            Commands.argument("rot", new RotationArgument())
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .withRotation(
                                            RotationArgument.get(c, "rot")
                                                .getRotation(c.getSource()))))
                        .then(
                            Commands.literal("as")
                                .then(
                                    forEach(
                                        execute,
                                        (source, entity) -> source
                                            .withRotation(new Vec2(entity.rotationPitch, entity.rotationYaw))))))
                .then(
                    Commands.literal("facing")
                        .then(
                            Commands.literal("entity")
                                .then(
                                    Commands.argument("targets", EntityArgument.entities())
                                        .then(
                                            Commands.argument("anchor", ChoiceArgument.anchor())
                                                .fork(execute, c -> {
                                                    EntityAnchor anchor = ChoiceArgument.getAnchor(c, "anchor");
                                                    return apply(
                                                        c,
                                                        (source, entity) -> source.facing(anchor.apply(entity)));
                                                }))))
                        .then(
                            Commands.argument("pos", PositionArgument.vec3())
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .facing(PositionArgument.getVec3(c, "pos")))))
                .then(
                    Commands.literal("align")
                        .then(
                            Commands.argument("axes", new SwizzleArgument())
                                .redirect(execute, c -> {
                                    int axes = c.getArgument("axes", Integer.class);
                                    Vec3 at = c.getSource()
                                        .getPosition();
                                    return c.getSource()
                                        .withPosition(
                                            Vec3.createVectorHelper(
                                                (axes & 1) != 0 ? Math.floor(at.xCoord) : at.xCoord,
                                                (axes & 2) != 0 ? Math.floor(at.yCoord) : at.yCoord,
                                                (axes & 4) != 0 ? Math.floor(at.zCoord) : at.zCoord));
                                })))
                .then(
                    Commands.literal("anchored")
                        .then(
                            Commands.argument("anchor", ChoiceArgument.anchor())
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .withAnchor(ChoiceArgument.getAnchor(c, "anchor")))))
                .then(
                    Commands.literal("in")
                        .then(
                            Commands.argument("dimension", new NameArgument(NameArgument.Kind.DIMENSION))
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .withWorld(NameArgument.getDimension(c, "dimension")))))
                .then(
                    Commands.literal("summon")
                        .then(
                            Commands.argument("entity", new GameIdArgument(GameIdArgument.Kind.ENTITY))
                                .redirect(
                                    execute,
                                    c -> c.getSource()
                                        .withEntity(
                                            SummonCommand.summon(
                                                c.getSource(),
                                                (Class<?>) c.getArgument("entity", Object.class),
                                                c.getSource()
                                                    .getPosition(),
                                                null)))))
                .then(on));
    }

    private static List<CommandSource> apply(CommandContext<CommandSource> context, Each function)
        throws CommandSyntaxException {
        List<CommandSource> result = new ArrayList<>();
        for (Entity entity : EntityArgument.getOptionalEntities(context, "targets"))
            result.add(function.apply(context.getSource(), entity));
        return result;
    }

    private static ArgumentBuilder<CommandSource, ?> forEach(CommandNode<CommandSource> execute, Each function) {
        return Commands.argument("targets", EntityArgument.entities())
            .fork(execute, c -> apply(c, function));
    }

    private static void relation(LiteralArgumentBuilder<CommandSource> on, CommandNode<CommandSource> execute,
        String name, UnaryOperator<Entity> relation) {
        on.then(
            Commands.literal(name)
                .fork(execute, c -> {
                    Entity entity = c.getSource()
                        .getEntity();
                    Entity other = entity == null ? null : relation.apply(entity);
                    return other == null || other.isDead ? Collections.emptyList()
                        : Collections.singletonList(
                            c.getSource()
                                .withEntity(other));
                }));
    }

    private static Entity targetOf(Entity entity) {
        if (entity instanceof EntityLiving mob && mob.getAttackTarget() != null) return mob.getAttackTarget();
        // Mobs of 1.7.10 without tasks have their target here.
        return entity instanceof EntityCreature creature ? creature.getEntityToAttack() : null;
    }

    private static Entity originOf(Entity entity) {
        if (entity instanceof EntityArrow arrow) return arrow.shootingEntity;
        if (entity instanceof EntityThrowable thrown) return thrown.getThrower();
        if (entity instanceof EntityFireball fireball) return fireball.shootingEntity;
        return entity instanceof EntityTNTPrimed tnt ? tnt.getTntPlacedBy() : null;
    }

    private static CommandSource positionedOver(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        Vec3 at = source.getPosition();
        World world = source.getWorld();
        int x = MathHelper.floor_double(at.xCoord);
        int z = MathHelper.floor_double(at.zCoord);
        if (!world.blockExists(x, 0, z)) throw PositionArgument.ERROR_NOT_LOADED.create();
        String map = context.getArgument("heightmap", String.class);
        int y = world.getHeight();
        while (y > 0 && !counts(world.getBlock(x, y - 1, z), map)) y--;
        return source.withPosition(Vec3.createVectorHelper(at.xCoord, y, at.zCoord));
    }

    private static boolean counts(Block block, String map) {
        Material material = block.getMaterial();
        return switch (map) {
            case "world_surface" -> material != Material.air;
            case "ocean_floor" -> material.blocksMovement();
            case "motion_blocking_no_leaves" -> (material.blocksMovement() || material.isLiquid())
                && material != Material.leaves;
            default -> material.blocksMovement() || material.isLiquid();
        };
    }

    private static LiteralArgumentBuilder<CommandSource> store(CommandNode<CommandSource> execute,
        LiteralArgumentBuilder<CommandSource> literal, boolean result) {
        literal.then(
            Commands.literal("score")
                .then(
                    Commands.argument("targets", new ScoreHolderArgument(true))
                        .then(
                            Commands.argument("objective", new NameArgument(NameArgument.Kind.OBJECTIVE))
                                .redirect(execute, c -> {
                                    Collection<String> names = ScoreHolderArgument.getNames(c, "targets");
                                    ScoreObjective objective = NameArgument.getObjective(c, "objective");
                                    Scoreboard board = Scores.board(c.getSource());
                                    return with(c.getSource(), (success, value) -> {
                                        int stored = result ? value : success ? 1 : 0;
                                        for (String name : names) board.func_96529_a(name, objective)
                                            .setScorePoints(stored);
                                    });
                                }))));
        for (DataProvider provider : DataCommands.TARGETS) provider.wrap(literal, p -> {
            RequiredArgumentBuilder<CommandSource, NbtPath> path = provider.path("path");
            storeAs(path, execute, provider, result, "int", v -> new NBTTagInt((int) v));
            storeAs(path, execute, provider, result, "float", v -> new NBTTagFloat((float) v));
            storeAs(path, execute, provider, result, "short", v -> new NBTTagShort((short) (int) v));
            storeAs(path, execute, provider, result, "long", v -> new NBTTagLong((long) v));
            storeAs(path, execute, provider, result, "double", NBTTagDouble::new);
            storeAs(path, execute, provider, result, "byte", v -> new NBTTagByte((byte) (int) v));
            return p.then(path);
        });
        return literal;
    }

    private static void storeAs(ArgumentBuilder<CommandSource, ?> path, CommandNode<CommandSource> execute,
        DataProvider provider, boolean result, String type, DoubleFunction<NBTBase> constructor) {
        path.then(
            Commands.literal(type)
                .then(
                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                        .redirect(execute, c -> {
                            DataProvider.Access access = provider.access(c);
                            NbtPath at = NbtPathArgument.get(c, "path");
                            double scale = DoubleArgumentType.getDouble(c, "scale");
                            return with(c.getSource(), (success, value) -> {
                                try {
                                    NBTTagCompound data = access.read();
                                    at.set(data, constructor.apply((result ? value : success ? 1 : 0) * scale));
                                    access.write(data);
                                } catch (CommandSyntaxException e) {
                                    // 26.4 is silent about it as well.
                                }
                            });
                        })));
    }

    private static CommandSource with(CommandSource source, ResultCallback callback) {
        return source.withCallback(
            source.getCallback()
                .and(callback));
    }

    private static Collection<CommandSource> expect(CommandContext<CommandSource> context, boolean expected,
        boolean result) {
        return result == expected ? Collections.singletonList(context.getSource()) : Collections.emptyList();
    }

    private static int pass(CommandContext<CommandSource> context) {
        context.getSource()
            .sendSuccess(Texts.tr("commands.execute.conditional.pass"), false);
        return 1;
    }

    private static ArgumentBuilder<CommandSource, ?> condition(CommandNode<CommandSource> execute,
        ArgumentBuilder<CommandSource, ?> argument, boolean expected, Condition condition) {
        return argument.fork(execute, c -> expect(c, expected, condition.test(c)))
            .executes(c -> {
                if (condition.test(c) != expected) throw ERROR_FAILED.create();
                return pass(c);
            });
    }

    private static ArgumentBuilder<CommandSource, ?> counting(CommandNode<CommandSource> execute,
        ArgumentBuilder<CommandSource, ?> argument, boolean expected, Counter counter) {
        return argument.fork(execute, c -> expect(c, expected, counter.count(c) > 0))
            .executes(c -> {
                int count = counter.count(c);
                if (!expected) {
                    if (count > 0) throw ERROR_FAILED_COUNT.create(count);
                    return pass(c);
                }
                if (count <= 0) throw ERROR_FAILED.create();
                c.getSource()
                    .sendSuccess(Texts.tr("commands.execute.conditional.pass_count", count), false);
                return count;
            });
    }

    private static ArgumentBuilder<CommandSource, ?> conditions(CommandNode<CommandSource> execute,
        LiteralArgumentBuilder<CommandSource> parent, boolean expected) {
        RequiredArgumentBuilder<CommandSource, String> objective = Commands
            .argument("targetObjective", new NameArgument(NameArgument.Kind.OBJECTIVE));
        compare(objective, execute, expected, "=", (a, b) -> a == b);
        compare(objective, execute, expected, "<", (a, b) -> a < b);
        compare(objective, execute, expected, "<=", (a, b) -> a <= b);
        compare(objective, execute, expected, ">", (a, b) -> a > b);
        compare(objective, execute, expected, ">=", (a, b) -> a >= b);
        objective.then(
            Commands.literal("matches")
                .then(condition(execute, Commands.argument("range", new RangeArgument(true)), expected, c -> {
                    Score score = score(c, "target", "targetObjective");
                    return score != null && c.getArgument("range", Bounds.class)
                        .matches(score.getScorePoints());
                })));
        parent.then(
            Commands.literal("block")
                .then(
                    Commands.argument("pos", PositionArgument.blockPos())
                        .then(condition(execute, Commands.argument("block", new BlockArgument()), expected, c -> {
                            ChunkCoordinates pos = PositionArgument.getLoadedBlock(c, "pos");
                            return BlockArgument.get(c, "block")
                                .matches(
                                    c.getSource()
                                        .getWorld(),
                                    pos.posX,
                                    pos.posY,
                                    pos.posZ);
                        }))))
            .then(
                Commands.literal("biome")
                    .then(
                        Commands.argument("pos", PositionArgument.blockPos())
                            .then(
                                condition(
                                    execute,
                                    Commands.argument("biome", new GameIdArgument(GameIdArgument.Kind.BIOME)),
                                    expected,
                                    c -> {
                                        ChunkCoordinates pos = PositionArgument.getLoadedBlock(c, "pos");
                                        return c.getSource()
                                            .getWorld()
                                            .getBiomeGenForCoords(pos.posX, pos.posZ)
                                            == c.getArgument("biome", Object.class);
                                    }))))
            .then(
                Commands.literal("loaded")
                    .then(condition(execute, Commands.argument("pos", PositionArgument.blockPos()), expected, c -> {
                        ChunkCoordinates pos = PositionArgument.getBlock(c, "pos");
                        return c.getSource()
                            .getWorld()
                            .getChunkProvider()
                            .chunkExists(pos.posX >> 4, pos.posZ >> 4);
                    })))
            .then(
                Commands.literal("dimension")
                    .then(
                        condition(
                            execute,
                            Commands.argument("dimension", new NameArgument(NameArgument.Kind.DIMENSION)),
                            expected,
                            c -> NameArgument.getDimension(c, "dimension") == c.getSource()
                                .getWorld())))
            .then(
                Commands.literal("score")
                    .then(
                        Commands.argument("target", new ScoreHolderArgument(false))
                            .then(objective)))
            .then(
                Commands.literal("blocks")
                    .then(
                        Commands.argument("start", PositionArgument.blockPos())
                            .then(
                                Commands.argument("end", PositionArgument.blockPos())
                                    .then(
                                        Commands.argument("destination", PositionArgument.blockPos())
                                            .then(regions(execute, "all", expected, false))
                                            .then(regions(execute, "masked", expected, true))))))
            .then(
                Commands.literal("entity")
                    .then(
                        counting(
                            execute,
                            Commands.argument("entities", EntityArgument.entities()),
                            expected,
                            c -> EntityArgument.getOptionalEntities(c, "entities")
                                .size())));
        for (DataProvider provider : DataCommands.SOURCES) parent.then(
            provider.wrap(
                Commands.literal("data"),
                p -> p.then(
                    counting(
                        execute,
                        provider.path("path"),
                        expected,
                        c -> NbtPathArgument.get(c, "path")
                            .count(
                                provider.access(c)
                                    .read())))));
        return parent;
    }

    private static Score score(CommandContext<CommandSource> context, String holder, String objective)
        throws CommandSyntaxException {
        return Scores.find(
            Scores.board(context.getSource()),
            ScoreHolderArgument.getName(context, holder),
            NameArgument.getObjective(context, objective));
    }

    private static void compare(ArgumentBuilder<CommandSource, ?> parent, CommandNode<CommandSource> execute,
        boolean expected, String sign, Comparison comparison) {
        parent.then(
            Commands.literal(sign)
                .then(
                    Commands.argument("source", new ScoreHolderArgument(false))
                        .then(
                            condition(
                                execute,
                                Commands.argument("sourceObjective", new NameArgument(NameArgument.Kind.OBJECTIVE)),
                                expected,
                                c -> {
                                    Score a = score(c, "target", "targetObjective");
                                    Score b = score(c, "source", "sourceObjective");
                                    return a != null && b != null
                                        && comparison.test(a.getScorePoints(), b.getScorePoints());
                                }))));
    }

    private static ArgumentBuilder<CommandSource, ?> regions(CommandNode<CommandSource> execute, String name,
        boolean expected, boolean skipAir) {
        // Regions of nothing but air are equal, with a count of 0.
        return Commands.literal(name)
            .fork(execute, c -> expect(c, expected, compareRegions(c, skipAir) >= 0))
            .executes(c -> {
                int count = compareRegions(c, skipAir);
                if (!expected) {
                    if (count >= 0) throw ERROR_FAILED_COUNT.create(count);
                    return pass(c);
                }
                if (count < 0) throw ERROR_FAILED.create();
                c.getSource()
                    .sendSuccess(Texts.tr("commands.execute.conditional.pass_count", count), false);
                return count;
            });
    }

    /** Returns the number of blocks, or -1 if the regions differ. */
    private static int compareRegions(CommandContext<CommandSource> context, boolean skipAir)
        throws CommandSyntaxException {
        World world = context.getSource()
            .getWorld();
        Area from = new Area(
            PositionArgument.getLoadedBlock(context, "start"),
            PositionArgument.getLoadedBlock(context, "end"));
        Area to = from.movedTo(PositionArgument.getLoadedBlock(context, "destination"));
        if (from.size() > Area.MAX_BLOCKS) throw ERROR_TOO_BIG.create(Area.MAX_BLOCKS, from.size());
        int count = 0;
        for (int z = from.minZ; z <= from.maxZ; z++)
            for (int y = from.minY; y <= from.maxY; y++) for (int x = from.minX; x <= from.maxX; x++) {
                Block block = world.getBlock(x, y, z);
                if (skipAir && block == Blocks.air) continue;
                int otherX = x + to.minX - from.minX;
                int otherY = y + to.minY - from.minY;
                int otherZ = z + to.minZ - from.minZ;
                if (block != world.getBlock(otherX, otherY, otherZ)
                    || world.getBlockMetadata(x, y, z) != world.getBlockMetadata(otherX, otherY, otherZ)
                    || !sameTile(world.getTileEntity(x, y, z), world.getTileEntity(otherX, otherY, otherZ))) return -1;
                count++;
            }
        return count;
    }

    private static boolean sameTile(TileEntity a, TileEntity b) {
        if (a == null) return true;
        return b != null && a.getClass() == b.getClass() && content(a).equals(content(b));
    }

    private static NBTTagCompound content(TileEntity tile) {
        NBTTagCompound data = new NBTTagCompound();
        tile.writeToNBT(data);
        data.removeTag("x");
        data.removeTag("y");
        data.removeTag("z");
        return data;
    }
}
