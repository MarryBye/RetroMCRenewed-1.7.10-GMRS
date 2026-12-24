package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import io.netty.buffer.ByteBuf;

/** Vec3Argument, Vec2Argument and BlockPosArgument of 26.4. */
public final class PositionArgument extends ModArgument<Coordinates> {

    public static final SimpleCommandExceptionType ERROR_NOT_LOADED = Errors.simple("argument.pos.unloaded");
    private static final SimpleCommandExceptionType ERROR_OUT_OF_WORLD = Errors.simple("argument.pos.outofworld");

    private static final int BLOCK = 0;
    private static final int VEC3 = 1;
    private static final int VEC2 = 2;
    private static final int EXACT = 3;

    private final int kind;

    private PositionArgument(int kind) {
        this.kind = kind;
    }

    public static PositionArgument blockPos() {
        return new PositionArgument(BLOCK);
    }

    public static PositionArgument vec3() {
        return new PositionArgument(VEC3);
    }

    /** Whole numbers do not mean the middle of a block. */
    public static PositionArgument exactVec3() {
        return new PositionArgument(EXACT);
    }

    public static PositionArgument vec2() {
        return new PositionArgument(VEC2);
    }

    static PositionArgument read(ByteBuf in) {
        return new PositionArgument(in.readByte());
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeByte(this.kind);
    }

    public static Coordinates get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, Coordinates.class);
    }

    public static Vec3 getVec3(CommandContext<CommandSource> context, String name) {
        return get(context, name).getPosition(context.getSource());
    }

    public static ChunkCoordinates getBlock(CommandContext<CommandSource> context, String name) {
        return get(context, name).getBlock(context.getSource());
    }

    public static ChunkCoordinates getLoadedBlock(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        ChunkCoordinates at = getBlock(context, name);
        if (!context.getSource()
            .getWorld()
            .getChunkProvider()
            .chunkExists(at.posX >> 4, at.posZ >> 4)) throw ERROR_NOT_LOADED.create();
        if (at.posY < 0 || at.posY > 255 || !isInBorder(at.posX, at.posZ)) throw ERROR_OUT_OF_WORLD.create();
        return at;
    }

    public static boolean isInBorder(double x, double z) {
        return x >= -30000000.0D && z >= -30000000.0D && x < 30000000.0D && z < 30000000.0D;
    }

    @Override
    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        return switch (this.kind) {
            case BLOCK -> Coordinates.parse(reader, false, Coordinates.Kind.WHOLE, Coordinates.Kind.WHOLE);
            case VEC3 -> Coordinates.parse(reader, false, Coordinates.Kind.CENTER, Coordinates.Kind.CORNER);
            case EXACT -> Coordinates.parse(reader, false, Coordinates.Kind.CORNER, Coordinates.Kind.CORNER);
            default -> Coordinates.parse(reader, true, Coordinates.Kind.CENTER, Coordinates.Kind.CENTER);
        };
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        String typed = builder.getRemaining();
        Collection<SuggestionContext.TextCoordinates> places = typed.startsWith("^")
            ? Collections.singleton(SuggestionContext.TextCoordinates.DEFAULT_LOCAL)
            : this.kind == BLOCK ? source.relevantCoordinates() : source.absoluteCoordinates();
        return this.kind == VEC2 ? Suggest.coordinatesXZ(typed, places, builder, this::isValid)
            : Suggest.coordinates(typed, places, builder, this::isValid);
    }
}
