package com.marrybye.retromcrenewed.migrator;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;

import com.marrybye.retromcrenewed.migrator.Ids.Change;
import com.marrybye.retromcrenewed.migrator.Nbt.Compound;
import com.marrybye.retromcrenewed.migrator.Table.BlockTarget;
import com.marrybye.retromcrenewed.migrator.Table.ItemTarget;

/** Converts one world in place. It only ever gets a copy. */
final class WorldMigrator {

    private static final int SECTOR = 4096;
    private static final int HEADER = 2 * SECTOR;
    private static final int CHUNKS = 1024;
    private static final int MOST_SECTORS = 255;
    private static final int DEFLATED = 2;

    private final Table table;
    private final Path world;
    private final Log log;
    private Ids ids;

    private final AtomicLong blocks = new AtomicLong();
    private final AtomicLong stacks = new AtomicLong();
    private final AtomicLong entities = new AtomicLong();

    /** Gets what the player should read. */
    interface Log {

        void print(String key, Object... values);

        void setProgress(int done, int all);
    }

    WorldMigrator(Table table, Path world, Log log) {
        this.table = table;
        this.world = world;
        this.log = log;
    }

    /** Whether there is anything to convert. Changes nothing. */
    boolean prepare() throws IOException {
        Path pending = this.getPendingFile();
        Compound data = Files.exists(pending) ? readFile(pending).getCompound("data") : new Compound();
        this.ids = new Ids(this.table, readFile(this.world.resolve("level.dat")), data);
        return this.ids.isChanged();
    }

    private Path getPendingFile() {
        return this.world.resolve("data")
            .resolve(this.table.mod + "_ids.dat");
    }

    void run() throws IOException {
        this.log.print("names", this.ids.renamed, this.ids.blocks.size(), this.ids.items.size());
        List<Path> files;
        try (Stream<Path> found = Files.walk(this.world)) {
            files = found.filter(Files::isRegularFile)
                .collect(Collectors.toList());
        }
        List<Path> work = files.stream()
            .filter(file -> endsWith(file, ".mca") || this.isData(file))
            .collect(Collectors.toList());
        AtomicInteger done = new AtomicInteger();
        try {
            work.parallelStream()
                .forEach(file -> {
                    try {
                        if (endsWith(file, ".mca")) this.convertRegion(file);
                        else this.convertData(file);
                    } catch (IOException e) {
                        throw new UncheckedIOException(file + ": " + e.getMessage(), e);
                    }
                    this.log.setProgress(done.incrementAndGet(), work.size());
                });
        } catch (UncheckedIOException e) {
            throw new IOException(e.getMessage(), e);
        }
        // They come last: with the old names the world is still an old one.
        Path level = this.world.resolve("level.dat");
        Compound root = readFile(level);
        this.convertTags(root.get("Data"));
        this.ids.write(root);
        writeFile(level, root);
        Path old = this.world.resolve("level.dat_old");
        if (Files.exists(old)) Files.copy(level, old, StandardCopyOption.REPLACE_EXISTING);
        this.clearPending();
        this.log.print("done", this.blocks.get(), this.stacks.get(), this.entities.get());
    }

    private static boolean endsWith(Path file, String end) {
        return file.getFileName()
            .toString()
            .endsWith(end);
    }

    /** Players and what mods save for the world. */
    private boolean isData(Path file) {
        return endsWith(file, ".dat") && !file.equals(this.world.resolve("level.dat"))
            && !file.equals(this.getPendingFile());
    }

    private void clearPending() throws IOException {
        Path file = this.getPendingFile();
        if (!Files.exists(file)) return;
        Compound root = readFile(file);
        Compound data = root.getCompound("data");
        data.getCompound("Blocks")
            .keySet()
            .removeAll(this.table.blocks.keySet());
        data.getCompound("Items")
            .keySet()
            .removeAll(this.table.items.keySet());
        writeFile(file, root);
    }

    // Files.

    private static Compound readFile(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(
            new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file))))) {
            return Nbt.read(in);
        }
    }

    private static void writeFile(Path file, Compound root) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file))))) {
            Nbt.write(out, root);
        }
    }

    private void convertData(Path file) throws IOException {
        Compound root;
        try {
            root = readFile(file);
        } catch (IOException e) {
            // Mods may write what they like. The game itself has some files without compression, but without items.
            return;
        }
        if (this.convertTags(root)) writeFile(file, root);
    }

    // Chunks.

    private void convertRegion(Path file) throws IOException {
        byte[] region = Files.readAllBytes(file);
        if (region.length < HEADER) return;
        ByteBuffer header = ByteBuffer.wrap(region, 0, HEADER);
        ByteArrayOutputStream out = new ByteArrayOutputStream(region.length + SECTOR);
        out.write(region, 0, HEADER);
        int[] places = new int[CHUNKS];
        boolean changed = false;
        for (int i = 0; i < CHUNKS; i++) {
            int place = header.getInt(i * 4);
            int start = (place >>> 8) * SECTOR;
            if (place == 0 || start < HEADER || start + 5 > region.length) continue;
            int length = ByteBuffer.wrap(region, start, 4)
                .getInt();
            // The game cannot read such a chunk either.
            if (length < 1 || start + 4L + length > region.length) continue;
            byte[] chunk = this.convertChunk(region, start + 4, length);
            changed |= chunk != null;
            int size = chunk == null ? length : chunk.length;
            int sectors = (size + 4 + SECTOR - 1) / SECTOR;
            if (sectors > MOST_SECTORS) throw new IOException("Chunk " + i + " has become too large");
            places[i] = out.size() / SECTOR << 8 | sectors;
            out.write(
                ByteBuffer.allocate(4)
                    .putInt(size)
                    .array());
            if (chunk == null) out.write(region, start + 4, length);
            else out.write(chunk);
            out.write(new byte[sectors * SECTOR - size - 4]);
        }
        if (!changed) return;
        byte[] converted = out.toByteArray();
        ByteBuffer table = ByteBuffer.wrap(converted);
        for (int i = 0; i < CHUNKS; i++) table.putInt(i * 4, places[i]);
        Files.write(file, converted);
    }

    /** The compression and the data of the chunk, or null if nothing in it has changed. */
    private byte[] convertChunk(byte[] region, int start, int length) throws IOException {
        InputStream packed = new ByteArrayInputStream(region, start + 1, length - 1);
        Compound root;
        try (DataInputStream in = new DataInputStream(
            new BufferedInputStream(
                region[start] == DEFLATED ? new InflaterInputStream(packed) : new GZIPInputStream(packed)))) {
            root = Nbt.read(in);
        }
        Compound level = root.getCompound("Level");
        boolean changed = this.convertTags(level);
        changed |= this.convertBlocks(level);
        if (!changed) return null;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(length + SECTOR);
        bytes.write(DEFLATED);
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new DeflaterOutputStream(bytes)))) {
            Nbt.write(out, root);
        }
        return bytes.toByteArray();
    }

    private boolean convertBlocks(Compound level) {
        if (this.ids.blocks.isEmpty()) return false;
        long count = 0;
        Map<Integer, Compound> tiles = null;
        for (Object element : level.getList("Sections")) {
            Compound section = (Compound) element;
            byte[] low = section.getBytes("Blocks");
            byte[] high = section.getBytes("Add");
            byte[] metas = section.getBytes("Data");
            for (int index = 0; index < low.length; index++) {
                int id = low[index] & 255 | (high == null ? 0 : getHalf(high, index) << 8);
                Change<BlockTarget> change = id == 0 ? null : this.ids.blocks.get(id);
                if (change == null) continue;
                count++;
                low[index] = (byte) change.id;
                if (high == null && change.id > 255) {
                    high = new byte[low.length / 2];
                    section.put("Add", high);
                }
                if (high != null) setHalf(high, index, change.id >> 8);
                BlockTarget target = change.target;
                if (target == null) continue;
                int meta = getHalf(metas, index);
                setHalf(metas, index, target.metas[meta]);
                if (target.tile == null) continue;
                if (tiles == null) tiles = getTiles(level);
                int x = index & 15;
                int y = (section.getInt("Y") << 4) + (index >> 8);
                int z = index >> 4 & 15;
                getTile(level, tiles, x, y, z, target.tile).put(target.key, target.getValue(meta));
            }
        }
        for (Object element : level.getList("TileTicks")) {
            Compound tick = (Compound) element;
            Change<BlockTarget> change = this.ids.blocks.get(tick.getInt("i"));
            if (change != null) tick.put("i", change.id);
        }
        this.blocks.addAndGet(count);
        return count > 0;
    }

    private static int getHalf(byte[] halves, int index) {
        return halves[index >> 1] >> (index & 1) * 4 & 15;
    }

    private static void setHalf(byte[] halves, int index, int value) {
        int shift = (index & 1) * 4;
        halves[index >> 1] = (byte) (halves[index >> 1] & ~(15 << shift) | (value & 15) << shift);
    }

    private static Map<Integer, Compound> getTiles(Compound level) {
        Map<Integer, Compound> tiles = new HashMap<>();
        for (Object element : level.getList("TileEntities")) {
            Compound tile = (Compound) element;
            tiles.put(key(tile.getInt("x"), tile.getInt("y"), tile.getInt("z")), tile);
        }
        return tiles;
    }

    private static int key(int x, int y, int z) {
        return (x & 15) << 12 | (z & 15) << 8 | y;
    }

    /** Signs and shulker boxes have a tile entity already. */
    private static Compound getTile(Compound level, Map<Integer, Compound> tiles, int x, int y, int z, String id) {
        Compound tile = tiles.get(key(x, y, z));
        if (tile != null) return tile;
        tile = new Compound();
        tile.put("id", id);
        tile.put("x", (level.getInt("xPos") << 4) + x);
        tile.put("y", y);
        tile.put("z", (level.getInt("zPos") << 4) + z);
        Nbt.List list = level.getList("TileEntities");
        list.append(tile);
        level.put("TileEntities", list);
        return tile;
    }

    // Items and entities, wherever they are.

    private boolean convertTags(Object tag) {
        boolean changed = false;
        if (tag instanceof Nbt.List) {
            for (Object element : (Nbt.List) tag) changed |= this.convertTags(element);
        } else if (tag instanceof Compound) {
            Compound compound = (Compound) tag;
            for (Object element : compound.values()) changed |= this.convertTags(element);
            changed |= this.convertStack(compound);
            changed |= this.convertEntity(compound, "id");
            changed |= this.convertEntity(compound, "EntityId");
        }
        return changed;
    }

    private boolean convertStack(Compound stack) {
        if (!(stack.get("id") instanceof Short) || !stack.containsKey("Count") || !stack.containsKey("Damage"))
            return false;
        Change<ItemTarget> change = this.ids.items.get(stack.getInt("id"));
        if (change == null) return false;
        stack.put("id", (short) change.id);
        if (change.target != null) stack.put("Damage", (short) change.target.getDamage(stack.getInt("Damage")));
        this.stacks.incrementAndGet();
        return true;
    }

    /** Entities have the mod in front of their name. */
    private boolean convertEntity(Compound compound, String key) {
        if (!(compound.get(key) instanceof String)) return false;
        String name = (String) compound.get(key);
        int dot = name.indexOf('.');
        if (dot < 0 || !this.table.mods.contains(name.substring(0, dot))
            || !this.table.entities.contains(name.substring(dot + 1))) return false;
        compound.put(key, this.table.mod + name.substring(dot));
        this.entities.incrementAndGet();
        return true;
    }
}
