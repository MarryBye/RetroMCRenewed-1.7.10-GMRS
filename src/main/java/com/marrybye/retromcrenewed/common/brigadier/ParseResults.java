package com.marrybye.retromcrenewed.common.brigadier;

import java.util.Collections;
import java.util.Map;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContextBuilder;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;

public class ParseResults<S> {

    private final CommandContextBuilder<S> context;
    private final Map<CommandNode<S>, CommandSyntaxException> exceptions;
    private final ImmutableStringReader reader;

    public ParseResults(CommandContextBuilder<S> context, ImmutableStringReader reader,
        Map<CommandNode<S>, CommandSyntaxException> exceptions) {
        this.context = context;
        this.reader = reader;
        this.exceptions = exceptions;
    }

    public ParseResults(CommandContextBuilder<S> context) {
        this(context, new StringReader(""), Collections.emptyMap());
    }

    public CommandContextBuilder<S> getContext() {
        return this.context;
    }

    public ImmutableStringReader getReader() {
        return this.reader;
    }

    public Map<CommandNode<S>, CommandSyntaxException> getExceptions() {
        return this.exceptions;
    }
}
