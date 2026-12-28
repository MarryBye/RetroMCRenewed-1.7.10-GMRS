package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.List;

/** Chests of structures and other sources of random things. Those of {@code ChestGenHooks} are known without it. */
public final class LootSources {

    private static final List<LootSource> SOURCES = new ArrayList<>();

    private LootSources() {}

    public static void add(LootSource source) {
        SOURCES.add(source);
    }

    public static List<LootSource> getAll() {
        return new ArrayList<>(SOURCES);
    }
}
