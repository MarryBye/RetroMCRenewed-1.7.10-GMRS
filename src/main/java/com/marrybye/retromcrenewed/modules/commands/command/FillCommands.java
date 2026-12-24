package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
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
import com.marrybye.retromcrenewed.modules.commands.arguments.BlockArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.block.BlockInput;

/** /setblock and /fill. */
final class FillCommands {

    private static final SimpleCommandExceptionType ERROR_SETBLOCK = Errors.simple("commands.setblock.failed");
    private static final SimpleCommandExceptionType ERROR_FILL = Errors.simple("commands.fill.failed");
    private static final Dynamic2CommandExceptionType ERROR_TOO_BIG = Errors.dynamic2("commands.fill.toobig");

    private enum Mode {
        REPLACE,
        OUTLINE,
        HOLLOW,
        DESTROY,
        KEEP,
        STRICT
    }

    private FillCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        RequiredArgumentBuilder<CommandSource, BlockInput> block = Commands.argument("block", new BlockArgument())
            .executes(c -> setBlock(c, Mode.REPLACE));
        for (Mode mode : new Mode[] { Mode.DESTROY, Mode.KEEP, Mode.REPLACE, Mode.STRICT })
            block.then(literal(mode).executes(c -> setBlock(c, mode)));
        dispatcher.register(
            Commands.command("setblock", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("pos", PositionArgument.blockPos())
                        .then(block)));
        dispatcher.register(
            Commands.command("fill", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("from", PositionArgument.blockPos())
                        .then(
                            Commands.argument("to", PositionArgument.blockPos())
                                .then(
                                    withModes(Commands.argument("block", new BlockArgument()), false).then(
                                        literal(Mode.REPLACE).executes(c -> fill(c, Mode.REPLACE, null))
                                            .then(withModes(Commands.argument("filter", new BlockArgument()), true)))
                                        .then(literal(Mode.KEEP).executes(c -> fill(c, Mode.KEEP, null)))))));
    }

    private static LiteralArgumentBuilder<CommandSource> literal(Mode mode) {
        return Commands.literal(
            mode.name()
                .toLowerCase(Locale.ROOT));
    }

    private static ArgumentBuilder<CommandSource, ?> withModes(ArgumentBuilder<CommandSource, ?> parent,
        boolean filtered) {
        Function<CommandContext<CommandSource>, BlockInput> filter = c -> filtered ? BlockArgument.get(c, "filter")
            : null;
        parent.executes(c -> fill(c, Mode.REPLACE, filter.apply(c)));
        for (Mode mode : new Mode[] { Mode.OUTLINE, Mode.HOLLOW, Mode.DESTROY, Mode.STRICT })
            parent.then(literal(mode).executes(c -> fill(c, mode, filter.apply(c))));
        return parent;
    }

    private static int setBlock(CommandContext<CommandSource> context, Mode mode) throws CommandSyntaxException {
        World world = context.getSource()
            .getWorld();
        ChunkCoordinates pos = PositionArgument.getLoadedBlock(context, "pos");
        BlockInput block = BlockArgument.get(context, "block");
        int x = pos.posX;
        int y = pos.posY;
        int z = pos.posZ;
        if (mode == Mode.KEEP && !world.isAirBlock(x, y, z)) throw ERROR_SETBLOCK.create();
        boolean needed = true;
        if (mode == Mode.DESTROY) {
            world.func_147480_a(x, y, z, true);
            needed = block.block != Blocks.air || !world.isAirBlock(x, y, z);
        }
        if (needed && !block.place(world, x, y, z, mode == Mode.STRICT)) throw ERROR_SETBLOCK.create();
        context.getSource()
            .sendSuccess(Texts.tr("commands.setblock.success", x, y, z), true);
        return 1;
    }

    private static int fill(CommandContext<CommandSource> context, Mode mode, BlockInput filter)
        throws CommandSyntaxException {
        Area area = new Area(
            PositionArgument.getLoadedBlock(context, "from"),
            PositionArgument.getLoadedBlock(context, "to"));
        if (area.size() > Area.MAX_BLOCKS) throw ERROR_TOO_BIG.create(Area.MAX_BLOCKS, area.size());
        World world = context.getSource()
            .getWorld();
        BlockInput block = BlockArgument.get(context, "block");
        List<int[]> changed = new ArrayList<>();
        int count = 0;
        for (int z = area.minZ; z <= area.maxZ; z++)
            for (int y = area.minY; y <= area.maxY; y++) for (int x = area.minX; x <= area.maxX; x++) {
                if (mode == Mode.KEEP && !world.isAirBlock(x, y, z)) continue;
                if (filter != null && !filter.matches(world, x, y, z)) continue;
                boolean affected = mode == Mode.DESTROY && world.func_147480_a(x, y, z, true);
                boolean inside = !area.isEdge(x, y, z);
                boolean placed;
                if (inside && mode == Mode.OUTLINE) placed = false;
                else if (inside && mode == Mode.HOLLOW) placed = world.setBlock(x, y, z, Blocks.air, 0, 2);
                else placed = block.place(world, x, y, z, true);
                if (placed) changed.add(new int[] { x, y, z });
                if (placed || affected) count++;
            }
        // The neighbours hear of it when everything stands.
        if (mode != Mode.STRICT) for (int[] pos : changed)
            world.notifyBlockChange(pos[0], pos[1], pos[2], world.getBlock(pos[0], pos[1], pos[2]));
        if (count == 0) throw ERROR_FILL.create();
        context.getSource()
            .sendSuccess(Texts.tr("commands.fill.success", count), true);
        return count;
    }
}
