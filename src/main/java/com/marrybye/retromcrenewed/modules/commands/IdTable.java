package com.marrybye.retromcrenewed.modules.commands;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Things that 1.7.10 has no modern names for, with the names of 26.4. The old names are understood as well. */
public final class IdTable<T> {

    private final Map<String, T> values = new LinkedHashMap<>();
    private final Map<T, String> ids = new HashMap<>();
    private final Map<String, T> names = new HashMap<>();

    public void add(String id, T value, String... oldNames) {
        String free = id;
        for (int i = 2; this.values.containsKey(free); i++) free = id + "_" + i;
        this.values.put(free, value);
        this.ids.put(value, free);
        this.names.putIfAbsent(free.toLowerCase(Locale.ROOT), value);
        for (String name : oldNames) this.names.putIfAbsent(name.toLowerCase(Locale.ROOT), value);
    }

    /** Understood as written and, for mods, with a colon. */
    public void addOldName(String name, T value) {
        String id = name.toLowerCase(Locale.ROOT);
        this.names.putIfAbsent(id, value);
        this.names.putIfAbsent(id.replaceFirst("\\.", ":"), value);
    }

    public T get(String id) {
        String name = id.toLowerCase(Locale.ROOT);
        T value = this.names.get(name);
        return value != null ? value : this.names.get(Ids.withNamespace(name));
    }

    public String id(T value) {
        return this.ids.get(value);
    }

    public Set<String> ids() {
        return Collections.unmodifiableSet(this.values.keySet());
    }

    public Collection<T> values() {
        return Collections.unmodifiableCollection(this.values.values());
    }

    /** "MushroomIslandShore" and "Extreme Hills+ M" become names like those of 26.4. */
    public static String snakeCase(String name) {
        return name.replace("+", " Plus")
            .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
            .replaceAll("[^A-Za-z0-9:]+", "_")
            .replaceAll("^_|_$", "")
            .toLowerCase(Locale.ROOT);
    }
}
