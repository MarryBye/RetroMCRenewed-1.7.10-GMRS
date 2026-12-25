package com.marrybye.retromcrenewed.migrator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What became of the old names. The mod writes the file, see its class MigrationTable. */
final class Table {

    /** Where a block went, by its old metadata. */
    static final class BlockTarget {

        final String name;
        final boolean hasItem;
        final int[] metas;
        /** Tile entity that it needs, or null; the key and the value that tell it what the block was. */
        final String tile;
        final String key;
        final String[] values;

        private BlockTarget(String[] line) {
            this.name = line[2];
            this.hasItem = Boolean.parseBoolean(line[3]);
            this.metas = toInts(line[4]);
            this.tile = line.length > 5 ? line[5] : null;
            this.key = line.length > 5 ? line[6] : null;
            this.values = line.length > 5 ? line[7].split(",") : null;
        }

        Object getValue(int meta) {
            return this.key.equals("Color") ? (Object) Byte.valueOf(this.values[meta]) : this.values[meta];
        }
    }

    static final class ItemTarget {

        final String name;
        /** Whether it is the item of the block with the same name, which has the same id. */
        final boolean ofBlock;
        private final int[] damages;

        private ItemTarget(String[] line) {
            this.name = line[2];
            this.ofBlock = Boolean.parseBoolean(line[3]);
            this.damages = toInts(line[4]);
        }

        int getDamage(int old) {
            return this.damages[old & 15];
        }
    }

    final List<String> mods = new ArrayList<>();
    final Map<String, String> renamed = new HashMap<>();
    final Map<String, BlockTarget> blocks = new HashMap<>();
    final Map<String, ItemTarget> items = new HashMap<>();
    /** Everything that the mod registers now. */
    final Set<String> known = new HashSet<>();
    final Set<String> entities = new HashSet<>();
    String mod;

    static Table load() throws IOException {
        try (InputStream in = Table.class.getResourceAsStream("/migration.txt")) {
            return new Table(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        }
    }

    Table(BufferedReader reader) throws IOException {
        for (String text = reader.readLine(); text != null; text = reader.readLine()) {
            String[] line = text.split("\t");
            switch (line[0]) {
                case "own":
                    this.mod = line[1];
                    break;
                case "mod":
                    this.mods.add(line[1]);
                    break;
                case "renamed":
                    this.renamed.put(line[1], line[2]);
                    break;
                case "block":
                    this.blocks.put(line[1], new BlockTarget(line));
                    break;
                case "item":
                    this.items.put(line[1], new ItemTarget(line));
                    break;
                case "known":
                    this.known.add(line[1]);
                    break;
                case "entity":
                    this.entities.add(line[1]);
                    break;
                default:
                    break;
            }
        }
    }

    private static int[] toInts(String text) {
        String[] parts = text.split(",");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) numbers[i] = Integer.parseInt(parts[i]);
        return numbers;
    }
}
