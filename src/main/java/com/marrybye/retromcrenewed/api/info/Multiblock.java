package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

/**
 * Something that players build out of several blocks. Layers go from the bottom to the top, their rows from north to
 * south, their letters from west to east:
 *
 * <pre>
 * Multiblock.of("golem", new ItemStack(Blocks.pumpkin))
 *     .where('I', Blocks.iron_block, 0)
 *     .where('P', Blocks.pumpkin, 2)
 *     .layer(" I ")
 *     .layer("III")
 *     .layer(" P ");
 * </pre>
 */
public final class Multiblock {

    /** One way to fill a place. */
    public static final class State {

        public final Block block;
        public final int meta;
        private final ItemStack item;

        public State(Block block, int meta) {
            this(block, meta, null);
        }

        /** @param item what players need for it, null for the item of the block */
        public State(Block block, int meta, ItemStack item) {
            this.block = block;
            this.meta = meta;
            this.item = item;
        }

        /** A block that appears by itself, like the inside of a portal. */
        public static State appearing(Block block, int meta) {
            return new State(block, meta, new ItemStack((Item) null));
        }

        /** Null for liquids and what nobody has to bring. */
        public ItemStack getItem() {
            if (this.item != null && this.item.getItem() == null) return null;
            if (this.item != null) return this.item;
            ItemStack stack = new ItemStack(this.block, 1, this.block.damageDropped(this.meta));
            return stack.getItem() == null ? null : stack;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof State && ((State) other).block == this.block && ((State) other).meta == this.meta
            // Machines are often the same block, and only their tile entity and their item differ.
                && (this.item == ((State) other).item || ItemStack.areItemStacksEqual(this.item, ((State) other).item));
        }

        @Override
        public int hashCode() {
            return this.block.hashCode() * 31 + this.meta;
        }
    }

    /** A place of the structure and everything that fits there. */
    public static final class Cell {

        public final int x;
        public final int y;
        public final int z;
        public final List<State> states;
        private final Consumer<TileEntity> tile;

        private Cell(int x, int y, int z, List<State> states, Consumer<TileEntity> tile) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.states = states;
            this.tile = tile;
        }

        /** Gives the tile entity that is only drawn what it needs. */
        public void prepare(TileEntity entity) {
            if (this.tile != null) this.tile.accept(entity);
        }
    }

    private final String id;
    private final ItemStack result;
    private final Map<Character, List<State>> letters = new HashMap<>();
    private final Map<Character, Consumer<TileEntity>> tiles = new HashMap<>();
    private final Map<List<Integer>, Cell> cells = new LinkedHashMap<>();
    private final List<ItemStack> makes = new ArrayList<>();
    private final List<ItemStack> tools = new ArrayList<>();
    private String name;
    private Object[] values = {};
    private Supplier<String> note;
    private int height;

    private Multiblock(String id, ItemStack result) {
        this.id = id;
        this.result = result;
    }

    /**
     * @param id     unique, with the id of the mod
     * @param result the item that stands for it: usually the block in its middle
     */
    public static Multiblock of(String id, ItemStack result) {
        return new Multiblock(id, result);
    }

    /**
     * The key of its name. Without one it has the name of its item.
     *
     * @param values what the text needs
     */
    public Multiblock name(String key, Object... values) {
        this.name = key;
        this.values = values.clone();
        return this;
    }

    /**
     * The key of a text about how to start it and what it is good for.
     *
     * @param values what the text needs
     */
    public Multiblock note(String key, Object... values) {
        return this.note(() -> StatCollector.translateToLocalFormatted(key, values));
    }

    /** A text that comes from elsewhere. It is asked for whenever it is shown and can have several lines. */
    public Multiblock note(Supplier<String> text) {
        this.note = text;
        return this;
    }

    /** Other things that somebody gets by it. */
    public Multiblock makes(ItemStack... items) {
        this.makes.addAll(Arrays.asList(items));
        return this;
    }

    /** Things that are needed, but are no blocks of it, like a wand. */
    public Multiblock with(ItemStack... items) {
        this.tools.addAll(Arrays.asList(items));
        return this;
    }

    public Multiblock where(char letter, Block block, int meta) {
        return this.where(letter, new State(block, meta));
    }

    /** Any of them. Pictures show the first one. */
    public Multiblock where(char letter, State... states) {
        this.letters.put(letter, Collections.unmodifiableList(Arrays.asList(states.clone())));
        return this;
    }

    /** For blocks whose looks are in their tile entity. */
    public Multiblock tile(char letter, Consumer<TileEntity> tile) {
        this.tiles.put(letter, tile);
        return this;
    }

    /** The next layer. A space is a place where nothing is needed. */
    public Multiblock layer(String... rows) {
        for (int z = 0; z < rows.length; z++) for (int x = 0; x < rows[z].length(); x++) {
            char letter = rows[z].charAt(x);
            if (letter == ' ') continue;
            List<State> states = this.letters.get(letter);
            if (states == null) throw new IllegalArgumentException(this.id + ": no block for " + letter);
            this.put(x, this.height, z, states, this.tiles.get(letter));
        }
        this.height++;
        return this;
    }

    /** For structures that are made by a program. */
    public Multiblock put(int x, int y, int z, State... states) {
        return this.put(x, y, z, Collections.unmodifiableList(Arrays.asList(states.clone())), null);
    }

    public Multiblock put(int x, int y, int z, List<State> states, Consumer<TileEntity> tile) {
        this.cells.put(Arrays.asList(x, y, z), new Cell(x, y, z, states, tile));
        return this;
    }

    public String getId() {
        return this.id;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public String getName() {
        return this.name != null ? StatCollector.translateToLocalFormatted(this.name, this.values)
            : this.result.getDisplayName();
    }

    /** The text; null if there is nothing to say. */
    public String getNote() {
        return this.note == null ? null : this.note.get();
    }

    public List<ItemStack> getMakes() {
        return this.makes;
    }

    public List<ItemStack> getTools() {
        return this.tools;
    }

    public Collection<Cell> getCells() {
        return this.cells.values();
    }

    /** How many of each block are needed. Places with the same choice belong together. */
    public Map<List<State>, Integer> getMaterials() {
        Map<List<State>, Integer> counts = new LinkedHashMap<>();
        for (Cell cell : this.cells.values()) counts.merge(cell.states, 1, Integer::sum);
        return counts;
    }
}
