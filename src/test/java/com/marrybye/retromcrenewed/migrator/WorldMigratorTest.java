package com.marrybye.retromcrenewed.migrator;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.marrybye.retromcrenewed.migrator.Nbt.Compound;

public class WorldMigratorTest {

    private static final String TABLE = "own\tnew\nmod\told\nknown\tbnew:mud\nknown\tinew:mud\nknown\tbnew:stairs\n"
        + "known\tinew:stairs\nentity\tfrog\n"
        + "block\toak_stairs\tnew:stairs\ttrue\t0,1,2,3,4,5,6,7,0,1,2,3,4,5,6,7\tnew:shape\tMaterial\t"
        + "oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak,oak\n"
        + "item\toak_stairs\tnew:stairs\ttrue\t9,9,9,9,9,9,9,9,9,9,9,9,9,9,9,9\n";
    private static final int MUD = 200;
    private static final int STAIRS = 201;
    /** The first number that is neither used nor blocked. */
    private static final int FREE = 177;

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private Path world;

    @Before
    public void createWorld() throws IOException {
        this.world = this.folder.newFolder("World")
            .toPath();
        Files.createDirectories(this.world.resolve("region"));
        Files.createDirectories(this.world.resolve("playerdata"));
        Compound forge = new Compound();
        Nbt.List ids = new Nbt.List(10);
        ids.append(id("\u0001minecraft:stone", 1));
        ids.append(id("\u0001other:block", 176));
        ids.append(id("\u0001old:mud", MUD));
        ids.append(id("\u0002old:mud", MUD));
        ids.append(id("\u0001old:oak_stairs", STAIRS));
        ids.append(id("\u0002old:oak_stairs", STAIRS));
        ids.append(id("\u0001old:lost", 202));
        ids.append(id("\u0001old:ore_tin", 203));
        forge.put("ItemData", ids);
        forge.put("BlockedItemIds", new int[] { 178 });
        Compound level = new Compound();
        level.put("Data", new Compound());
        level.put("FML", forge);
        write(this.world.resolve("level.dat"), level);

        Compound player = new Compound();
        Nbt.List inventory = new Nbt.List(10);
        Compound box = stack(1, 0);
        Compound inside = new Compound();
        inside.put("Anything", stack(STAIRS, 0));
        box.put("tag", inside);
        inventory.append(box);
        inventory.append(stack(MUD, 3));
        player.put("Inventory", inventory);
        write(this.world.resolve("playerdata/player.dat"), player);
        Files.write(this.world.resolve("playerdata/broken.dat"), new byte[] { 1, 2, 3 });
        this.writeRegion();
    }

    private static Compound id(String name, int id) {
        Compound pair = new Compound();
        pair.put("K", name);
        pair.put("V", id);
        return pair;
    }

    private static Compound stack(int id, int damage) {
        Compound stack = new Compound();
        stack.put("id", (short) id);
        stack.put("Count", (byte) 5);
        stack.put("Damage", (short) damage);
        return stack;
    }

    private static void write(Path file, Compound root) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(file)))) {
            Nbt.write(out, root);
        }
    }

    private static Compound read(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(Files.newInputStream(file)))) {
            return Nbt.read(in);
        }
    }

    /** One chunk at 3, 0 with stairs at 1, 18, 2 whose metadata is 6. */
    private void writeRegion() throws IOException {
        Compound section = new Compound();
        section.put("Y", (byte) 1);
        byte[] blocks = new byte[4096];
        int index = 2 << 8 | 2 << 4 | 1;
        blocks[index] = (byte) STAIRS;
        blocks[0] = (byte) MUD;
        blocks[1] = 1;
        section.put("Blocks", blocks);
        byte[] metas = new byte[2048];
        metas[index >> 1] = 6 << 4;
        section.put("Data", metas);
        Nbt.List sections = new Nbt.List(10);
        sections.append(section);
        Compound frog = new Compound();
        frog.put("id", "old.frog");
        Nbt.List entities = new Nbt.List(10);
        entities.append(frog);
        Compound level = new Compound();
        level.put("xPos", 3);
        level.put("zPos", 0);
        level.put("Sections", sections);
        level.put("Entities", entities);
        level.put("TileEntities", new Nbt.List(1));
        Compound root = new Compound();
        root.put("Level", level);
        ByteArrayOutputStream chunk = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(chunk))) {
            Nbt.write(out, root);
        }
        ByteBuffer region = ByteBuffer.allocate(4096 * 4);
        region.putInt(3 * 4, 2 << 8 | 1);
        region.putInt(4096 + 3 * 4, 12345);
        region.putInt(8192, chunk.size() + 1);
        region.put(8196, (byte) 2);
        region.position(8197);
        region.put(chunk.toByteArray());
        Files.write(this.world.resolve("region/r.0.0.mca"), region.array());
    }

    private Path convert(Path source) throws IOException {
        Table table = new Table(new BufferedReader(new StringReader(TABLE)));
        return new Archive(table, new WorldMigrator.Log() {

            @Override
            public void print(String key, Object... values) {}

            @Override
            public void setProgress(int done, int all) {}
        }).convert(source);
    }

    private static Map<String, Integer> readIds(Compound level) {
        Map<String, Integer> ids = new HashMap<>();
        for (Object pair : level.getCompound("FML")
            .getList("ItemData")) ids.put((String) ((Compound) pair).get("K"), ((Compound) pair).getInt("V"));
        return ids;
    }

    @Test
    public void theNamesInLevelDatAreNew() throws IOException {
        Compound level = read(
            this.convert(this.world)
                .resolve("level.dat"));
        Map<String, Integer> expected = new HashMap<>();
        expected.put("\u0001minecraft:stone", 1);
        expected.put("\u0001other:block", 176);
        expected.put("\u0001new:mud", MUD);
        expected.put("\u0002new:mud", MUD);
        expected.put("\u0001new:stairs", FREE);
        expected.put("\u0002new:stairs", FREE);
        // Which ores there are depends on the other mods.
        expected.put("\u0001new:ore_tin", 203);
        // Nobody knows it, so the game decides.
        expected.put("\u0001old:lost", 202);
        assertEquals(expected, readIds(level));
        assertArrayEquals(
            new int[] { 178 },
            (int[]) level.getCompound("FML")
                .get("BlockedItemIds"));
    }

    @Test
    public void blocksEntitiesAndItemsAreConverted() throws IOException {
        Path converted = this.convert(this.world);
        byte[] region = Files.readAllBytes(converted.resolve("region/r.0.0.mca"));
        ByteBuffer buffer = ByteBuffer.wrap(region);
        assertEquals(12345, buffer.getInt(4096 + 3 * 4));
        int start = (buffer.getInt(3 * 4) >>> 8) * 4096;
        Compound level = Nbt
            .read(
                new DataInputStream(
                    new InflaterInputStream(new ByteArrayInputStream(region, start + 5, buffer.getInt(start) - 1))))
            .getCompound("Level");
        Compound section = (Compound) level.getList("Sections")
            .get(0);
        int index = 2 << 8 | 2 << 4 | 1;
        assertEquals(FREE, section.getBytes("Blocks")[index] & 255);
        assertEquals(6 << 4, section.getBytes("Data")[index >> 1]);
        assertEquals(MUD, section.getBytes("Blocks")[0] & 255);
        assertEquals(1, section.getBytes("Blocks")[1]);
        assertNull(section.get("Add"));
        Compound tile = (Compound) level.getList("TileEntities")
            .get(0);
        assertEquals("new:shape", tile.get("id"));
        assertEquals("oak", tile.get("Material"));
        assertEquals(3 * 16 + 1, tile.getInt("x"));
        assertEquals(16 + 2, tile.getInt("y"));
        assertEquals(2, tile.getInt("z"));
        assertEquals(
            "new.frog",
            ((Compound) level.getList("Entities")
                .get(0)).get("id"));

        Nbt.List inventory = read(converted.resolve("playerdata/player.dat")).getList("Inventory");
        Compound inside = ((Compound) inventory.get(0)).getCompound("tag")
            .getCompound("Anything");
        assertEquals(FREE, inside.getInt("id"));
        assertEquals(9, inside.getInt("Damage"));
        assertEquals(MUD, ((Compound) inventory.get(1)).getInt("id"));
        assertEquals(3, ((Compound) inventory.get(1)).getInt("Damage"));
    }

    @Test
    public void theOriginalStaysAndTheResultIsNotConvertedAgain() throws IOException {
        byte[] before = Files.readAllBytes(this.world.resolve("region/r.0.0.mca"));
        Path converted = this.convert(this.world);
        assertArrayEquals(before, Files.readAllBytes(this.world.resolve("region/r.0.0.mca")));
        assertTrue(readIds(read(this.world.resolve("level.dat"))).containsKey("\u0001old:mud"));
        assertNull(this.convert(converted));
    }

    @Test
    public void namesThatTheModHasTakenOutAreConverted() throws IOException {
        Compound level = read(this.world.resolve("level.dat"));
        Nbt.List ids = new Nbt.List(10);
        ids.append(id("\u0001new:stairs", 300));
        ids.append(id("\u0002new:stairs", 300));
        level.getCompound("FML")
            .put("ItemData", ids);
        level.getCompound("FML")
            .put("BlockedItemIds", new int[] { STAIRS, 202 });
        write(this.world.resolve("level.dat"), level);
        Compound pending = new Compound();
        Compound names = new Compound();
        names.put("oak_stairs", STAIRS);
        pending.put("Blocks", names);
        pending.put("Items", names);
        pending.put("Materials", new Compound());
        Compound root = new Compound();
        root.put("data", pending);
        Files.createDirectories(this.world.resolve("data"));
        write(this.world.resolve("data/new_ids.dat"), root);

        Path converted = this.convert(this.world);
        level = read(converted.resolve("level.dat"));
        assertArrayEquals(
            new int[] { 202 },
            (int[]) level.getCompound("FML")
                .get("BlockedItemIds"));
        assertEquals(
            300,
            ((Compound) read(converted.resolve("playerdata/player.dat")).getList("Inventory")
                .get(0)).getCompound("tag")
                    .getCompound("Anything")
                    .getInt("id"));
        assertTrue(
            read(converted.resolve("data/new_ids.dat")).getCompound("data")
                .getCompound("Blocks")
                .isEmpty());
        assertNull(this.convert(converted));
    }

    @Test
    public void theTableOfTheModCanBeRead() throws IOException {
        Table table = Table.load();
        assertEquals("retromcrenewed", table.mod);
        assertFalse(table.mods.isEmpty());
        assertNotNull(table.blocks.get("oak_shelf"));
        assertEquals("Color", table.blocks.get("oak_shelf").key);
    }
}
