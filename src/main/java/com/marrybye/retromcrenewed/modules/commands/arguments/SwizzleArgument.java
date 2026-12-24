package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.Errors;

/** Some of the axes x, y and z, as bits 1, 2 and 4. */
public final class SwizzleArgument extends ModArgument<Integer> {

    private static final SimpleCommandExceptionType ERROR_INVALID = Errors.simple("arguments.swizzle.invalid");

    @Override
    public Integer parse(StringReader reader) throws CommandSyntaxException {
        int axes = 0;
        while (reader.canRead() && reader.peek() != ' ') {
            int axis = "xyz".indexOf(reader.read());
            if (axis < 0 || (axes & 1 << axis) != 0) throw ERROR_INVALID.createWithContext(reader);
            axes |= 1 << axis;
        }
        return axes;
    }
}
