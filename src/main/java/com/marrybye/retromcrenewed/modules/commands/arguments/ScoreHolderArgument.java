package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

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

/** Who has a score: entities, or any name. "*" means everybody who has scores. */
public final class ScoreHolderArgument extends ModArgument<ScoreHolderArgument.Holders> {

    public interface Holders {

        Collection<String> find(CommandSource source) throws CommandSyntaxException;
    }

    private static final SimpleCommandExceptionType ERROR_NO_RESULTS = Errors.simple("argument.scoreHolder.empty");

    private final boolean multiple;

    public ScoreHolderArgument(boolean multiple) {
        this.multiple = multiple;
    }

    static ScoreHolderArgument read(ByteBuf in) {
        return new ScoreHolderArgument(in.readBoolean());
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeBoolean(this.multiple);
    }

    /** The name by which the scoreboard knows an entity. */
    public static String nameOf(Entity entity) {
        return entity instanceof EntityPlayer ? entity.getCommandSenderName()
            : entity.getUniqueID()
                .toString();
    }

    public static Collection<String> getNames(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        Collection<String> names = context.getArgument(name, Holders.class)
            .find(context.getSource());
        if (names.isEmpty()) throw EntityArgument.NO_ENTITIES_FOUND.create();
        return names;
    }

    public static String getName(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return getNames(context, name).iterator()
            .next();
    }

    @Override
    public Holders parse(StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '@') {
            EntitySelector selector = new EntitySelectorParser(reader, true).parse();
            if (!this.multiple && selector.getMaxResults() > 1)
                throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.createWithContext(reader);
            return source -> {
                List<String> names = new ArrayList<>();
                for (Entity entity : selector.findEntities(source)) names.add(nameOf(entity));
                return names;
            };
        }
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') reader.skip();
        String text = reader.getString()
            .substring(start, reader.getCursor());
        if (!text.equals("*")) return source -> Collections.singletonList(text);
        return source -> {
            Collection<String> all = source.getWorld()
                .getScoreboard()
                .getObjectiveNames();
            if (all.isEmpty()) throw ERROR_NO_RESULTS.create();
            return new ArrayList<>(all);
        };
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        return EntitySelectorParser
            .suggest(source, context, builder, names -> Suggest.strings(source.onlinePlayerNames(), names));
    }
}
