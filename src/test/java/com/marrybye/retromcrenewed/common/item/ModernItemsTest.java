package com.marrybye.retromcrenewed.common.item;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

/** The compiler does not find a wrong name, so this test does. */
public class ModernItemsTest {

    private static final Pattern NAME = Pattern.compile("ModernItems\\.(get\\w+|is)\\((?:[^()\"]*, )?\"(\\w+)\"");

    @Test
    public void namesExist() throws IOException {
        Set<String> known = new HashSet<>(
            Files.readAllLines(Paths.get("src/migrator/resources/migration.txt"), StandardCharsets.UTF_8));
        List<Path> files;
        try (Stream<Path> walked = Files.walk(Paths.get("src/main/java"))) {
            files = walked.filter(
                file -> file.toString()
                    .endsWith(".java"))
                .collect(Collectors.toList());
        }
        TreeSet<String> missing = new TreeSet<>();
        int found = 0;
        for (Path file : files) {
            Matcher matcher = NAME.matcher(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            for (; matcher.find(); found++) {
                String kind = matcher.group(1)
                    .equals("getBlock") ? "b" : "i";
                if (!known.contains("known\t" + kind + "retromcrenewed:" + matcher.group(2)))
                    missing.add(file.getFileName() + " " + matcher.group(2));
            }
        }
        assertTrue(found > 0);
        assertEquals(Collections.emptySet(), missing);
    }
}
