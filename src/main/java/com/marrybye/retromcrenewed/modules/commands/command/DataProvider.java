package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NbtPathArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.EntityData;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtPath;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtText;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;

/** Something with NBT that /data and /execute can name: an entity or a block. 1.7.10 has no command storage. */
abstract class DataProvider {

    private static final SimpleCommandExceptionType ERROR_PLAYER = Errors.simple("commands.data.entity.invalid");
    private static final SimpleCommandExceptionType ERROR_NO_TILE = Errors.simple("commands.data.block.invalid");

    interface Access {

        NBTTagCompound read();

        void write(NBTTagCompound data) throws CommandSyntaxException;

        IChatComponent modified();

        IChatComponent query(NBTBase data);

        IChatComponent get(NbtPath path, double scale, int value);
    }

    private final String name;
    final String argument;

    private DataProvider(String name, String argument) {
        this.name = name;
        this.argument = argument;
    }

    abstract ArgumentType<?> type();

    abstract Access access(CommandContext<CommandSource> context) throws CommandSyntaxException;

    <T extends ArgumentBuilder<CommandSource, T>> T wrap(T parent,
        UnaryOperator<ArgumentBuilder<CommandSource, ?>> function) {
        return parent.then(
            Commands.literal(this.name)
                .then(function.apply(Commands.argument(this.argument, type()))));
    }

    /** Suggests the keys that are really there, which 26.4 does not do. */
    RequiredArgumentBuilder<CommandSource, NbtPath> path(String argumentName) {
        return Commands.argument(argumentName, new NbtPathArgument())
            .suggests((context, builder) -> {
                String typed = builder.getRemaining();
                int dot = typed.lastIndexOf('.');
                List<NBTBase> parents;
                try {
                    NBTTagCompound data = access(context).read();
                    parents = dot < 0 ? Collections.singletonList(data)
                        : NbtPath.parse(new StringReader(typed.substring(0, dot)))
                            .get(data);
                } catch (CommandSyntaxException e) {
                    return builder.buildFuture();
                }
                SuggestionsBuilder keys = builder.createOffset(builder.getStart() + dot + 1);
                Set<String> names = new TreeSet<>();
                for (NBTBase parent : parents)
                    if (parent instanceof NBTTagCompound compound) names.addAll(NbtTools.keys(compound));
                for (String key : names) if (key.toLowerCase(Locale.ROOT)
                    .startsWith(keys.getRemainingLowerCase()))
                    keys.suggest(key.matches("[A-Za-z0-9_+-]+") ? key : NbtText.quote(key));
                return keys.buildFuture();
            });
    }

    static List<DataProvider> all(String argument) {
        return Arrays.asList(new OfEntity(argument), new OfBlock(argument));
    }

    private static final class OfEntity extends DataProvider {

        OfEntity(String argument) {
            super("entity", argument);
        }

        @Override
        ArgumentType<?> type() {
            return EntityArgument.entity();
        }

        @Override
        Access access(CommandContext<CommandSource> context) throws CommandSyntaxException {
            Entity entity = EntityArgument.getEntity(context, this.argument);
            return new Access() {

                @Override
                public NBTTagCompound read() {
                    return EntityData.read(entity);
                }

                @Override
                public void write(NBTTagCompound data) throws CommandSyntaxException {
                    if (entity instanceof EntityPlayer) throw ERROR_PLAYER.create();
                    EntityData.write(entity, data);
                }

                @Override
                public IChatComponent modified() {
                    return Texts.tr("commands.data.entity.modified", Commands.name(entity));
                }

                @Override
                public IChatComponent query(NBTBase data) {
                    return Texts.tr("commands.data.entity.query", Commands.name(entity), NbtText.pretty(data));
                }

                @Override
                public IChatComponent get(NbtPath path, double scale, int value) {
                    return Texts.tr(
                        "commands.data.entity.get",
                        path.toString(),
                        Commands.name(entity),
                        String.format(Locale.ROOT, "%.2f", scale),
                        value);
                }
            };
        }
    }

    private static final class OfBlock extends DataProvider {

        OfBlock(String argument) {
            super("block", argument);
        }

        @Override
        ArgumentType<?> type() {
            return PositionArgument.blockPos();
        }

        @Override
        Access access(CommandContext<CommandSource> context) throws CommandSyntaxException {
            ChunkCoordinates pos = PositionArgument.getLoadedBlock(context, this.argument);
            World world = context.getSource()
                .getWorld();
            TileEntity tile = world.getTileEntity(pos.posX, pos.posY, pos.posZ);
            if (tile == null) throw ERROR_NO_TILE.create();
            return new Access() {

                @Override
                public NBTTagCompound read() {
                    NBTTagCompound data = new NBTTagCompound();
                    tile.writeToNBT(data);
                    return data;
                }

                @Override
                public void write(NBTTagCompound data) {
                    data.setInteger("x", pos.posX);
                    data.setInteger("y", pos.posY);
                    data.setInteger("z", pos.posZ);
                    tile.readFromNBT(data);
                    tile.markDirty();
                    world.markBlockForUpdate(pos.posX, pos.posY, pos.posZ);
                }

                @Override
                public IChatComponent modified() {
                    return Texts.tr("commands.data.block.modified", pos.posX, pos.posY, pos.posZ);
                }

                @Override
                public IChatComponent query(NBTBase data) {
                    return Texts.tr("commands.data.block.query", pos.posX, pos.posY, pos.posZ, NbtText.pretty(data));
                }

                @Override
                public IChatComponent get(NbtPath path, double scale, int value) {
                    return Texts.tr(
                        "commands.data.block.get",
                        path.toString(),
                        pos.posX,
                        pos.posY,
                        pos.posZ,
                        String.format(Locale.ROOT, "%.2f", scale),
                        value);
                }
            };
        }
    }
}
