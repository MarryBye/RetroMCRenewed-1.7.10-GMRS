package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class MultiblockFilesTest {

    private static final Path ASSETS = Paths.get("src/main/resources/assets/retromcrenewed");

    @Test
    public void readsNames() {
        assertEquals("IC2:blockGenerator", MultiblockFiles.getName("IC2:blockGenerator@5"));
        assertEquals(5, MultiblockFiles.getNumber("IC2:blockGenerator@5"));
        assertEquals("IC2:blockReactorChamber", MultiblockFiles.getName("IC2:blockReactorChamber"));
        assertEquals(0, MultiblockFiles.getNumber("IC2:blockReactorChamber"));
    }

    /** Every letter means something, all layers have the same size, and the name exists in every language. */
    @Test
    public void ourFilesAreComplete() throws IOException {
        List<Path> files;
        try (Stream<Path> found = Files.list(ASSETS.resolve("multiblocks"))) {
            files = found.collect(Collectors.toList());
        }
        assertTrue(files.size() > 0);
        for (Path file : files) {
            String mod = file.getFileName()
                .toString()
                .replace(".json", "");
            JsonObject all = new JsonParser().parse(read(file))
                .getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : all.entrySet()) check(
                mod + "." + entry.getKey(),
                entry.getValue()
                    .getAsJsonObject());
        }
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    private static void check(String id, JsonObject structure) throws IOException {
        assertTrue(id, structure.has("icon"));
        JsonObject blocks = structure.getAsJsonObject("blocks");
        String size = null;
        for (JsonElement layer : structure.getAsJsonArray("layers")) {
            int rows = layer.getAsJsonArray()
                .size();
            for (JsonElement row : layer.getAsJsonArray()) {
                String letters = row.getAsString();
                if (size == null) size = rows + "x" + letters.length();
                assertEquals(id, size, rows + "x" + letters.length());
                for (char letter : letters.toCharArray())
                    assertTrue(id + ": " + letter, letter == ' ' || blocks.has(String.valueOf(letter)));
            }
        }
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) assertTrue(
            id + " in " + language,
            read(ASSETS.resolve("lang/" + language + ".lang")).contains("multiblock." + id + "="));
    }
}
