package com.marrybye.retromcrenewed.common.brigadier;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface Command<S> {

    int SINGLE_SUCCESS = 1;

    int run(CommandContext<S> var1) throws CommandSyntaxException;
}
