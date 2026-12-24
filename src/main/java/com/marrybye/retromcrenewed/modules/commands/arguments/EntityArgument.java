package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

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
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelector;
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelectorParser;

import io.netty.buffer.ByteBuf;

/** One or several entities or players. */
public final class EntityArgument extends ModArgument<EntitySelector> {

    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_ENTITY = Errors.simple("argument.entity.toomany");
    private static final SimpleCommandExceptionType ERROR_NOT_SINGLE_PLAYER = Errors.simple("argument.player.toomany");
    private static final SimpleCommandExceptionType ERROR_ONLY_PLAYERS = Errors.simple("argument.player.entities");
    public static final SimpleCommandExceptionType NO_ENTITIES_FOUND = Errors.simple("argument.entity.notfound.entity");
    public static final SimpleCommandExceptionType NO_PLAYERS_FOUND = Errors.simple("argument.entity.notfound.player");
    public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED = Errors
        .simple("argument.entity.selector.not_allowed");

    private final boolean single;
    private final boolean playersOnly;

    private EntityArgument(boolean single, boolean playersOnly) {
        this.single = single;
        this.playersOnly = playersOnly;
    }

    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }

    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }

    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }

    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }

    static EntityArgument read(ByteBuf in) {
        int flags = in.readByte();
        return new EntityArgument((flags & 1) != 0, (flags & 2) != 0);
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeByte((this.single ? 1 : 0) | (this.playersOnly ? 2 : 0));
    }

    private static EntitySelector get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, EntitySelector.class);
    }

    public static Entity getEntity(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return get(context, name).findSingleEntity(context.getSource());
    }

    public static List<? extends Entity> getEntities(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        List<? extends Entity> found = getOptionalEntities(context, name);
        if (found.isEmpty()) throw NO_ENTITIES_FOUND.create();
        return found;
    }

    public static List<? extends Entity> getOptionalEntities(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        return get(context, name).findEntities(context.getSource());
    }

    public static EntityPlayerMP getPlayer(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        return get(context, name).findSinglePlayer(context.getSource());
    }

    public static List<EntityPlayerMP> getPlayers(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        List<EntityPlayerMP> found = get(context, name).findPlayers(context.getSource());
        if (found.isEmpty()) throw NO_PLAYERS_FOUND.create();
        return found;
    }

    @Override
    public EntitySelector parse(StringReader reader) throws CommandSyntaxException {
        return parse(reader, true);
    }

    @Override
    public <S> EntitySelector parse(StringReader reader, S source) throws CommandSyntaxException {
        return parse(reader, !(source instanceof SuggestionContext context) || context.allowsSelectors());
    }

    private EntitySelector parse(StringReader reader, boolean allowSelectors) throws CommandSyntaxException {
        EntitySelector selector = new EntitySelectorParser(reader, allowSelectors).parse();
        SimpleCommandExceptionType error = null;
        if (selector.getMaxResults() > 1 && this.single)
            error = this.playersOnly ? ERROR_NOT_SINGLE_PLAYER : ERROR_NOT_SINGLE_ENTITY;
        else if (selector.includesEntities() && this.playersOnly && !selector.isSelfSelector())
            error = ERROR_ONLY_PLAYERS;
        if (error == null) return selector;
        reader.setCursor(0);
        throw error.createWithContext(reader);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return EntitySelectorParser.suggest(source, context, builder, names -> {
            Suggest.strings(source.onlinePlayerNames(), names);
            if (!this.playersOnly) Suggest.strings(source.selectedEntities(), names);
        });
    }
}
