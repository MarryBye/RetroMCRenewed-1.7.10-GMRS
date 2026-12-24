package com.marrybye.retromcrenewed.modules.commands.arguments;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

/** Everything after the name of a command that does not come from this mod. The command itself reads it. */
public final class LegacyArgument extends ModArgument<String> {

    private final String usage;

    public LegacyArgument(String usage) {
        this.usage = usage;
    }

    /** Key or text of the usage, as the command tells it. */
    public String getUsage() {
        return this.usage;
    }

    static LegacyArgument read(ByteBuf in) {
        return new LegacyArgument(ByteBufUtils.readUTF8String(in));
    }

    @Override
    protected void write(ByteBuf out) {
        ByteBufUtils.writeUTF8String(out, this.usage);
    }

    @Override
    public String parse(StringReader reader) {
        String rest = reader.getRemaining();
        reader.setCursor(reader.getTotalLength());
        return rest;
    }
}
