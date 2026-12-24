package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.BuiltInExceptionProvider;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.Errors;

/** A range such as 5, 3.., ..7 or 3..7: MinMaxBounds in 26.4. A missing side is null. */
public final class Bounds {

    private static final SimpleCommandExceptionType ERROR_EMPTY = Errors.simple("argument.range.empty");
    private static final SimpleCommandExceptionType ERROR_SWAPPED = Errors.simple("argument.range.swapped");

    public final Double min;
    public final Double max;

    private Bounds(Double min, Double max) {
        this.min = min;
        this.max = max;
    }

    public boolean matches(double value) {
        return (this.min == null || this.min <= value) && (this.max == null || this.max >= value);
    }

    public boolean matchesSquare(double square) {
        return (this.min == null || this.min * this.min <= square)
            && (this.max == null || this.max * this.max >= square);
    }

    public boolean hasNegative() {
        return this.min != null && this.min < 0.0D || this.max != null && this.max < 0.0D;
    }

    public static Bounds doubles(StringReader reader) throws CommandSyntaxException {
        return ordered(reader, false);
    }

    public static Bounds ints(StringReader reader) throws CommandSyntaxException {
        return ordered(reader, true);
    }

    /** For angles: 170..-170 is a range as well. */
    public static Bounds degrees(StringReader reader) throws CommandSyntaxException {
        return read(reader, false);
    }

    private static Bounds ordered(StringReader reader, boolean whole) throws CommandSyntaxException {
        int start = reader.getCursor();
        Bounds bounds = read(reader, whole);
        if (bounds.min != null && bounds.max != null && bounds.min > bounds.max) {
            reader.setCursor(start);
            throw ERROR_SWAPPED.createWithContext(reader);
        }
        return bounds;
    }

    private static Bounds read(StringReader reader, boolean whole) throws CommandSyntaxException {
        if (!reader.canRead()) throw ERROR_EMPTY.createWithContext(reader);
        int start = reader.getCursor();
        try {
            Double min = readNumber(reader, whole);
            Double max = min;
            if (reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.') {
                reader.skip();
                reader.skip();
                max = readNumber(reader, whole);
            }
            if (min == null && max == null) throw ERROR_EMPTY.createWithContext(reader);
            return new Bounds(min, max);
        } catch (CommandSyntaxException e) {
            reader.setCursor(start);
            throw new CommandSyntaxException(e.getType(), e.getRawMessage(), e.getInput(), start);
        }
    }

    private static Double readNumber(StringReader reader, boolean whole) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && isNumberChar(reader)) reader.skip();
        String number = reader.getString()
            .substring(start, reader.getCursor());
        if (number.isEmpty()) return null;
        try {
            return whole ? Integer.parseInt(number) : Double.parseDouble(number);
        } catch (NumberFormatException e) {
            BuiltInExceptionProvider errors = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            throw (whole ? errors.readerInvalidInt() : errors.readerInvalidDouble()).createWithContext(reader, number);
        }
    }

    private static boolean isNumberChar(StringReader reader) {
        char c = reader.peek();
        if (c >= '0' && c <= '9' || c == '-') return true;
        return c == '.' && (!reader.canRead(2) || reader.peek(1) != '.');
    }
}
