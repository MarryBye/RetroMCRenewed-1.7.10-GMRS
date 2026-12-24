package com.marrybye.retromcrenewed.modules.commands.selector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

/** Reads selectors like @e[type=cow,limit=3], and knows what can follow at the end of the text. */
public final class EntitySelectorParser {

    interface Suggester {

        void suggest(SuggestionsBuilder builder, Consumer<SuggestionsBuilder> names);
    }

    static final Suggester NOTHING = (builder, names) -> {};

    private static final SimpleCommandExceptionType ERROR_NAME = Errors.simple("argument.entity.invalid");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TYPE = Errors
        .dynamic("argument.entity.selector.unknown");
    private static final SimpleCommandExceptionType ERROR_MISSING_TYPE = Errors
        .simple("argument.entity.selector.missing");
    private static final SimpleCommandExceptionType ERROR_END = Errors.simple("argument.entity.options.unterminated");
    private static final DynamicCommandExceptionType ERROR_VALUE = Errors.dynamic("argument.entity.options.valueless");

    private final StringReader reader;
    private final boolean allowSelectors;
    private final EntitySelector selector = new EntitySelector();
    private int start;
    private Suggester suggestions = NOTHING;

    final Set<String> usedOptions = new HashSet<>();
    /** Options that can be given once as they are, or several times with an exclamation mark. */
    final Set<String> invertedOptions = new HashSet<>();
    Double deltaX;
    Double deltaY;
    Double deltaZ;
    /** The NBT of the option nbt, if the text ends there. */
    SnbtReader openNbt;
    /** The type that the entities must have, for the NBT suggestions. */
    String type;

    public EntitySelectorParser(StringReader reader, boolean allowSelectors) {
        this.reader = reader;
        this.allowSelectors = allowSelectors;
        this.selector.predicates = new ArrayList<>();
    }

    public EntitySelector parse() throws CommandSyntaxException {
        this.start = this.reader.getCursor();
        this.suggestions = this::suggestNameOrSelector;
        if (this.reader.canRead() && this.reader.peek() == '@') {
            if (!this.allowSelectors) throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.createWithContext(this.reader);
            this.reader.skip();
            parseSelector();
        } else {
            parseNameOrUuid();
        }
        createBox();
        return this.selector;
    }

    private void createBox() {
        if (this.deltaX != null || this.deltaY != null || this.deltaZ != null) {
            double x = this.deltaX == null ? 0.0D : this.deltaX;
            double y = this.deltaY == null ? 0.0D : this.deltaY;
            double z = this.deltaZ == null ? 0.0D : this.deltaZ;
            this.selector.box = AxisAlignedBB.getBoundingBox(
                Math.min(x, 0.0D),
                Math.min(y, 0.0D),
                Math.min(z, 0.0D),
                Math.max(x, 0.0D) + 1.0D,
                Math.max(y, 0.0D) + 1.0D,
                Math.max(z, 0.0D) + 1.0D);
        }
    }

    private void parseSelector() throws CommandSyntaxException {
        EntitySelector result = this.selector;
        result.usesSelector = true;
        this.suggestions = this::suggestSelector;
        if (!this.reader.canRead()) throw ERROR_MISSING_TYPE.createWithContext(this.reader);
        int at = this.reader.getCursor();
        char kind = this.reader.read();
        result.maxResults = kind == 'a' || kind == 'e' ? Integer.MAX_VALUE : 1;
        result.includesEntities = kind == 'e' || kind == 'n' || kind == 's';
        switch (kind) {
            case 'a', 'e' -> {}
            case 'n', 'p' -> result.order = EntitySelector.NEAREST;
            case 'r' -> result.order = EntitySelector.RANDOM;
            case 's' -> result.currentEntity = true;
            default -> {
                this.reader.setCursor(at);
                throw ERROR_UNKNOWN_TYPE.createWithContext(this.reader, "@" + kind);
            }
        }
        if (!result.includesEntities) this.type = GameIds.PLAYER;
        if (kind == 'e' || kind == 'n') result.predicates.add(Entity::isEntityAlive);
        this.suggestions = (builder, names) -> builder.suggest("[");
        if (this.reader.canRead() && this.reader.peek() == '[') {
            this.reader.skip();
            this.suggestions = (builder, names) -> {
                builder.suggest("]");
                EntitySelectorOptions.suggestNames(this, builder);
            };
            parseOptions();
        }
    }

    private void parseNameOrUuid() throws CommandSyntaxException {
        if (this.reader.canRead()) this.suggestions = (builder, names) -> {
            SuggestionsBuilder whole = builder.createOffset(this.start);
            names.accept(whole);
            builder.add(whole);
        };
        int at = this.reader.getCursor();
        String name = this.reader.readString();
        this.selector.maxResults = 1;
        if (name.length() == 36) {
            try {
                this.selector.entityUuid = UUID.fromString(name);
                this.selector.includesEntities = true;
                return;
            } catch (IllegalArgumentException e) {
                // Then it is a wrong name.
            }
        }
        if (name.isEmpty() || name.length() > 16) {
            this.reader.setCursor(at);
            throw ERROR_NAME.createWithContext(this.reader);
        }
        this.selector.playerName = name;
    }

    private void parseOptions() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            int at = this.reader.getCursor();
            this.suggestions = this::suggestOption;
            String key = this.reader.readString();
            EntitySelectorOptions.Option option = EntitySelectorOptions.get(this, key, at);
            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                this.reader.setCursor(at);
                throw ERROR_VALUE.createWithContext(this.reader, key);
            }
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = NOTHING;
            option.read(this);
            this.usedOptions.add(key);
            this.reader.skipWhitespace();
            this.suggestions = (builder, names) -> builder.suggest(",")
                .suggest("]");
            if (!this.reader.canRead()) break;
            if (this.reader.peek() == ']') break;
            if (this.reader.peek() != ',') throw ERROR_END.createWithContext(this.reader);
            this.reader.skip();
            this.suggestions = this::suggestOption;
        }
        if (!this.reader.canRead()) throw ERROR_END.createWithContext(this.reader);
        this.reader.skip();
        this.suggestions = NOTHING;
    }

    private void suggestOption(SuggestionsBuilder builder, Consumer<SuggestionsBuilder> names) {
        EntitySelectorOptions.suggestNames(this, builder);
    }

    boolean readInversion() {
        this.reader.skipWhitespace();
        if (!this.reader.canRead() || this.reader.peek() != '!') return false;
        this.reader.skip();
        this.reader.skipWhitespace();
        return true;
    }

    StringReader getReader() {
        return this.reader;
    }

    EntitySelector getSelector() {
        return this.selector;
    }

    void setSuggestions(Suggester suggester) {
        this.suggestions = suggester;
    }

    private static void suggestSelectors(SuggestionsBuilder builder) {
        builder.suggest("@p", Texts.message("argument.entity.selector.nearestPlayer"));
        builder.suggest("@a", Texts.message("argument.entity.selector.allPlayers"));
        builder.suggest("@r", Texts.message("argument.entity.selector.randomPlayer"));
        builder.suggest("@s", Texts.message("argument.entity.selector.self"));
        builder.suggest("@e", Texts.message("argument.entity.selector.allEntities"));
        builder.suggest("@n", Texts.message("argument.entity.selector.nearestEntity"));
    }

    private void suggestNameOrSelector(SuggestionsBuilder builder, Consumer<SuggestionsBuilder> names) {
        names.accept(builder);
        if (this.allowSelectors) suggestSelectors(builder);
    }

    private void suggestSelector(SuggestionsBuilder builder, Consumer<SuggestionsBuilder> names) {
        SuggestionsBuilder whole = builder.createOffset(builder.getStart() - 1);
        suggestSelectors(whole);
        builder.add(whole);
    }

    /** Suggestions for the end of the text. */
    public static CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder, Consumer<SuggestionsBuilder> names) {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        EntitySelectorParser parser = new EntitySelectorParser(reader, source.allowsSelectors());
        try {
            parser.parse();
            parser.openNbt = null;
        } catch (CommandSyntaxException e) {
            // The text is not finished.
        }
        if (parser.openNbt != null) {
            // Only the server knows the data of entities.
            return NbtHints.suggest(source, context, parser.openNbt, builder, () -> NbtHints.entity(parser.type));
        }
        SuggestionsBuilder rest = builder.createOffset(reader.getCursor());
        parser.suggestions.suggest(rest, names);
        return rest.buildFuture();
    }
}
