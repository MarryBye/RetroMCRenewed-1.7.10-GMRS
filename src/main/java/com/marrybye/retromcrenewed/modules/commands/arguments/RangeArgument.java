package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

import io.netty.buffer.ByteBuf;

/** A range of whole numbers or of numbers. */
public final class RangeArgument extends ModArgument<Bounds> {

    private final boolean whole;

    public RangeArgument(boolean whole) {
        this.whole = whole;
    }

    static RangeArgument read(ByteBuf in) {
        return new RangeArgument(in.readBoolean());
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeBoolean(this.whole);
    }

    @Override
    public Bounds parse(StringReader reader) throws CommandSyntaxException {
        return this.whole ? Bounds.ints(reader) : Bounds.doubles(reader);
    }
}
