package com.marrybye.retromcrenewed.modules.commands;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.BuiltInExceptionProvider;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;

/** Translated errors of Brigadier, BrigadierExceptions in 26.4. */
public final class ParserErrors implements BuiltInExceptionProvider {

    private static final Dynamic2CommandExceptionType DOUBLE_LOW = swapped("argument.double.low");
    private static final Dynamic2CommandExceptionType DOUBLE_BIG = swapped("argument.double.big");
    private static final Dynamic2CommandExceptionType FLOAT_LOW = swapped("argument.float.low");
    private static final Dynamic2CommandExceptionType FLOAT_BIG = swapped("argument.float.big");
    private static final Dynamic2CommandExceptionType INTEGER_LOW = swapped("argument.integer.low");
    private static final Dynamic2CommandExceptionType INTEGER_BIG = swapped("argument.integer.big");
    private static final Dynamic2CommandExceptionType LONG_LOW = swapped("argument.long.low");
    private static final Dynamic2CommandExceptionType LONG_BIG = swapped("argument.long.big");
    private static final DynamicCommandExceptionType LITERAL = Errors.dynamic("argument.literal.incorrect");
    private static final SimpleCommandExceptionType QUOTE_START = Errors.simple("parsing.quote.expected.start");
    private static final SimpleCommandExceptionType QUOTE_END = Errors.simple("parsing.quote.expected.end");
    private static final DynamicCommandExceptionType ESCAPE = Errors.dynamic("parsing.quote.escape");
    private static final DynamicCommandExceptionType INVALID_BOOL = Errors.dynamic("parsing.bool.invalid");
    private static final DynamicCommandExceptionType INVALID_INT = Errors.dynamic("parsing.int.invalid");
    private static final SimpleCommandExceptionType EXPECTED_INT = Errors.simple("parsing.int.expected");
    private static final DynamicCommandExceptionType INVALID_LONG = Errors.dynamic("parsing.long.invalid");
    private static final SimpleCommandExceptionType EXPECTED_LONG = Errors.simple("parsing.long.expected");
    private static final DynamicCommandExceptionType INVALID_DOUBLE = Errors.dynamic("parsing.double.invalid");
    private static final SimpleCommandExceptionType EXPECTED_DOUBLE = Errors.simple("parsing.double.expected");
    private static final DynamicCommandExceptionType INVALID_FLOAT = Errors.dynamic("parsing.float.invalid");
    private static final SimpleCommandExceptionType EXPECTED_FLOAT = Errors.simple("parsing.float.expected");
    private static final SimpleCommandExceptionType EXPECTED_BOOL = Errors.simple("parsing.bool.expected");
    private static final DynamicCommandExceptionType EXPECTED_SYMBOL = Errors.dynamic("parsing.expected");
    private static final SimpleCommandExceptionType UNKNOWN_COMMAND = Errors.simple("command.unknown.command");
    private static final SimpleCommandExceptionType UNKNOWN_ARGUMENT = Errors.simple("command.unknown.argument");
    private static final SimpleCommandExceptionType SEPARATOR = Errors.simple("command.expected.separator");
    private static final DynamicCommandExceptionType PARSE = Errors.dynamic("command.exception");

    private static Dynamic2CommandExceptionType swapped(String key) {
        return new Dynamic2CommandExceptionType((found, limit) -> Texts.message(key, limit, found));
    }

    @Override
    public Dynamic2CommandExceptionType doubleTooLow() {
        return DOUBLE_LOW;
    }

    @Override
    public Dynamic2CommandExceptionType doubleTooHigh() {
        return DOUBLE_BIG;
    }

    @Override
    public Dynamic2CommandExceptionType floatTooLow() {
        return FLOAT_LOW;
    }

    @Override
    public Dynamic2CommandExceptionType floatTooHigh() {
        return FLOAT_BIG;
    }

    @Override
    public Dynamic2CommandExceptionType integerTooLow() {
        return INTEGER_LOW;
    }

    @Override
    public Dynamic2CommandExceptionType integerTooHigh() {
        return INTEGER_BIG;
    }

    @Override
    public Dynamic2CommandExceptionType longTooLow() {
        return LONG_LOW;
    }

    @Override
    public Dynamic2CommandExceptionType longTooHigh() {
        return LONG_BIG;
    }

    @Override
    public DynamicCommandExceptionType literalIncorrect() {
        return LITERAL;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedStartOfQuote() {
        return QUOTE_START;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedEndOfQuote() {
        return QUOTE_END;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidEscape() {
        return ESCAPE;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidBool() {
        return INVALID_BOOL;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidInt() {
        return INVALID_INT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedInt() {
        return EXPECTED_INT;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidLong() {
        return INVALID_LONG;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedLong() {
        return EXPECTED_LONG;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidDouble() {
        return INVALID_DOUBLE;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedDouble() {
        return EXPECTED_DOUBLE;
    }

    @Override
    public DynamicCommandExceptionType readerInvalidFloat() {
        return INVALID_FLOAT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedFloat() {
        return EXPECTED_FLOAT;
    }

    @Override
    public SimpleCommandExceptionType readerExpectedBool() {
        return EXPECTED_BOOL;
    }

    @Override
    public DynamicCommandExceptionType readerExpectedSymbol() {
        return EXPECTED_SYMBOL;
    }

    @Override
    public SimpleCommandExceptionType dispatcherUnknownCommand() {
        return UNKNOWN_COMMAND;
    }

    @Override
    public SimpleCommandExceptionType dispatcherUnknownArgument() {
        return UNKNOWN_ARGUMENT;
    }

    @Override
    public SimpleCommandExceptionType dispatcherExpectedArgumentSeparator() {
        return SEPARATOR;
    }

    @Override
    public DynamicCommandExceptionType dispatcherParseException() {
        return PARSE;
    }
}
