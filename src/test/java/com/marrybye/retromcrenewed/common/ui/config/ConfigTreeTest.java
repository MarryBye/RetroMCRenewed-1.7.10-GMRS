package com.marrybye.retromcrenewed.common.ui.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;

public class ConfigTreeTest {

    private final Set<String> changed = new HashSet<>();
    private final Set<String> saved = new HashSet<>();

    private MbConfigScreenBuilder module(String name, String... categories) {
        MbConfigScreenBuilder module = new MbConfigScreenBuilder(name, name);
        for (String id : categories) {
            MbConfigCategory category = module.category(id, id);
            String option = name + "." + id;
            module.bool(
                category,
                option,
                "",
                () -> this.changed.contains(option),
                on -> { if (on) this.changed.add(option); },
                false);
        }
        return module.onSave(() -> this.saved.add(name));
    }

    private static List<String> options(MbConfigCategory category) {
        return category.allEntries()
            .map(MbConfigEntry::labelKey)
            .collect(Collectors.toList());
    }

    private MbConfigScreenBuilder screen() {
        MbConfigScreenBuilder screen = new MbConfigScreenBuilder("", "title");
        screen.include(OptionGroup.WORLD, module("ocean", "mobs", "water", "ids"), null);
        screen.include(OptionGroup.GENERAL, module("tweaks", "general"), null);
        screen.include(OptionGroup.WORLD, module("pale", "general", "ids"), null);
        return screen;
    }

    @Test
    public void everyLevelHasEverythingBelowIt() {
        List<MbConfigCategory> groups = screen().categories();
        assertEquals(
            Arrays.asList("group.general", "group.world", "group.ids"),
            groups.stream()
                .map(MbConfigCategory::id)
                .collect(Collectors.toList()));
        MbConfigCategory world = groups.get(1);
        assertEquals(Arrays.asList("ocean.mobs", "ocean.water", "pale.general"), options(world));
        MbConfigCategory ocean = world.children()
            .get(0);
        assertEquals(Arrays.asList("ocean.mobs", "ocean.water"), options(ocean));
        assertEquals(
            Arrays.asList("ocean.mobs"),
            options(
                ocean.children()
                    .get(0)));
        assertTrue(
            "the only category of a module is left out",
            world.children()
                .get(1)
                .children()
                .isEmpty());
        assertEquals(Arrays.asList("ocean.ids", "pale.ids"), options(groups.get(2)));
    }

    @Test
    public void groupWithOneModuleShowsItsCategories() {
        MbConfigScreenBuilder screen = screen();
        screen.skipSingleModules();
        MbConfigCategory general = screen.categories()
            .get(0);
        assertTrue(
            general.children()
                .isEmpty());
        assertEquals(Arrays.asList("tweaks.general"), options(general));
    }

    @Test
    public void onlyChangedModulesAreSaved() {
        MbConfigScreenBuilder screen = screen();
        screen.categories()
            .get(2)
            .allEntries()
            .filter(
                entry -> entry.labelKey()
                    .equals("ocean.ids"))
            .forEach(MbConfigEntry::toggle);
        assertEquals(1, screen.changedCount());
        screen.apply();
        assertEquals(new HashSet<>(Arrays.asList("ocean.ids")), this.changed);
        assertEquals(new HashSet<>(Arrays.asList("ocean")), this.saved);
        assertEquals(0, screen.changedCount());
    }
}
