package com.marrybye.retromcrenewed.core.mixin;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

/** A mixin that is missing in the lists is silently not applied, and one that does not exist crashes the game. */
public class MixinListsTest {

    private static final Path MIXINS = Paths.get("src/main/java/com/marrybye/retromcrenewed/mixins");

    @Test
    public void earlyMixinsAreListed() throws IOException {
        check("early", EarlyMixins.all());
    }

    @Test
    public void lateMixinsAreListed() throws IOException {
        check("late", LateMixins.all());
    }

    private static void check(String phase, List<String> listed) throws IOException {
        Path root = MIXINS.resolve(phase);
        TreeSet<String> existing;
        try (Stream<Path> files = Files.walk(root)) {
            existing = files.filter(MixinListsTest::isMixin)
                .map(
                    file -> root.relativize(file)
                        .toString()
                        .replaceAll("\\.java$", "")
                        .replaceAll("[/\\\\]", "."))
                .collect(Collectors.toCollection(TreeSet::new));
        }
        assertEquals(existing, new TreeSet<>(listed));
        assertEquals("a mixin is listed twice", listed.size(), new TreeSet<>(listed).size());
    }

    private static boolean isMixin(Path file) {
        try {
            return file.toString()
                .endsWith(".java") && new String(Files.readAllBytes(file), "UTF-8").contains("\n@Mixin");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
