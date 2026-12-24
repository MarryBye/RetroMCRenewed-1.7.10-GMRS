package com.marrybye.retromcrenewed.common.brigadier;

import java.util.Collection;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface RedirectModifier<S> {

    Collection<S> apply(CommandContext<S> var1) throws CommandSyntaxException;
}
