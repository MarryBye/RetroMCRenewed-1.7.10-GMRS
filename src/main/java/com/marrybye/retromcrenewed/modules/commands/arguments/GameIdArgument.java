package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.IdTable;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import io.netty.buffer.ByteBuf;

/** An entity type, an effect, an enchantment or a biome. The value is the thing itself. */
public final class GameIdArgument extends ModArgument<Object> {

    public enum Kind {

        ENTITY("entity_type", GameIds::entities),
        EFFECT("mob_effect", GameIds::effects),
        ENCHANTMENT("enchantment", GameIds::enchantments),
        BIOME("worldgen/biome", GameIds::biomes);

        private final String type;
        private final Supplier<IdTable<?>> table;

        Kind(String type, Supplier<IdTable<?>> table) {
            this.type = type;
            this.table = table;
        }
    }

    private static final Dynamic2CommandExceptionType ERROR_NOT_FOUND = Errors.dynamic2("argument.resource.not_found");

    private final Kind kind;

    public GameIdArgument(Kind kind) {
        this.kind = kind;
    }

    static GameIdArgument read(ByteBuf in) {
        return new GameIdArgument(Kind.values()[in.readByte()]);
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeByte(this.kind.ordinal());
    }

    @Override
    public Object parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        String id = Ids.read(reader);
        Object value = this.kind.table.get()
            .get(id);
        if (value != null) return value;
        reader.setCursor(start);
        throw ERROR_NOT_FOUND.createWithContext(reader, Ids.withNamespace(id), "minecraft:" + this.kind.type);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return Suggest.ids(
            this.kind.table.get()
                .ids(),
            builder);
    }
}
