package com.marrybye.retromcrenewed.modules.emisupport.client;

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
import com.marrybye.retromcrenewed.modules.emisupport.client.info.ModFiles;

public class WayFilesTest {

    private static final Path ASSETS = Paths.get("src/main/resources/assets/retromcrenewed");

    /** A recipe needs something on both sides of the plus; everything else needs a text. */
    @Test
    public void ourFilesAreComplete() throws IOException {
        String texts = read(ASSETS.resolve("lang/en_US.lang"));
        List<Path> files;
        try (Stream<Path> found = Files.list(ASSETS.resolve("ways"))) {
            files = found.collect(Collectors.toList());
        }
        assertTrue(files.size() > 0);
        for (Path file : files) {
            String mod = file.getFileName()
                .toString()
                .replace(".json", "");
            JsonObject all = new JsonParser().parse(read(file))
                .getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : all.entrySet()) {
                String id = mod + "." + entry.getKey();
                JsonObject way = entry.getValue()
                    .getAsJsonObject();
                int used = ModFiles.toTexts(way.get("in"))
                    .size();
                int needed = ModFiles.toTexts(way.get("with"))
                    .size();
                assertTrue(
                    id,
                    !ModFiles.toTexts(way.get("out"))
                        .isEmpty());
                boolean isRecipe = used + needed > 1;
                if (!isRecipe) assertTrue(id, way.has("text") || texts.contains("\nway." + id + "="));
            }
        }
    }

    @Test
    public void marksOfOtherBooksDisappear() {
        assertEquals("A\nB c", WaySupport.clean("A{r|| B §ac"));
        assertEquals("A\nB", WaySupport.clean("A<BR> B"));
        assertEquals("1 < 2", WaySupport.clean("1 < 2"));
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }
}
