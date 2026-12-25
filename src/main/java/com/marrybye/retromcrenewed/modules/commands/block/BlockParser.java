package com.marrybye.retromcrenewed.modules.commands.block;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

/** Reads blocks such as chest[meta=2]{CustomName:"A"}. Instead of states, blocks of 1.7.10 have a number, meta. */
public final class BlockParser {

    private static final String META = "meta";
    private static final DynamicCommandExceptionType ERROR_UNKNOWN = Errors.dynamic("argument.block.id.invalid");
    private static final Dynamic2CommandExceptionType ERROR_PROPERTY = Errors
        .dynamic2("argument.block.property.unknown");
    private static final Dynamic3CommandExceptionType ERROR_VALUE = Errors.dynamic3("argument.block.property.invalid");
    private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = Errors
        .dynamic2("argument.block.property.novalue");
    private static final SimpleCommandExceptionType ERROR_UNCLOSED = Errors.simple("argument.block.property.unclosed");

    private final StringReader reader;
    private Block block;
    private int metadata = -1;
    private NBTTagCompound tag;
    private SnbtReader openNbt;
    private Consumer<SuggestionsBuilder> suggestions = builder -> {};

    private BlockParser(StringReader reader) {
        this.reader = reader;
    }

    public static BlockInput parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        try {
            BlockParser parser = new BlockParser(reader);
            parser.parse();
            return new BlockInput(parser.block, parser.metadata, parser.tag);
        } catch (CommandSyntaxException e) {
            reader.setCursor(start);
            throw e;
        }
    }

    public static CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SuggestionsBuilder builder) {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        BlockParser parser = new BlockParser(reader);
        try {
            parser.parse();
        } catch (CommandSyntaxException e) {
            // The text is not finished.
        }
        if (parser.openNbt != null) return NbtHints.suggest(
            source,
            context,
            parser.openNbt,
            builder,
            () -> NbtHints.block(parser.block, Math.max(parser.metadata, 0)));
        SuggestionsBuilder rest = builder.createOffset(reader.getCursor());
        parser.suggestions.accept(rest);
        return rest.buildFuture();
    }

    @SuppressWarnings("unchecked")
    private void parse() throws CommandSyntaxException {
        this.suggestions = builder -> {
            Suggest.ids(MergedBlocks.getNames(true), builder);
            Suggest.ids(Block.blockRegistry.getKeys(), builder);
        };
        int start = this.reader.getCursor();
        String id = Ids.read(this.reader);
        String name = Ids.withNamespace(id);
        String prefix = RetroMCRenewed.MODID + ":";
        MergedBlocks.Target merged = name.startsWith(prefix) ? MergedBlocks.findBlock(name.substring(prefix.length()))
            : null;
        if (merged == null && !Block.blockRegistry.containsKey(name)) {
            this.reader.setCursor(start);
            throw ERROR_UNKNOWN.createWithContext(this.reader, name);
        }
        this.block = merged != null ? merged.block : (Block) Block.blockRegistry.getObject(name);
        this.suggestions = builder -> {
            suggestSymbol(builder, "[");
            suggestNbt(builder);
        };
        if (this.reader.canRead() && this.reader.peek() == '[') {
            readProperties(name);
            this.suggestions = this::suggestNbt;
        }
        if (this.reader.canRead() && this.reader.peek() == '{') {
            this.suggestions = builder -> {};
            this.openNbt = new SnbtReader(this.reader);
            this.tag = this.openNbt.readCompound();
            this.openNbt = null;
        }
        if (merged != null) applyMerged(merged);
    }

    /** A block that shares its id with others is the metadata or the tile entity as well. */
    private void applyMerged(MergedBlocks.Target merged) {
        int given = Math.max(this.metadata, 0);
        this.metadata = merged.getMeta(given);
        if (merged.getTile() == null) return;
        if (this.tag == null) this.tag = new NBTTagCompound();
        merged.write(this.tag, given);
    }

    private void readProperties(String name) throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = builder -> {
            suggestSymbol(builder, "]");
            if (META.startsWith(builder.getRemaining())) builder.suggest(META + "=");
        };
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() != ']') {
            int start = this.reader.getCursor();
            String key = this.reader.readString();
            if (!key.equals(META)) {
                this.reader.setCursor(start);
                throw ERROR_PROPERTY.createWithContext(this.reader, name, key);
            }
            this.suggestions = builder -> suggestSymbol(builder, "=");
            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=')
                throw ERROR_NO_VALUE.createWithContext(this.reader, key, name);
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = builder -> { for (int i = 0; i < 16; i++) builder.suggest(i); };
            start = this.reader.getCursor();
            String value = this.reader.readString();
            this.metadata = value.matches("[0-9]|1[0-5]") ? Integer.parseInt(value) : -1;
            if (this.metadata < 0) {
                this.reader.setCursor(start);
                throw ERROR_VALUE.createWithContext(this.reader, name, value, key);
            }
            this.suggestions = builder -> suggestSymbol(builder, "]");
            this.reader.skipWhitespace();
        }
        if (!this.reader.canRead() || this.reader.peek() != ']') throw ERROR_UNCLOSED.createWithContext(this.reader);
        this.reader.skip();
    }

    private static void suggestSymbol(SuggestionsBuilder builder, String symbol) {
        if (builder.getRemaining()
            .isEmpty()) builder.suggest(symbol);
    }

    private void suggestNbt(SuggestionsBuilder builder) {
        if (this.block.hasTileEntity(Math.max(this.metadata, 0))) suggestSymbol(builder, "{");
    }
}
