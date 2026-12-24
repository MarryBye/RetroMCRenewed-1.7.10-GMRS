package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtPath;

public final class NbtPathArgument extends ModArgument<NbtPath> {

    public static NbtPath get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, NbtPath.class);
    }

    @Override
    public NbtPath parse(StringReader reader) throws CommandSyntaxException {
        return NbtPath.parse(reader);
    }
}
