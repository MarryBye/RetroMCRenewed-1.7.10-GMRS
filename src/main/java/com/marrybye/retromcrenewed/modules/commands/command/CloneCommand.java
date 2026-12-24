package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.BlockArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.block.BlockInput;

final class CloneCommand {

    private static final SimpleCommandExceptionType ERROR_OVERLAP = Errors.simple("commands.clone.overlap");
    private static final SimpleCommandExceptionType ERROR_FAILED = Errors.simple("commands.clone.failed");
    private static final SimpleCommandExceptionType ERROR_NOT_LOADED = Errors.simple("argument.pos.unloaded");
    private static final Dynamic2CommandExceptionType ERROR_TOO_BIG = Errors.dynamic2("commands.clone.toobig");

    private enum Mode {
        FORCE,
        MOVE,
        NORMAL
    }

    private enum Filter {
        ALL,
        NO_AIR,
        GIVEN
    }

    private static final class Copy {

        final int x;
        final int y;
        final int z;
        final Block block;
        final int metadata;
        final NBTTagCompound tile;

        Copy(int x, int y, int z, Block block, int metadata, NBTTagCompound tile) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
            this.metadata = metadata;
            this.tile = tile;
        }
    }

    private CloneCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("clone", CommandSource.GAMEMASTERS)
                .then(begin(false))
                .then(
                    Commands.literal("from")
                        .then(
                            Commands.argument("sourceDimension", new NameArgument(NameArgument.Kind.DIMENSION))
                                .then(begin(true)))));
    }

    private static ArgumentBuilder<CommandSource, ?> begin(boolean from) {
        return Commands.argument("begin", PositionArgument.blockPos())
            .then(
                Commands.argument("end", PositionArgument.blockPos())
                    .then(destination(from, false))
                    .then(
                        Commands.literal("to")
                            .then(
                                Commands.argument("targetDimension", new NameArgument(NameArgument.Kind.DIMENSION))
                                    .then(destination(from, true)))));
    }

    private static ArgumentBuilder<CommandSource, ?> destination(boolean from, boolean to) {
        return withFilters(Commands.argument("destination", PositionArgument.blockPos()), from, to, false)
            .then(withFilters(Commands.literal("strict"), from, to, true));
    }

    private static ArgumentBuilder<CommandSource, ?> withFilters(ArgumentBuilder<CommandSource, ?> parent, boolean from,
        boolean to, boolean strict) {
        return parent.executes(c -> clone(c, from, to, strict, Filter.ALL, Mode.NORMAL))
            .then(withModes(Commands.literal("replace"), from, to, strict, Filter.ALL))
            .then(withModes(Commands.literal("masked"), from, to, strict, Filter.NO_AIR))
            .then(
                Commands.literal("filtered")
                    .then(withModes(Commands.argument("filter", new BlockArgument()), from, to, strict, Filter.GIVEN)));
    }

    private static ArgumentBuilder<CommandSource, ?> withModes(ArgumentBuilder<CommandSource, ?> parent, boolean from,
        boolean to, boolean strict, Filter filter) {
        parent.executes(c -> clone(c, from, to, strict, filter, Mode.NORMAL));
        for (Mode mode : Mode.values()) parent.then(
            Commands.literal(
                mode.name()
                    .toLowerCase(Locale.ROOT))
                .executes(c -> clone(c, from, to, strict, filter, mode)));
        return parent;
    }

    private static int clone(CommandContext<CommandSource> context, boolean from, boolean to, boolean strict,
        Filter filter, Mode mode) throws CommandSyntaxException {
        WorldServer here = context.getSource()
            .getWorld();
        WorldServer source = from ? NameArgument.getDimension(context, "sourceDimension") : here;
        WorldServer target = to ? NameArgument.getDimension(context, "targetDimension") : here;
        Area area = new Area(PositionArgument.getBlock(context, "begin"), PositionArgument.getBlock(context, "end"));
        Area destination = area.movedTo(PositionArgument.getBlock(context, "destination"));
        if (mode == Mode.NORMAL && source == target && destination.intersects(area)) throw ERROR_OVERLAP.create();
        if (area.size() > Area.MAX_BLOCKS) throw ERROR_TOO_BIG.create(Area.MAX_BLOCKS, area.size());
        if (!area.isLoaded(source) || !destination.isLoaded(target)) throw ERROR_NOT_LOADED.create();

        BlockInput wanted = filter == Filter.GIVEN ? BlockArgument.get(context, "filter") : null;
        int moveX = destination.minX - area.minX;
        int moveY = destination.minY - area.minY;
        int moveZ = destination.minZ - area.minZ;
        // Torches and the like come last, when what they hang on stands.
        List<Copy> solid = new ArrayList<>();
        List<Copy> tiles = new ArrayList<>();
        List<Copy> others = new ArrayList<>();
        for (int z = area.minZ; z <= area.maxZ; z++)
            for (int y = area.minY; y <= area.maxY; y++) for (int x = area.minX; x <= area.maxX; x++) {
                if (filter == Filter.NO_AIR && source.isAirBlock(x, y, z)) continue;
                if (wanted != null && !wanted.matches(source, x, y, z)) continue;
                Block block = source.getBlock(x, y, z);
                TileEntity tile = source.getTileEntity(x, y, z);
                NBTTagCompound data = null;
                if (tile != null) tile.writeToNBT(data = new NBTTagCompound());
                Copy copy = new Copy(x + moveX, y + moveY, z + moveZ, block, source.getBlockMetadata(x, y, z), data);
                (data != null ? tiles : block.isOpaqueCube() || block.renderAsNormalBlock() ? solid : others).add(copy);
            }
        List<Copy> all = new ArrayList<>(solid);
        all.addAll(tiles);
        all.addAll(others);

        if (mode == Mode.MOVE) {
            for (int i = all.size() - 1; i >= 0; i--) {
                Copy copy = all.get(i);
                source.removeTileEntity(copy.x - moveX, copy.y - moveY, copy.z - moveZ);
                source.setBlock(copy.x - moveX, copy.y - moveY, copy.z - moveZ, Blocks.air, 0, 2);
            }
            if (!strict) for (Copy copy : all)
                source.notifyBlockChange(copy.x - moveX, copy.y - moveY, copy.z - moveZ, Blocks.air);
        }
        int count = 0;
        for (Copy copy : all) {
            boolean changed = target.getBlock(copy.x, copy.y, copy.z) != copy.block
                || target.getBlockMetadata(copy.x, copy.y, copy.z) != copy.metadata;
            if (changed || copy.tile != null) target.removeTileEntity(copy.x, copy.y, copy.z);
            if (changed) target.setBlock(copy.x, copy.y, copy.z, copy.block, copy.metadata, 2);
            // Some blocks change themselves when they are placed.
            target.setBlockMetadataWithNotify(copy.x, copy.y, copy.z, copy.metadata, 2);
            TileEntity tile = copy.tile == null ? null : target.getTileEntity(copy.x, copy.y, copy.z);
            if (tile != null) {
                copy.tile.setInteger("x", copy.x);
                copy.tile.setInteger("y", copy.y);
                copy.tile.setInteger("z", copy.z);
                tile.readFromNBT(copy.tile);
                tile.markDirty();
                target.markBlockForUpdate(copy.x, copy.y, copy.z);
            }
            if (changed || tile != null) count++;
        }
        if (!strict) for (Copy copy : all) target.notifyBlockChange(copy.x, copy.y, copy.z, copy.block);
        if (count == 0) throw ERROR_FAILED.create();
        context.getSource()
            .sendSuccess(Texts.tr("commands.clone.success", count), true);
        return count;
    }
}
