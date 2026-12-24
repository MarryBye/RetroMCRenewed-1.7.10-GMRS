package com.marrybye.retromcrenewed.modules.commands.arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Dimensions;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

import io.netty.buffer.ByteBuf;

/** The name of something that only the server knows: it is checked when the command runs. */
public final class NameArgument extends ModArgument<String> {

    public enum Kind {
        /** Any id, like IdentifierArgument. */
        ID,
        OBJECTIVE,
        TEAM,
        DIMENSION,
        SOUND,
        CRITERIA
    }

    private static final DynamicCommandExceptionType ERROR_OBJECTIVE = Errors.dynamic("arguments.objective.notFound");
    private static final DynamicCommandExceptionType ERROR_READ_ONLY = Errors.dynamic("arguments.objective.readonly");
    private static final DynamicCommandExceptionType ERROR_TEAM = Errors.dynamic("team.notFound");
    private static final DynamicCommandExceptionType ERROR_DIMENSION = Errors.dynamic("argument.dimension.invalid");

    private static final DynamicCommandExceptionType ERROR_CRITERIA = Errors.dynamic("argument.criteria.invalid");

    private final Kind kind;

    public NameArgument(Kind kind) {
        this.kind = kind;
    }

    static NameArgument read(ByteBuf in) {
        return new NameArgument(Kind.values()[in.readByte()]);
    }

    @Override
    protected void write(ByteBuf out) {
        out.writeByte(this.kind.ordinal());
    }

    public static String get(CommandContext<CommandSource> context, String name) {
        return context.getArgument(name, String.class);
    }

    public static ScoreObjective getObjective(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        String id = get(context, name);
        ScoreObjective objective = context.getSource()
            .getWorld()
            .getScoreboard()
            .getObjective(id);
        if (objective == null) throw ERROR_OBJECTIVE.create(id);
        return objective;
    }

    public static ScoreObjective getWritableObjective(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        ScoreObjective objective = getObjective(context, name);
        if (objective.getCriteria()
            .isReadOnly()) throw ERROR_READ_ONLY.create(objective.getName());
        return objective;
    }

    public static ScorePlayerTeam getTeam(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        String id = get(context, name);
        ScorePlayerTeam team = context.getSource()
            .getWorld()
            .getScoreboard()
            .getTeam(id);
        if (team == null) throw ERROR_TEAM.create(id);
        return team;
    }

    public static WorldServer getDimension(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        String id = get(context, name);
        WorldServer world = Dimensions.get(id);
        if (world == null) throw ERROR_DIMENSION.create(id);
        return world;
    }

    public static IScoreObjectiveCriteria getCriteria(CommandContext<CommandSource> context, String name)
        throws CommandSyntaxException {
        String id = get(context, name);
        IScoreObjectiveCriteria criteria = (IScoreObjectiveCriteria) IScoreObjectiveCriteria.field_96643_a.get(id);
        if (criteria == null) throw ERROR_CRITERIA.create(id);
        return criteria;
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        if (this.kind == Kind.CRITERIA) {
            int start = reader.getCursor();
            while (reader.canRead() && reader.peek() != ' ') reader.skip();
            return reader.getString()
                .substring(start, reader.getCursor());
        }
        return this.kind == Kind.OBJECTIVE || this.kind == Kind.TEAM ? reader.readUnquotedString() : Ids.read(reader);
    }

    @Override
    protected CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        if (this.kind == Kind.TEAM) return Suggest.strings(source.allTeams(), builder);
        if (this.kind == Kind.ID) return builder.buildFuture();
        if (this.kind == Kind.SOUND) return Suggest.ids(source.availableSounds(), builder);
        if (this.kind == Kind.CRITERIA) {
            Set<String> criteria = new TreeSet<>();
            for (Object id : IScoreObjectiveCriteria.field_96643_a.keySet()) criteria.add((String) id);
            return Suggest.strings(criteria, builder);
        }
        if (!(source instanceof CommandSource server)) return source.customSuggestion(context);
        if (this.kind == Kind.DIMENSION) return Suggest.ids(Dimensions.ids(), builder);
        List<String> names = new ArrayList<>();
        for (Object objective : server.getWorld()
            .getScoreboard()
            .getScoreObjectives()) names.add(((ScoreObjective) objective).getName());
        return Suggest.strings(names, builder);
    }
}
