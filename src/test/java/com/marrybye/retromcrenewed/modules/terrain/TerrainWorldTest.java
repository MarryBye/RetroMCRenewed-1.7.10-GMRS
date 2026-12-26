package com.marrybye.retromcrenewed.modules.terrain;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.terrain.continents.ContinentLayout;
import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.shape.ChunkTerrain;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;
import com.marrybye.retromcrenewed.modules.terrain.shape.WorldShape;

public class TerrainWorldTest {

    private static final int HEIGHT = 256;

    @Test
    public void originIsAlwaysLand() {
        double[] sizes = { 0.25, 1.0, 4.0 };
        for (int seed = 0; seed < 100; seed++) {
            for (double size : sizes) {
                for (double spawnSize : sizes) {
                    for (double distance : new double[] { 200.0, 400.0, 10000.0 }) {
                        ContinentLayout.Options options = new ContinentLayout.Options();
                        options.continentScale = size;
                        options.spawnIslandSize = spawnSize;
                        options.minDistance = distance;
                        ContinentLayout layout = new ContinentLayout(
                            new NoiseSource(seed * 7919L),
                            options,
                            seed % 2 == 0);
                        assertTrue(layout.sample(0, 0) > ContinentLayout.COAST);
                    }
                }
            }
        }
    }

    @Test
    public void islandAmountChangesLand() {
        ContinentLayout.Options options = new ContinentLayout.Options();
        double normal = landShare(options);
        assertEquals(0.5, normal, 0.07);
        options.islandAmount = 2.0;
        assertTrue(landShare(options) > normal);
        options.islandAmount = 0.25;
        assertTrue(landShare(options) < normal);
    }

    private static double landShare(ContinentLayout.Options options) {
        ContinentLayout layout = new ContinentLayout(new NoiseSource(1L), options, false);
        int land = 0;
        for (int x = -200; x < 200; x++) {
            for (int z = -200; z < 200; z++) {
                if (layout.sample(x * 256, z * 256) >= ContinentLayout.COAST) {
                    land++;
                }
            }
        }
        return land / 160000.0;
    }

    @Test
    public void continentsKeepTheirDistance() {
        checkDistances(400.0, 1500.0);
        checkDistances(1000.0, 1200.0);
    }

    /** Measures the sea between every whole continent of an area and the continent nearest to it. */
    private static void checkDistances(double min, double max) {
        ContinentLayout.Options options = new ContinentLayout.Options();
        options.minDistance = min;
        options.maxDistance = max;
        // Only continents matter here, so islands are switched off completely.
        options.islandAmount = -10.0;
        int step = 50;
        int size = 320;
        int checked = 0;
        for (long seed = 1L; seed <= 3L; seed++) {
            ContinentLayout layout = new ContinentLayout(new NoiseSource(seed), options, false);
            boolean[][] land = new boolean[size][size];
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    land[x][z] = layout.sample((x - size / 2) * step, (z - size / 2) * step) >= ContinentLayout.COAST;
                }
            }
            List<List<int[]>> coasts = coasts(land);
            for (List<int[]> coast : coasts) {
                // Continents near the border of the area may have their nearest neighbour outside of it.
                boolean central = true;
                for (int[] cell : coast) {
                    central &= Math.min(Math.min(cell[0], cell[1]), size - 1 - Math.max(cell[0], cell[1])) * step > max;
                }
                if (!central) {
                    continue;
                }
                double nearest = Double.MAX_VALUE;
                for (List<int[]> other : coasts) {
                    if (other != coast) {
                        for (int[] a : coast) {
                            for (int[] b : other) {
                                nearest = Math.min(nearest, Math.hypot(a[0] - b[0], a[1] - b[1]) * step);
                            }
                        }
                    }
                }
                String message = "seed " + seed
                    + ", "
                    + nearest
                    + " blocks at "
                    + coast.get(0)[0]
                    + " "
                    + coast.get(0)[1];
                assertTrue(message, nearest >= min && nearest <= max);
                checked++;
            }
        }
        assertTrue(checked + " continents", checked > 10);
    }

    /** Coast cells of every piece of land larger than half a square kilometre. */
    private static List<List<int[]>> coasts(boolean[][] land) {
        int size = land.length;
        boolean[][] visited = new boolean[size][size];
        List<List<int[]>> result = new ArrayList<>();
        for (int start = 0; start < size * size; start++) {
            if (!land[start / size][start % size] || visited[start / size][start % size]) {
                continue;
            }
            List<int[]> cells = new ArrayList<>();
            List<int[]> coast = new ArrayList<>();
            visited[start / size][start % size] = true;
            cells.add(new int[] { start / size, start % size });
            for (int i = 0; i < cells.size(); i++) {
                int[] cell = cells.get(i);
                boolean shore = false;
                for (int side = 0; side < 4; side++) {
                    int x = cell[0] + (side == 0 ? 1 : side == 1 ? -1 : 0);
                    int z = cell[1] + (side == 2 ? 1 : side == 3 ? -1 : 0);
                    if (x < 0 || z < 0 || x >= size || z >= size || !land[x][z]) {
                        shore = true;
                    } else if (!visited[x][z]) {
                        visited[x][z] = true;
                        cells.add(new int[] { x, z });
                    }
                }
                if (shore) {
                    coast.add(cell);
                }
            }
            if (cells.size() >= 200) {
                result.add(coast);
            }
        }
        return result;
    }

    @Test
    public void heightsStayInOrder() {
        TerrainFunctions.TectonicOptions options = new TerrainFunctions.TectonicOptions();
        for (double multiplier = 0.25; multiplier <= 2.0; multiplier += 0.25) {
            options.verticalMultiplier = multiplier;
            WorldShape shape = WorldShape.classic(options);
            for (int y = 1; y <= HEIGHT; y++) {
                assertTrue(shape.toOriginal(y) - shape.toOriginal(y - 1) >= 1.0 - 1e-9);
            }
            assertEquals(WorldShape.SEA_LEVEL, shape.toOriginal(WorldShape.SEA_LEVEL), 0.0);
        }
    }

    @Test
    public void chunksDoNotDependOnOrder() {
        ChunkTerrain first = world();
        ChunkTerrain second = world();
        byte[] expected = first.generate(12000 >> 4, -6784 >> 4);
        second.generate(0, 0);
        assertArrayEquals(expected, second.generate(12000 >> 4, -6784 >> 4));
    }

    @Test
    public void highestMountainsFitIntoTheWorld() {
        ChunkTerrain terrain = world();
        for (int chunk = 0; chunk < 64; chunk++) {
            byte[] blocks = terrain.generate((12000 >> 4) + chunk % 8, (-6784 >> 4) + chunk / 8);
            for (int column = 0; column < HEIGHT; column++) {
                assertEquals(ChunkTerrain.AIR, blocks[column * HEIGHT + HEIGHT - 1]);
            }
        }
    }

    /** Lava and the barriers of underground water used to cover this deep ocean with stone humps. */
    @Test
    public void deepOceanFloorIsSmooth() {
        ChunkTerrain terrain = world(3028212483457986638L);
        int steps = 0;
        int columns = 0;
        for (int chunk = 0; chunk < 64; chunk++) {
            byte[] blocks = terrain.generate((-1159 >> 4) + chunk % 8 - 4, (-53 >> 4) + chunk / 8 - 4);
            for (int x = 0; x < 16; x++) {
                int previous = -1;
                for (int z = 0; z < 16; z++) {
                    int column = (x * 16 + z) * HEIGHT;
                    int floor = WorldShape.SEA_LEVEL - 1;
                    while (blocks[column + floor] == ChunkTerrain.WATER) {
                        floor--;
                    }
                    assertTrue(floor > 4);
                    if (previous >= 0 && Math.abs(floor - previous) > 1) {
                        steps++;
                    }
                    previous = floor;
                    columns++;
                }
            }
        }
        assertTrue(steps + " steps", steps < columns / 100);
    }

    private static ChunkTerrain world() {
        return world(1L);
    }

    private static ChunkTerrain world(long seed) {
        NoiseSource noises = new NoiseSource(seed);
        TerrainFunctions.TectonicOptions options = new TerrainFunctions.TectonicOptions();
        ContinentLayout layout = new ContinentLayout(noises, new ContinentLayout.Options(), false);
        return new ChunkTerrain(new TerrainFunctions(noises, options, false, layout), WorldShape.classic(options));
    }
}
