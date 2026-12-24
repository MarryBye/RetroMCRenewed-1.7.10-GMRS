package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.DoubleArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.arguments.NbtArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NbtPathArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtPath;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtText;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;

final class DataCommands {

    private static final SimpleCommandExceptionType ERROR_UNCHANGED = Errors.simple("commands.data.merge.failed");
    private static final DynamicCommandExceptionType ERROR_NOT_NUMBER = Errors.dynamic("commands.data.get.invalid");
    private static final SimpleCommandExceptionType ERROR_MULTIPLE = Errors.simple("commands.data.get.multiple");
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = Errors
        .dynamic("commands.data.modify.expected_object");
    private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE = Errors
        .dynamic("commands.data.modify.expected_value");
    private static final Dynamic2CommandExceptionType ERROR_SUBSTRING = Errors
        .dynamic2("commands.data.modify.invalid_substring");

    static final List<DataProvider> TARGETS = DataProvider.all("target");
    static final List<DataProvider> SOURCES = DataProvider.all("source");

    private interface Change {

        int apply(CommandContext<CommandSource> context, NBTTagCompound target, NbtPath path, List<NBTBase> source)
            throws CommandSyntaxException;
    }

    private interface Values {

        List<NBTBase> get(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private DataCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> root = Commands.command("data", CommandSource.GAMEMASTERS);
        LiteralArgumentBuilder<CommandSource> modify = Commands.literal("modify");
        for (DataProvider target : TARGETS) {
            root.then(
                target.wrap(
                    Commands.literal("merge"),
                    p -> p.then(
                        Commands.argument(
                            "nbt",
                            NbtArgument.compound(
                                c -> target.access(c)
                                    .read()))
                            .executes(c -> merge(c, target)))))
                .then(target.wrap(Commands.literal("get"), p -> p.executes(c -> {
                    DataProvider.Access access = target.access(c);
                    c.getSource()
                        .sendSuccess(access.query(access.read()), false);
                    return 1;
                })
                    .then(
                        target.path("path")
                            .executes(c -> get(c, target))
                            .then(
                                Commands.argument("scale", DoubleArgumentType.doubleArg())
                                    .executes(c -> getNumber(c, target))))))
                .then(
                    target.wrap(
                        Commands.literal("remove"),
                        p -> p.then(
                            target.path("path")
                                .executes(c -> remove(c, target)))));
            target.wrap(modify, p -> {
                RequiredArgumentBuilder<CommandSource, NbtPath> path = target.path("targetPath");
                addSources(
                    target,
                    (c, data, at, source) -> at.insert(IntegerArgumentType.getInteger(c, "index"), data, source),
                    rest -> path.then(
                        Commands.literal("insert")
                            .then(
                                Commands.argument("index", IntegerArgumentType.integer())
                                    .then(rest))));
                addSources(
                    target,
                    (c, data, at, source) -> at.insert(0, data, source),
                    rest -> path.then(
                        Commands.literal("prepend")
                            .then(rest)));
                addSources(
                    target,
                    (c, data, at, source) -> at.insert(-1, data, source),
                    rest -> path.then(
                        Commands.literal("append")
                            .then(rest)));
                addSources(
                    target,
                    (c, data, at, source) -> at.set(data, source.get(source.size() - 1)),
                    rest -> path.then(
                        Commands.literal("set")
                            .then(rest)));
                addSources(
                    target,
                    DataCommands::mergeInto,
                    rest -> path.then(
                        Commands.literal("merge")
                            .then(rest)));
                return p.then(path);
            });
        }
        dispatcher.register(root.then(modify));
    }

    /** Without "compute", which needs the number providers of loot tables. */
    private static void addSources(DataProvider target, Change change,
        Consumer<ArgumentBuilder<CommandSource, ?>> parent) {
        for (DataProvider source : SOURCES) {
            Values whole = c -> Collections.singletonList(
                source.access(c)
                    .read());
            Values part = c -> NbtPathArgument.get(c, "sourcePath")
                .get(
                    source.access(c)
                        .read());
            parent.accept(
                source.wrap(
                    Commands.literal("from"),
                    p -> p.executes(c -> change(c, target, change, whole))
                        .then(
                            source.path("sourcePath")
                                .executes(c -> change(c, target, change, part)))));
            parent.accept(
                source.wrap(
                    Commands.literal("string"),
                    p -> p.executes(c -> change(c, target, change, strings(whole, false, false)))
                        .then(
                            source.path("sourcePath")
                                .executes(c -> change(c, target, change, strings(part, false, false)))
                                .then(
                                    Commands.argument("start", IntegerArgumentType.integer())
                                        .executes(c -> change(c, target, change, strings(part, true, false)))
                                        .then(
                                            Commands.argument("end", IntegerArgumentType.integer())
                                                .executes(
                                                    c -> change(c, target, change, strings(part, true, true))))))));
        }
        parent.accept(
            Commands.literal("value")
                .then(
                    Commands.argument("value", NbtArgument.value())
                        .executes(
                            c -> change(
                                c,
                                target,
                                change,
                                context -> Collections.singletonList(NbtArgument.getValue(context, "value"))))));
    }

    private static Values strings(Values source, boolean hasStart, boolean hasEnd) {
        return context -> {
            List<NBTBase> result = new ArrayList<>();
            for (NBTBase value : source.get(context)) {
                String text;
                if (value instanceof NBTTagString string) text = string.func_150285_a_();
                else if (value instanceof NBTBase.NBTPrimitive) text = NbtText.plain(value);
                else throw ERROR_EXPECTED_VALUE.create(NbtText.plain(value));
                int length = text.length();
                int start = hasStart ? offset(IntegerArgumentType.getInteger(context, "start"), length) : 0;
                int end = hasEnd ? offset(IntegerArgumentType.getInteger(context, "end"), length) : length;
                if (start < 0 || end > length || start > end) throw ERROR_SUBSTRING.create(start, end);
                result.add(new NBTTagString(text.substring(start, end)));
            }
            return result;
        };
    }

    private static int offset(int index, int length) {
        return index >= 0 ? index : length + index;
    }

    private static int change(CommandContext<CommandSource> context, DataProvider provider, Change change,
        Values values) throws CommandSyntaxException {
        List<NBTBase> source = values.get(context);
        DataProvider.Access target = provider.access(context);
        NBTTagCompound data = target.read();
        int result = change.apply(context, data, NbtPathArgument.get(context, "targetPath"), source);
        if (result == 0) throw ERROR_UNCHANGED.create();
        target.write(data);
        context.getSource()
            .sendSuccess(target.modified(), true);
        return result;
    }

    private static int mergeInto(CommandContext<CommandSource> context, NBTTagCompound target, NbtPath path,
        List<NBTBase> source) throws CommandSyntaxException {
        NBTTagCompound combined = new NBTTagCompound();
        for (NBTBase value : source) {
            if (NbtPath.isTooDeep(value, 0)) throw NbtPath.ERROR_TOO_DEEP.create();
            if (!(value instanceof NBTTagCompound compound)) throw ERROR_EXPECTED_OBJECT.create(NbtText.plain(value));
            NbtTools.merge(combined, compound);
        }
        int changed = 0;
        for (NBTBase value : path.getOrCreate(target, NBTTagCompound::new)) {
            if (!(value instanceof NBTTagCompound compound)) throw ERROR_EXPECTED_OBJECT.create(NbtText.plain(value));
            NBTBase before = compound.copy();
            NbtTools.merge(compound, combined);
            if (!before.equals(compound)) changed++;
        }
        return changed;
    }

    private static int merge(CommandContext<CommandSource> context, DataProvider provider)
        throws CommandSyntaxException {
        NBTTagCompound added = NbtArgument.getCompound(context, "nbt");
        if (NbtPath.isTooDeep(added, 0)) throw NbtPath.ERROR_TOO_DEEP.create();
        DataProvider.Access target = provider.access(context);
        NBTTagCompound data = target.read();
        NBTBase before = data.copy();
        NbtTools.merge(data, added);
        if (before.equals(data)) throw ERROR_UNCHANGED.create();
        target.write(data);
        context.getSource()
            .sendSuccess(target.modified(), true);
        return 1;
    }

    private static int remove(CommandContext<CommandSource> context, DataProvider provider)
        throws CommandSyntaxException {
        DataProvider.Access target = provider.access(context);
        NBTTagCompound data = target.read();
        int count = NbtPathArgument.get(context, "path")
            .remove(data);
        if (count == 0) throw ERROR_UNCHANGED.create();
        target.write(data);
        context.getSource()
            .sendSuccess(target.modified(), true);
        return count;
    }

    private static NBTBase single(NbtPath path, DataProvider.Access access) throws CommandSyntaxException {
        List<NBTBase> found = path.get(access.read());
        if (found.size() > 1) throw ERROR_MULTIPLE.create();
        return found.get(0);
    }

    private static int get(CommandContext<CommandSource> context, DataProvider provider) throws CommandSyntaxException {
        DataProvider.Access access = provider.access(context);
        NBTBase value = single(NbtPathArgument.get(context, "path"), access);
        int result = 0;
        if (value instanceof NBTBase.NBTPrimitive number) result = MathHelper.floor_double(number.func_150286_g());
        else if (value instanceof NBTTagString string) result = string.func_150285_a_()
            .length();
        else if (value instanceof NBTTagCompound compound) result = NbtTools.keys(compound)
            .size();
        else if (value instanceof NBTTagList list) result = list.tagCount();
        else if (value instanceof NBTTagByteArray array) result = array.func_150292_c().length;
        else if (value instanceof NBTTagIntArray array) result = array.func_150302_c().length;
        context.getSource()
            .sendSuccess(access.query(value), false);
        return result;
    }

    private static int getNumber(CommandContext<CommandSource> context, DataProvider provider)
        throws CommandSyntaxException {
        DataProvider.Access access = provider.access(context);
        NbtPath path = NbtPathArgument.get(context, "path");
        double scale = DoubleArgumentType.getDouble(context, "scale");
        if (!(single(path, access) instanceof NBTBase.NBTPrimitive number))
            throw ERROR_NOT_NUMBER.create(path.toString());
        int result = MathHelper.floor_double(number.func_150286_g() * scale);
        context.getSource()
            .sendSuccess(access.get(path, scale, result), false);
        return result;
    }
}
