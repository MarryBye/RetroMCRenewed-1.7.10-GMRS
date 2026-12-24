package com.marrybye.retromcrenewed.modules.commands.selector;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.EntityTags;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.Bounds;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameModeArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.ScoreHolderArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.EntityData;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

/** The options of selectors. Without those for advancements and predicates, which 1.7.10 does not have. */
final class EntitySelectorOptions {

    interface Reader {

        void read(EntitySelectorParser parser) throws CommandSyntaxException;
    }

    static final class Option {

        private final String name;
        private final Reader reader;
        private final Predicate<EntitySelectorParser> usable;

        Option(String name, Reader reader, Predicate<EntitySelectorParser> usable) {
            this.name = name;
            this.reader = reader;
            this.usable = usable;
        }

        void read(EntitySelectorParser parser) throws CommandSyntaxException {
            this.reader.read(parser);
        }
    }

    private static final DynamicCommandExceptionType ERROR_UNKNOWN = Errors.dynamic("argument.entity.options.unknown");
    private static final DynamicCommandExceptionType ERROR_INAPPLICABLE = Errors
        .dynamic("argument.entity.options.inapplicable");
    private static final SimpleCommandExceptionType ERROR_DISTANCE = Errors
        .simple("argument.entity.options.distance.negative");
    private static final SimpleCommandExceptionType ERROR_LEVEL = Errors
        .simple("argument.entity.options.level.negative");
    private static final SimpleCommandExceptionType ERROR_LIMIT = Errors
        .simple("argument.entity.options.limit.toosmall");
    private static final DynamicCommandExceptionType ERROR_SORT = Errors
        .dynamic("argument.entity.options.sort.irreversible");
    private static final DynamicCommandExceptionType ERROR_MODE = Errors
        .dynamic("argument.entity.options.mode.invalid");
    private static final DynamicCommandExceptionType ERROR_TYPE = Errors
        .dynamic("argument.entity.options.type.invalid");

    private static final Map<String, Option> OPTIONS = new LinkedHashMap<>();

    private static void add(String name, Reader reader, Predicate<EntitySelectorParser> usable) {
        OPTIONS.put(name, new Option(name, reader, usable));
    }

    private static void addOnce(String name, Reader reader) {
        add(name, reader, parser -> !parser.usedOptions.contains(name));
    }

    /** An option of which one value can be asked for, or several can be excluded. */
    private static void addInvertible(String name, Reader reader) {
        add(name, reader, parser -> canUse(parser, name, true) || canUse(parser, name, false));
    }

    private static boolean canUse(EntitySelectorParser parser, String name, boolean inverted) {
        return !parser.usedOptions.contains(name) || inverted && parser.invertedOptions.contains(name);
    }

    static {
        addInvertible("name", parser -> {
            boolean inverted = readInversion(parser, "name");
            String name = parser.getReader()
                .readString();
            parser.getSelector().predicates.add(
                e -> e.getCommandSenderName()
                    .equals(name) != inverted);
        });
        addOnce("distance", parser -> {
            int start = parser.getReader()
                .getCursor();
            Bounds value = Bounds.doubles(parser.getReader());
            if (value.hasNegative()) throw back(parser, start, ERROR_DISTANCE);
            parser.getSelector().distance = value;
            parser.getSelector().worldLimited = true;
        });
        addOnce("level", parser -> {
            int start = parser.getReader()
                .getCursor();
            Bounds value = Bounds.ints(parser.getReader());
            if (value.hasNegative()) throw back(parser, start, ERROR_LEVEL);
            parser.getSelector().includesEntities = false;
            parser.getSelector().predicates
                .add(e -> e instanceof EntityPlayerMP player && value.matches(player.experienceLevel));
        });
        addOnce("x", parser -> parser.getSelector().x = readPlace(parser));
        addOnce("y", parser -> parser.getSelector().y = readPlace(parser));
        addOnce("z", parser -> parser.getSelector().z = readPlace(parser));
        addOnce("dx", parser -> parser.deltaX = readPlace(parser));
        addOnce("dy", parser -> parser.deltaY = readPlace(parser));
        addOnce("dz", parser -> parser.deltaZ = readPlace(parser));
        addOnce("x_rotation", parser -> addRotation(parser, e -> e.rotationPitch));
        addOnce("y_rotation", parser -> addRotation(parser, e -> e.rotationYaw));
        add("limit", parser -> {
            int start = parser.getReader()
                .getCursor();
            int count = parser.getReader()
                .readInt();
            if (count < 1) throw back(parser, start, ERROR_LIMIT);
            parser.getSelector().maxResults = count;
        }, parser -> !parser.getSelector().currentEntity && !parser.usedOptions.contains("limit"));
        add("sort", parser -> {
            int start = parser.getReader()
                .getCursor();
            parser.setSuggestions(
                (builder, names) -> Suggest.strings(builder, "nearest", "furthest", "random", "arbitrary"));
            String name = parser.getReader()
                .readUnquotedString();
            parser.getSelector().order = switch (name) {
                case "nearest" -> EntitySelector.NEAREST;
                case "furthest" -> EntitySelector.FURTHEST;
                case "random" -> EntitySelector.RANDOM;
                case "arbitrary" -> EntitySelector.ARBITRARY;
                default -> throw back(parser, start, ERROR_SORT, name);
            };
        }, parser -> !parser.getSelector().currentEntity && !parser.usedOptions.contains("sort"));
        addInvertible("gamemode", parser -> {
            suggestValues(parser, "gamemode", GameModeArgument.names());
            int start = parser.getReader()
                .getCursor();
            boolean inverted = readInversion(parser, "gamemode");
            String name = parser.getReader()
                .readUnquotedString();
            WorldSettings.GameType mode = GameModeArgument.byName(name);
            if (mode == null) throw back(parser, start, ERROR_MODE, name);
            parser.getSelector().includesEntities = false;
            parser.getSelector().predicates.add(
                e -> e instanceof EntityPlayerMP player
                    && player.theItemInWorldManager.getGameType() == mode != inverted);
        });
        addInvertible("team", parser -> {
            boolean inverted = readInversion(parser, "team");
            String name = parser.getReader()
                .readUnquotedString();
            parser.getSelector().predicates.add(e -> {
                Team team = e.worldObj.getScoreboard()
                    .getPlayersTeam(ScoreHolderArgument.nameOf(e));
                return (team == null ? "" : team.getRegisteredName()).equals(name) != inverted;
            });
        });
        addInvertible("type", parser -> {
            Set<String> ids = new LinkedHashSet<>(
                GameIds.entities()
                    .ids());
            ids.add(GameIds.PLAYER);
            suggestValues(parser, "type", ids);
            int start = parser.getReader()
                .getCursor();
            boolean inverted = readInversion(parser, "type");
            String id = Ids.read(parser.getReader());
            boolean isPlayer = Ids.withNamespace(id)
                .equalsIgnoreCase(GameIds.PLAYER);
            Class<?> type = isPlayer ? null
                : GameIds.entities()
                    .get(id);
            if (type == null && !isPlayer) throw back(parser, start, ERROR_TYPE, id);
            if (isPlayer && !inverted) parser.getSelector().includesEntities = false;
            if (!inverted) parser.type = isPlayer ? GameIds.PLAYER
                : GameIds.entities()
                    .id(type);
            parser.getSelector().predicates
                .add(e -> (isPlayer ? e instanceof EntityPlayer : e.getClass() == type) != inverted);
        });
        add("tag", parser -> {
            boolean inverted = parser.readInversion();
            String tag = parser.getReader()
                .readUnquotedString();
            parser.getSelector().predicates.add(e -> {
                Set<String> tags = EntityTags.get(e);
                return (tag.isEmpty() ? tags.isEmpty() : tags.contains(tag)) != inverted;
            });
        }, parser -> true);
        add("nbt", parser -> {
            boolean inverted = parser.readInversion();
            parser.openNbt = new SnbtReader(parser.getReader());
            NBTTagCompound pattern = parser.openNbt.readCompound();
            parser.openNbt = null;
            parser.getSelector().predicates.add(e -> NbtTools.matches(pattern, EntityData.read(e)) != inverted);
        }, parser -> true);
        addOnce("scores", EntitySelectorOptions::readScores);
    }

    private EntitySelectorOptions() {}

    private static double readPlace(EntitySelectorParser parser) throws CommandSyntaxException {
        parser.getSelector().worldLimited = true;
        return parser.getReader()
            .readDouble();
    }

    private static void addRotation(EntitySelectorParser parser, Function<Entity, Float> rotation)
        throws CommandSyntaxException {
        Bounds range = Bounds.degrees(parser.getReader());
        float min = MathHelper.wrapAngleTo180_float(range.min == null ? 0.0F : range.min.floatValue());
        float max = MathHelper.wrapAngleTo180_float(range.max == null ? 359.0F : range.max.floatValue());
        parser.getSelector().predicates.add(e -> {
            float angle = MathHelper.wrapAngleTo180_float(rotation.apply(e));
            return min > max ? angle >= min || angle <= max : angle >= min && angle <= max;
        });
    }

    private static void readScores(EntitySelectorParser parser) throws CommandSyntaxException {
        StringReader reader = parser.getReader();
        Map<String, Bounds> expected = new HashMap<>();
        reader.expect('{');
        reader.skipWhitespace();
        while (reader.canRead() && reader.peek() != '}') {
            reader.skipWhitespace();
            String name = reader.readUnquotedString();
            reader.skipWhitespace();
            reader.expect('=');
            reader.skipWhitespace();
            expected.put(name, Bounds.ints(reader));
            reader.skipWhitespace();
            if (reader.canRead() && reader.peek() == ',') reader.skip();
        }
        reader.expect('}');
        parser.getSelector().predicates.add(e -> {
            Scoreboard scoreboard = e.worldObj.getScoreboard();
            Map<?, ?> scores = scoreboard.func_96510_d(ScoreHolderArgument.nameOf(e));
            for (Map.Entry<String, Bounds> entry : expected.entrySet()) {
                ScoreObjective objective = scoreboard.getObjective(entry.getKey());
                Score score = objective == null ? null : (Score) scores.get(objective);
                if (score == null || !entry.getValue()
                    .matches(score.getScorePoints())) return false;
            }
            return true;
        });
    }

    private static boolean readInversion(EntitySelectorParser parser, String option) throws CommandSyntaxException {
        int start = parser.getReader()
            .getCursor();
        boolean inverted = parser.readInversion();
        if (!canUse(parser, option, inverted)) throw back(parser, start, ERROR_INAPPLICABLE, option);
        if (inverted) parser.invertedOptions.add(option);
        return inverted;
    }

    private static void suggestValues(EntitySelectorParser parser, String option, Collection<String> values) {
        boolean plain = canUse(parser, option, false);
        boolean inverted = canUse(parser, option, true);
        parser.setSuggestions((builder, names) -> {
            if (inverted) Suggest.ids(values, builder, "!", "");
            if (plain) Suggest.ids(values, builder);
        });
    }

    private static CommandSyntaxException back(EntitySelectorParser parser, int start,
        SimpleCommandExceptionType error) {
        parser.getReader()
            .setCursor(start);
        return error.createWithContext(parser.getReader());
    }

    private static CommandSyntaxException back(EntitySelectorParser parser, int start,
        DynamicCommandExceptionType error, String value) {
        parser.getReader()
            .setCursor(start);
        return error.createWithContext(parser.getReader(), value);
    }

    static Option get(EntitySelectorParser parser, String name, int start) throws CommandSyntaxException {
        Option option = OPTIONS.get(name);
        if (option == null) throw back(parser, start, ERROR_UNKNOWN, name);
        if (!option.usable.test(parser)) throw back(parser, start, ERROR_INAPPLICABLE, name);
        return option;
    }

    static void suggestNames(EntitySelectorParser parser, SuggestionsBuilder builder) {
        String typed = builder.getRemaining()
            .toLowerCase(Locale.ROOT);
        for (Option option : OPTIONS.values()) {
            if (option.usable.test(parser) && option.name.startsWith(typed)) builder
                .suggest(option.name + "=", Texts.message("argument.entity.options." + option.name + ".description"));
        }
    }
}
