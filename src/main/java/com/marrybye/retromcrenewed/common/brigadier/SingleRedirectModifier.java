package com.marrybye.retromcrenewed.common.brigadier;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface SingleRedirectModifier<S> {

    S apply(CommandContext<S> var1) throws CommandSyntaxException;
}
