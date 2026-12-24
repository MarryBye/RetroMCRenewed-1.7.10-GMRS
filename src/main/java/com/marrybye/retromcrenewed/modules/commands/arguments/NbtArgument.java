package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

import io.netty.buffer.ByteBuf;

/** NBT: a compound, or any value. The server can suggest its keys if it is told what the NBT belongs to. */
public final class NbtArgument extends ModArgument<NBTBase> {

    public interface Example {

        NBTTagCompound get(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private final boolean compound;
    private final Example example;

    private NbtArgument(boolean compound, Example example) {
        this.compound = compound;
        this.example = example;
    }

    public static NbtArgument compound(Example example) {
        return new NbtArgument(true, example);
    }

    public static NbtArgument value() {
        return new NbtArgument(false, context -> new NBTTagCompound());
    }

    static NbtArgument read(ByteBuf in) {
        return in.readBoolean() ? compound(null) : value();
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeBoolean(this.compound);
    }

    public static NBTTagCompound getCompound(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, NBTTagCompound.class);
    }

    public static NBTBase getValue(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, NBTBase.class);
    }

    @Override
    public NBTBase parse(StringReader reader) throws CommandSyntaxException {
        SnbtReader snbt = new SnbtReader(reader);
        return this.compound ? snbt.readCompound() : snbt.readValue();
    }

    @Override
    @SuppressWarnings("unchecked")
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        SnbtReader open = new SnbtReader(reader);
        try {
            if (this.compound) open.readCompound();
            else open.readValue();
        } catch (CommandSyntaxException e) {
            // The text is not finished.
        }
        return NbtHints.suggest(source, context, open, builder, () -> {
            try {
                return this.example.get((CommandContext<CommandSource>) context);
            } catch (CommandSyntaxException e) {
                return new NBTTagCompound();
            }
        });
    }
}
