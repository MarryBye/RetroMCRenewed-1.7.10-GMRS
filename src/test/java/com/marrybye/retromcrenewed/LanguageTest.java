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
    public void optionsOfEmiAreExplained() throws IOException {
        String source = new String(
            Files.readAllBytes(MODULES.resolve("emi/client/config/EmiConfig.java")),
            StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("@ConfigValue\\(\"([^\"]+)\"\\)")
            .matcher(source);
        Set<String> used = new TreeSet<>();
        while (matcher.find()) used.add(
            "config.emi.tooltip." + matcher.group(1)
                .replace('-', '_')
                .replaceAll("ui\\.(left|right|top|bottom)_", "ui."));
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) {
            Set<String> missing = new TreeSet<>(used);
            missing.removeAll(keys(language));
            assertEquals(language, Collections.emptySet(), missing);
        }
    }

    @Test
    public void optionsHaveAScreen() throws IOException {
        String source = readSources();
        Matcher matcher = Pattern.compile("new OptionFile\\(\\s*\"\\w+\",\\s*(\\w+)\\.class")
            .matcher(source);
        Set<String> missing = new TreeSet<>();
        while (matcher.find()) {
            String config = matcher.group(1);
            if (!Pattern.compile("new OptionScreen\\(\\s*" + config + "\\.FILE")
                .matcher(source)
                .find()) missing.add(config);
        }
        assertEquals(Collections.emptySet(), missing);
    }

    private static String readSources() throws IOException {
        StringBuilder source = new StringBuilder();
        try (Stream<Path> stream = Files.walk(MODULES)) {
            for (Path file : stream.filter(Files::isRegularFile)
                .collect(Collectors.toList())) {
                source.append(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            }
        }
        return source.toString();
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
            String module = "config.retromcrenewed." + MODULES.relativize(file)
                .getName(0);
            used.add(module + ".title");
            Set<String> groups = new TreeSet<>();
            for (String option : text.split("@Option\\(")) {
                Matcher matcher = CATEGORY.matcher(option);
                if (option.contains("public static") && option.contains("comment =")) {
                    groups.add(matcher.find() ? matcher.group(1) : "general");
                }
            }
            // A module with one group shows its options without it.
            if (groups.size() > 1) for (String group : groups) used.add(module + ".category." + group);
        }
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) {
            Set<String> missing = new TreeSet<>(used);
            missing.removeAll(keys(language));
            assertEquals(language, Collections.emptySet(), missing);
        }
    }
}
