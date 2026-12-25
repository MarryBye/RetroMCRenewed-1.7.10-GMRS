package com.marrybye.retromcrenewed.modules.commands.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.Bounds;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

/**
 * Reads items such as diamond_sword[damage=3,enchantments={sharpness:5}]. As in 1.13 to 1.20, the NBT can also follow
 * the name directly, because items of mods depend on it.
 */
public final class ItemParser {

    interface Suggester {

        CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
            SuggestionsBuilder builder);
    }

    private static final Suggester NOTHING = (source, context, builder) -> builder.buildFuture();

    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = Errors.dynamic("argument.item.id.invalid");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_COMPONENT = Errors
        .dynamic("arguments.item.component.unknown");
    private static final SimpleCommandExceptionType ERROR_EXPECTED = Errors.simple("arguments.item.component.expected");
    private static final DynamicCommandExceptionType ERROR_REPEATED = Errors
        .dynamic("arguments.item.component.repeated");

    private final StringReader reader;
    private final boolean predicate;
    private final List<Predicate<ItemStack>> tests = new ArrayList<>();
    private Suggester suggestions = NOTHING;
    private Item item;
    /** Of an item that shares its id with others. */
    private int damage;
    private ItemStack stack;

    private ItemParser(StringReader reader, boolean predicate) {
        this.reader = reader;
        this.predicate = predicate;
    }

    public static ItemInput parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        try {
            ItemParser parser = new ItemParser(reader, false);
            parser.parse();
            return new ItemInput(parser.item, parser.stack.getItemDamage(), parser.stack.stackTagCompound);
        } catch (CommandSyntaxException e) {
            reader.setCursor(start);
            throw e;
        }
    }

    /** Tests like *[custom_name] or stone[damage=3|damage=4,!lore]. */
    public static Predicate<ItemStack> parsePredicate(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        try {
            ItemParser parser = new ItemParser(reader, true);
            parser.parse();
            return stack -> {
                if (stack == null || parser.item != null && stack.getItem() != parser.item) return false;
                for (Predicate<ItemStack> test : parser.tests) if (!test.test(stack)) return false;
                return true;
            };
        } catch (CommandSyntaxException e) {
            reader.setCursor(start);
            throw e;
        }
    }

    public static CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder, boolean predicate) {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        ItemParser parser = new ItemParser(reader, predicate);
        try {
            parser.parse();
        } catch (CommandSyntaxException e) {
            // The text is not finished.
        }
        return parser.suggestions.suggest(source, context, builder.createOffset(reader.getCursor()));
    }

    private void parse() throws CommandSyntaxException {
        this.suggestions = (source, context, builder) -> {
            if (this.predicate) builder.suggest("*");
            return Suggest.ids(itemIds(), builder);
        };
        if (this.predicate && this.reader.canRead() && this.reader.peek() == '*') this.reader.skip();
        else readItem();
        this.suggestions = (source, context, builder) -> {
            if (builder.getRemaining()
                .isEmpty()) builder.suggest("[");
            return builder.buildFuture();
        };
        this.stack = new ItemStack(this.item == null ? Item.getItemFromBlock(Blocks.stone) : this.item, 1, this.damage);
        if (this.reader.canRead() && this.reader.peek() == '[') readComponents();
        if (this.reader.canRead() && this.reader.peek() == '{') {
            readValue(ItemComponents.get("custom_data"), true);
            this.suggestions = NOTHING;
        }
    }

    @SuppressWarnings("unchecked")
    private static Set<String> itemIds() {
        Set<String> ids = new HashSet<>(Item.itemRegistry.getKeys());
        ids.addAll(MergedBlocks.getNames(false));
        return ids;
    }

    private void readItem() throws CommandSyntaxException {
        int start = this.reader.getCursor();
        String id = Ids.read(this.reader);
        // The registry gives air for names of blocks that it does not know.
        String name = Ids.withNamespace(id);
        String prefix = RetroMCRenewed.MODID + ":";
        MergedBlocks.Target merged = name.startsWith(prefix) ? MergedBlocks.findItem(name.substring(prefix.length()))
            : null;
        if (merged != null) {
            int damage = merged.getDamage(0);
            this.item = merged.item;
            this.damage = damage;
            if (this.predicate) this.tests.add(stack -> stack.getItemDamage() == damage);
            return;
        }
        this.item = Item.itemRegistry.containsKey(Ids.withNamespace(id)) ? (Item) Item.itemRegistry.getObject(id)
            : null;
        if (this.item == null) {
            this.reader.setCursor(start);
            throw ERROR_UNKNOWN_ITEM.createWithContext(this.reader, Ids.withNamespace(id));
        }
    }

    private void readComponents() throws CommandSyntaxException {
        this.reader.expect('[');
        this.suggestions = this::suggestComponents;
        Set<String> used = new HashSet<>();
        List<Predicate<ItemStack>> alternatives = new ArrayList<>();
        this.reader.skipWhitespace();
        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            boolean negated = this.reader.canRead() && this.reader.peek() == '!';
            if (negated) {
                this.reader.skip();
                this.suggestions = (source, context, builder) -> Suggest.ids(ItemComponents.ids(), builder);
            }
            if (this.predicate) {
                Predicate<ItemStack> test = readTest();
                alternatives.add(negated ? test.negate() : test);
            } else {
                ItemComponents.Component component = readComponent();
                if (!used.add(component.name)) throw ERROR_REPEATED.create("minecraft:" + component.name);
                if (!negated) {
                    expect('=');
                    readValue(component, true);
                }
            }
            this.reader.skipWhitespace();
            this.suggestions = this::suggestNext;
            if (!this.reader.canRead()) break;
            boolean or = this.predicate && this.reader.peek() == '|';
            if (!or && !alternatives.isEmpty()) {
                List<Predicate<ItemStack>> tests = new ArrayList<>(alternatives);
                alternatives.clear();
                this.tests.add(stack -> {
                    for (Predicate<ItemStack> test : tests) if (test.test(stack)) return true;
                    return false;
                });
            }
            if (!or && this.reader.peek() != ',') break;
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = this::suggestComponents;
            if (!this.reader.canRead()) throw ERROR_EXPECTED.createWithContext(this.reader);
        }
        this.reader.expect(']');
        this.suggestions = NOTHING;
    }

    private void expect(char symbol) throws CommandSyntaxException {
        this.suggestions = (source, context, builder) -> {
            if (builder.getRemaining()
                .isEmpty()) builder.suggest(String.valueOf(symbol));
            return builder.buildFuture();
        };
        this.reader.skipWhitespace();
        this.reader.expect(symbol);
        this.suggestions = NOTHING;
        this.reader.skipWhitespace();
    }

    private String readComponentId() throws CommandSyntaxException {
        if (!this.reader.canRead()) throw ERROR_EXPECTED.createWithContext(this.reader);
        int start = this.reader.getCursor();
        while (this.reader.canRead() && (Character.isLetterOrDigit(this.reader.peek()) || this.reader.peek() == '_'
            || this.reader.peek() == ':')) this.reader.skip();
        return this.reader.getString()
            .substring(start, this.reader.getCursor());
    }

    private ItemComponents.Component readComponent() throws CommandSyntaxException {
        int start = this.reader.getCursor();
        String id = readComponentId();
        ItemComponents.Component component = ItemComponents.get(id);
        if (component != null) return component;
        this.reader.setCursor(start);
        throw ERROR_UNKNOWN_COMPONENT.createWithContext(this.reader, Ids.withNamespace(id));
    }

    /** Reads the value of a component, and writes it to the item. */
    private NBTBase readValue(ItemComponents.Component component, boolean apply) throws CommandSyntaxException {
        int start = this.reader.getCursor();
        SnbtReader open = new SnbtReader(this.reader);
        this.suggestions = (source, context, builder) -> NbtHints
            .suggest(source, context, open, builder, component.example);
        NBTBase value = open.readValue();
        if (apply) {
            try {
                component.writer.write(this.stack, value);
            } catch (CommandSyntaxException e) {
                this.reader.setCursor(start);
                throw new CommandSyntaxException(
                    e.getType(),
                    e.getRawMessage(),
                    this.reader.getString(),
                    this.reader.getCursor());
            }
        }
        return value;
    }

    private Predicate<ItemStack> readTest() throws CommandSyntaxException {
        int start = this.reader.getCursor();
        if (Ids.withNamespace(readComponentId())
            .equals("minecraft:count")) {
            expect('=');
            Bounds count = Bounds.ints(this.reader);
            return stack -> count.matches(stack.stackSize);
        }
        this.reader.setCursor(start);
        ItemComponents.Component component = readComponent();
        this.reader.skipWhitespace();
        char next = this.reader.canRead() ? this.reader.peek() : ' ';
        if (next != '=' && next != '~') return component.present;
        this.reader.skip();
        this.reader.skipWhitespace();
        ItemStack kept = this.stack;
        this.stack = new ItemStack(kept.getItem());
        readValue(component, true);
        ItemStack wanted = this.stack;
        this.stack = kept;
        if (component.name.equals("damage")) return stack -> stack.getItemDamage() == wanted.getItemDamage();
        // What the component writes has to be in the NBT of the item.
        return stack -> NbtTools.matches(wanted.stackTagCompound, stack.stackTagCompound);
    }

    private CompletableFuture<Suggestions> suggestComponents(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        builder.suggest("!");
        if (this.predicate) Suggest.ids(Collections.singleton("minecraft:count"), builder, "", "=");
        return Suggest.ids(ItemComponents.ids(), builder, "", "=");
    }

    private CompletableFuture<Suggestions> suggestNext(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        if (builder.getRemaining()
            .isEmpty()) {
            builder.suggest(",")
                .suggest("]");
            if (this.predicate) builder.suggest("|");
        }
        return builder.buildFuture();
    }
}
