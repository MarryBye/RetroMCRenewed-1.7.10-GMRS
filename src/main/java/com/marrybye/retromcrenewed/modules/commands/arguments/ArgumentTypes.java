package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.BoolArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.DoubleArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.FloatArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.LongArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;

import io.netty.buffer.ByteBuf;

/** Writes argument types for the client and reads them there. */
public final class ArgumentTypes {

    private static final class Entry {

        final Class<?> type;
        final Function<ByteBuf, ArgumentType<?>> reader;

        Entry(Class<?> type, Function<ByteBuf, ArgumentType<?>> reader) {
            this.type = type;
            this.reader = reader;
        }
    }

    /** The place in this list is the number of the type in messages. */
    private static final List<Entry> TYPES = new ArrayList<>();

    private ArgumentTypes() {}

    private static void add(Class<?> type, Function<ByteBuf, ArgumentType<?>> reader) {
        TYPES.add(new Entry(type, reader));
    }

    static {
        add(BoolArgumentType.class, in -> BoolArgumentType.bool());
        add(IntegerArgumentType.class, in -> IntegerArgumentType.integer(in.readInt(), in.readInt()));
        add(LongArgumentType.class, in -> LongArgumentType.longArg(in.readLong(), in.readLong()));
        add(FloatArgumentType.class, in -> FloatArgumentType.floatArg(in.readFloat(), in.readFloat()));
        add(DoubleArgumentType.class, in -> DoubleArgumentType.doubleArg(in.readDouble(), in.readDouble()));
        add(StringArgumentType.class, in -> switch (in.readByte()) {
            case 0 -> StringArgumentType.word();
            case 1 -> StringArgumentType.string();
            default -> StringArgumentType.greedyString();
        });
        add(EntityArgument.class, EntityArgument::read);
        add(ScoreHolderArgument.class, ScoreHolderArgument::read);
        add(GameModeArgument.class, in -> new GameModeArgument());
        add(PositionArgument.class, PositionArgument::read);
        add(RotationArgument.class, in -> new RotationArgument());
        add(SwizzleArgument.class, in -> new SwizzleArgument());
        add(TimeArgument.class, TimeArgument::read);
        add(RangeArgument.class, RangeArgument::read);
        add(ItemArgument.class, in -> new ItemArgument());
        add(ItemPredicateArgument.class, in -> new ItemPredicateArgument());
        add(BlockArgument.class, in -> new BlockArgument());
        add(GameIdArgument.class, GameIdArgument::read);
        add(ChoiceArgument.class, ChoiceArgument::read);
        add(NameArgument.class, NameArgument::read);
        add(NbtArgument.class, NbtArgument::read);
        add(NbtPathArgument.class, in -> new NbtPathArgument());
        add(MessageArgument.class, in -> new MessageArgument());
        add(TextArgument.class, in -> new TextArgument());
        add(LegacyArgument.class, LegacyArgument::read);
    }

    public static void write(ByteBuf out, ArgumentType<?> type) {
        int id = 0;
        while (TYPES.get(id).type != type.getClass()) id++;
        out.writeByte(id);
        if (type instanceof ModArgument<?>argument) {
            argument.write(out);
        } else if (type instanceof IntegerArgumentType number) {
            out.writeInt(number.getMinimum());
            out.writeInt(number.getMaximum());
        } else if (type instanceof LongArgumentType number) {
            out.writeLong(number.getMinimum());
            out.writeLong(number.getMaximum());
        } else if (type instanceof FloatArgumentType number) {
            out.writeFloat(number.getMinimum());
            out.writeFloat(number.getMaximum());
        } else if (type instanceof DoubleArgumentType number) {
            out.writeDouble(number.getMinimum());
            out.writeDouble(number.getMaximum());
        } else if (type instanceof StringArgumentType string) {
            out.writeByte(
                string.getType()
                    .ordinal());
        }
    }

    public static ArgumentType<?> read(ByteBuf in) {
        return TYPES.get(in.readUnsignedByte()).reader.apply(in);
    }
}
