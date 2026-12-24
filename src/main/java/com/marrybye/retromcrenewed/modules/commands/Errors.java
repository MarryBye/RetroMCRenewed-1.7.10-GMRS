package com.marrybye.retromcrenewed.modules.commands;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;

/** Short ways to declare the errors of 26.4. The arguments of the text come in the order in which they are given. */
public final class Errors {

    private Errors() {}

    public static SimpleCommandExceptionType simple(String key) {
        return new SimpleCommandExceptionType(Texts.message(key));
    }

    public static DynamicCommandExceptionType dynamic(String key) {
        return new DynamicCommandExceptionType(value -> Texts.message(key, value));
    }

    public static Dynamic2CommandExceptionType dynamic2(String key) {
        return new Dynamic2CommandExceptionType((a, b) -> Texts.message(key, a, b));
    }

    public static Dynamic3CommandExceptionType dynamic3(String key) {
        return new Dynamic3CommandExceptionType((a, b, c) -> Texts.message(key, a, b, c));
    }
}
