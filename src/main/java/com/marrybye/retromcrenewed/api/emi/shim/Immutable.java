package com.marrybye.retromcrenewed.api.emi.shim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** {@code List.of} and the like, which Java 8 does not have. */
public final class Immutable {

    private Immutable() {}

    @SafeVarargs
    public static <E> List<E> listOf(E... elements) {
        return Collections.unmodifiableList(new ArrayList<>(Arrays.asList(elements)));
    }

    @SafeVarargs
    public static <E> Set<E> setOf(E... elements) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(elements)));
    }

    public static <E> Set<E> setCopyOf(Collection<E> elements) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(elements));
    }

    /** Keys and values in turns. */
    @SuppressWarnings("unchecked")
    @SafeVarargs
    public static <K extends T, V extends T, T> Map<K, V> mapOf(T... entries) {
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) map.put((K) entries[i], (V) entries[i + 1]);
        return Collections.unmodifiableMap(map);
    }
}
