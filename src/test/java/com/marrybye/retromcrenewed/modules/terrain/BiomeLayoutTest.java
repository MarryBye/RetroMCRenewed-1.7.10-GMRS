package com.marrybye.retromcrenewed.modules.terrain;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;
import com.marrybye.retromcrenewed.modules.terrain.biome.BiomeTable;
import com.marrybye.retromcrenewed.modules.terrain.biome.ClimateBiomeLayer;
import com.marrybye.retromcrenewed.modules.terrain.biome.RegionBiomeLayer;
import com.marrybye.retromcrenewed.modules.terrain.continents.ContinentLayout;
import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;
import com.marrybye.retromcrenewed.modules.terrain.world.WorldOptions;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

/** Measures the biomes of worlds with fixed seeds. Maps and numbers are written to build/biome-maps. */
public class BiomeLayoutTest {

    private static List<BiomeMap> maps;

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @BeforeClass
    public static void draw() throws IOException {
        TestBiomes.init();
        maps = LongStream.rangeClosed(1, 6)
            .parallel()
            .mapToObj(seed -> new BiomeMap(layer(seed, true), 6144, false))
            .collect(Collectors.toList());
        File folder = new File("build/biome-maps");
        for (int i = 0; i < maps.size(); i++) maps.get(i)
            .write(new File(folder, "regions-" + (i + 1) + ".png"));
        String report = BiomeMap.describe(maps, TestBiomes::isSea, TestBiomes::isNarrow);
        Files.write(new File(folder, "regions.txt").toPath(), report.getBytes(StandardCharsets.UTF_8));
    }

    private static GenLayer layer(long seed, boolean regions) {
        NoiseSource noises = new NoiseSource(seed);
        ContinentLayout.Options options = new ContinentLayout.Options();
        options.roughCoasts = regions;
        TerrainFunctions functions = new TerrainFunctions(
            noises,
            new TerrainFunctions.TectonicOptions(),
            false,
            new ContinentLayout(noises, options, false));
        DoubleNoise border = noises.create("tectoniccontinents:biome_border", -5, 1.0, 1.0);
        List<String> none = Collections.emptyList();
        return regions ? new RegionBiomeLayer(functions, BiomeTable.ofRegions(none, none), border, false, seed)
            : new ClimateBiomeLayer(functions, BiomeTable.ofColumns(none, none), border, false, seed);
    }

    @Test
    public void sizesAreSimilar() {
        List<Integer> sizes = new ArrayList<>();
        long land = 0;
        long scraps = 0;
        for (BiomeMap map : maps) {
            for (int[] patch : map.without(TestBiomes::isNarrow)
                .patches(TestBiomes::isSea)) {
                if (TestBiomes.isSea(patch[0])) continue;
                sizes.add(patch[1]);
                land += patch[1];
                if (patch[1] < 144 && patch[2] == 0 && patch[3] == 1) scraps++;
            }
        }
        Collections.sort(sizes);
        double point = BiomeMap.STEP * BiomeMap.STEP / 1.0E6;
        double quarter = sizeAround(sizes, land * 0.25) * point;
        double half = sizeAround(sizes, land * 0.5) * point;
        double most = sizeAround(sizes, land * 0.95) * point;
        assertTrue("quarter " + quarter, quarter > 0.12);
        assertEquals(0.3, half, 0.08);
        assertTrue("most " + most, most < 1.1);
        assertTrue("largest", sizes.get(sizes.size() - 1) * point < 2.5);
        // The layout of older worlds has 21 of them.
        assertTrue("scraps " + scraps / (land * point), scraps / (land * point) < 5.0);
    }

    private static int sizeAround(List<Integer> sizes, double limit) {
        long sum = 0;
        for (int size : sizes) if ((sum += size) >= limit) return size;
        return 0;
    }

    @Test
    public void climatesDoNotClash() {
        for (BiomeMap map : maps) {
            double share = map.without(TestBiomes::isNarrow)
                .harshBorders(TestBiomes::isSea);
            assertTrue("harsh " + share, share < 0.03);
        }
    }

    /** Looks at single points of a large area in several worlds. */
    @Test
    public void everyBiomeHasItsShare() {
        List<int[]> samples = LongStream.rangeClosed(11, 18)
            .parallel()
            .mapToObj(seed -> {
                GenLayer layer = layer(seed, true);
                int[] counts = new int[256];
                for (int x = -80; x < 80; x++)
                    for (int z = -80; z < 80; z++) counts[layer.getInts(x * 48, z * 48, 1, 1)[0]]++;
                return counts;
            })
            .collect(Collectors.toList());
        int[] counts = new int[256];
        for (int[] sample : samples) Arrays.setAll(counts, i -> counts[i] + sample[i]);
        int land = 0;
        for (int id = 0; id < 256; id++) if (!TestBiomes.isSea(id)) land += counts[id];

        StringBuilder missing = new StringBuilder();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null || isElsewhere(biome)) continue;
            double share = 100.0 * counts[biome.biomeID] / land;
            boolean rare = biome.biomeID >= 128;
            if (share < (rare ? 0.02 : 0.2)) missing.append(String.format(" %s %.3f%%", biome.biomeName, share));
            assertTrue(biome.biomeName + " " + share, TestBiomes.isSea(biome.biomeID) || share < 13.0);
        }
        assertEquals("", missing.toString());
        for (BiomeGenBase ours : new BiomeGenBase[] { NatureBiomes.cherryGrove, NatureBiomes.dappledForest,
            NatureBiomes.bambooJungle, WetlandBiomes.mangroveSwamp, PaleBiomes.paleGarden, BiomeGenBase.desert,
            BiomeGenBase.icePlains, BiomeGenBase.mesa }) {
            double share = 100.0 * counts[ours.biomeID] / land;
            assertTrue(ours.biomeName + " " + share, share > 0.4);
        }
    }

    /** Biomes that the overworld of 1.7.10 does not have either. */
    private static boolean isElsewhere(BiomeGenBase biome) {
        return biome == BiomeGenBase.hell || biome == BiomeGenBase.sky
            || biome == BiomeGenBase.extremeHillsEdge
            || biome == BiomeGenBase.mushroomIslandShore;
    }

    @Test
    public void chunksDoNotDependOnOrder() {
        int[] whole = layer(5L, true).getInts(-40, 200, 40, 40)
            .clone();
        GenLayer other = layer(5L, true);
        other.getInts(3000, -900, 16, 16);
        int[] part = other.getInts(-20, 220, 10, 10);
        for (int z = 0; z < 10; z++) assertArrayEquals(
            Arrays.copyOfRange(whole, 20 + (20 + z) * 40, 30 + (20 + z) * 40),
            Arrays.copyOfRange(part, z * 10, z * 10 + 10));
    }

    /** Chunks beside the explored ones have to fit to them. */
    @Test
    public void olderWorldsKeepTheirLayout() throws IOException {
        TreeSet<Integer> found = new TreeSet<>();
        int[] biomes = layer(3L, false).getInts(-512, -512, 1024, 1024);
        int hash = 1;
        for (int i = 0; i < 1024 * 1024; i++) {
            hash = 31 * hash + biomes[i];
            found.add(biomes[i]);
        }
        assertEquals(OLD_LAYOUT, hash);
        assertTrue(found.size() > 10);

        File old = folder.newFolder();
        Files.write(
            new File(old, "tectoniccontinents.properties").toPath(),
            "continents.min_distance=500.0".getBytes(StandardCharsets.ISO_8859_1));
        WorldOptions options = WorldOptions.forWorld(old, false);
        assertFalse(options.hasBiomeRegions());
        assertFalse(options.continents.roughCoasts);
        assertEquals(500.0, options.continents.minDistance, 0.0);
    }

    @Test
    public void newWorldsRememberTheirLayout() throws IOException {
        File world = folder.newFolder();
        assertTrue(
            WorldOptions.forWorld(world, false)
                .hasBiomeRegions());
        assertTrue(
            WorldOptions.forWorld(world, false)
                .hasBiomeRegions());
    }

    private static final int OLD_LAYOUT = -1116023361;
}
