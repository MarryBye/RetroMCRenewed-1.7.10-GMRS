package com.marrybye.retromcrenewed;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

/** Texts of commands are written without the prefix of the mod, so a forgotten one is easily missed. */
public class LanguageTest {

    private static final Path LANGUAGES = Paths.get("src/main/resources/assets/retromcrenewed/lang");
    private static final Path COMMANDS = Paths.get("src/main/java/com/marrybye/retromcrenewed/modules/commands");
    private static final Path API = Paths.get("src/main/java/com/marrybye/retromcrenewed/api/chat");
    private static final Path MODULES = Paths.get("src/main/java/com/marrybye/retromcrenewed/modules");
    private static final Pattern CATEGORY = Pattern.compile("category = \"(\\w+)\"");
    private static final Pattern KEY = Pattern
        .compile("(?:tr|message|simple|dynamic\\w*|I18n\\.format)\\(\\s*\"((?:[a-zA-Z_]+\\.)+[a-zA-Z_0-9]+)\"\\s*[,)]");

    private static Set<String> keys(String language) throws IOException {
        return Files.readAllLines(LANGUAGES.resolve(language + ".lang"), StandardCharsets.UTF_8)
            .stream()
            .filter(line -> line.contains("="))
            .map(line -> line.substring(0, line.indexOf('=')))
            .collect(Collectors.toSet());
    }

    @Test
    public void commandsHaveTextsInAllLanguages() throws IOException {
        List<Path> files = new ArrayList<>();
        for (Path folder : new Path[] { COMMANDS, API }) try (Stream<Path> stream = Files.walk(folder)) {
            stream.filter(Files::isRegularFile)
                .forEach(files::add);
        }
        Set<String> used = new TreeSet<>();
        for (Path file : files) {
            Matcher matcher = KEY.matcher(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            while (matcher.find()) {
                String key = matcher.group(1);
                used.add(key.startsWith("retromcrenewed.") ? key : "retromcrenewed." + key);
            }
        }
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) {
            Set<String> missing = new TreeSet<>(used);
            missing.removeAll(keys(language));
            assertEquals(language, Collections.emptySet(), missing);
        }
    }

    @Test
    public void optionGroupsHaveNames() throws IOException {
        List<Path> files;
        try (Stream<Path> stream = Files.walk(MODULES)) {
            files = stream.filter(Files::isRegularFile)
                .collect(Collectors.toList());
        }
        Set<String> used = new TreeSet<>();
        for (Path file : files) {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (!text.contains("@Option(")) continue;
            Matcher matcher = CATEGORY.matcher(text);
            while (matcher.find()) used.add(
                "config.retromcrenewed." + MODULES.relativize(file)
                    .getName(0) + ".category." + matcher.group(1));
        }
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) {
            Set<String> missing = new TreeSet<>(used);
            missing.removeAll(keys(language));
            assertEquals(language, Collections.emptySet(), missing);
        }
    }
}
