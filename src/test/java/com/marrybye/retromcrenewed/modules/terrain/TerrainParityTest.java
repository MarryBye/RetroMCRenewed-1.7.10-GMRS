package com.marrybye.retromcrenewed.modules.terrain;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.terrain.density.NoiseSource;
import com.marrybye.retromcrenewed.modules.terrain.shape.ChunkTerrain;
import com.marrybye.retromcrenewed.modules.terrain.shape.Climate;
import com.marrybye.retromcrenewed.modules.terrain.shape.TerrainFunctions;
import com.marrybye.retromcrenewed.modules.terrain.shape.WorldShape;

/** Compares whole columns with the ones Minecraft 1.21.1 generates with Tectonic 2.4.3. */
public class TerrainParityTest {

    @Test
    public void columnsMatchTheOriginal() throws Exception {
        Map<Long, TerrainFunctions> worlds = new HashMap<>();
        int columns = 0;
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(getClass().getResourceAsStream("/columns-1.21.1.txt"), StandardCharsets.UTF_8))) {
            for (String line = in.readLine(); line != null; line = in.readLine()) {
                if (line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(" ");
                TerrainFunctions functions = worlds.computeIfAbsent(
                    Long.parseLong(parts[0]),
                    seed -> new TerrainFunctions(
                        new NoiseSource(seed),
                        new TerrainFunctions.TectonicOptions(),
                        false,
                        null));
                int x = Integer.parseInt(parts[1]);
                int z = Integer.parseInt(parts[2]);
                assertEquals(x + " " + z, parts[3], column(functions, x, z));
                checkClimate(functions, x, z, parts);
                columns++;
            }
        }
        assertEquals(160, columns);
    }

    private static String column(TerrainFunctions functions, int x, int z) {
        byte[] chunk = new ChunkTerrain(functions, WorldShape.MODERN).generate(x >> 4, z >> 4);
        int height = WorldShape.MODERN.height;
        int start = ((x & 15) * 16 + (z & 15)) * height;
        StringBuilder result = new StringBuilder();
        int length = 0;
        for (int y = 0; y < height; y++) {
            length++;
            if (y == height - 1 || chunk[start + y] != chunk[start + y + 1]) {
                result.append("aswl".charAt(chunk[start + y]))
                    .append(length);
                length = 0;
            }
        }
        return result.toString();
    }

    private static void checkClimate(TerrainFunctions functions, int x, int z, String[] parts) {
        Climate climate = new Climate();
        functions.sampleClimate(functions.createPoint(x >> 2, z >> 2, 1), x >> 2 << 2, z >> 2 << 2, climate);
        double[] values = { climate.temperature, climate.humidity, climate.continents, climate.erosion,
            climate.ridges };
        for (int i = 0; i < values.length; i++) {
            // The game stores climate in steps of 1/10000.
            assertEquals(Double.parseDouble(parts[4 + i]), values[i] * 10000.0, 1.01);
        }
    }
}
