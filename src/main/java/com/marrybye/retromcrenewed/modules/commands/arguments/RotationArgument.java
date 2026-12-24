package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Errors;

public final class RotationArgument extends ModArgument<Coordinates> {

    private static final SimpleCommandExceptionType ERROR_INCOMPLETE = Errors.simple("argument.rotation.incomplete");

    public static Coordinates get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, Coordinates.class);
    }

    @Override
    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        return Coordinates.parseRotation(reader, ERROR_INCOMPLETE);
    }
}
