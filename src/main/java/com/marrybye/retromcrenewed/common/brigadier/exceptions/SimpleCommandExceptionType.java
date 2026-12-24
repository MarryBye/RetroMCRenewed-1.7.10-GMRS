package com.marrybye.retromcrenewed.common.brigadier.exceptions;

import com.marrybye.retromcrenewed.common.brigadier.ImmutableStringReader;
import com.marrybye.retromcrenewed.common.brigadier.Message;

public class SimpleCommandExceptionType implements CommandExceptionType {

    private final Message message;

    public SimpleCommandExceptionType(Message message) {
        this.message = message;
    }

    public CommandSyntaxException create() {
        return new CommandSyntaxException(this, this.message);
    }

    public CommandSyntaxException createWithContext(ImmutableStringReader reader) {
        return new CommandSyntaxException(this, this.message, reader.getString(), reader.getCursor());
    }

    @Override
    public String toString() {
        return this.message.getString();
    }
}
