package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Calculates aspects from recipes as Thaumcraft does: three quarters of what went in, shared by everything that comes
 * out, and the cheapest recipe counts. Two things differ. A result that would get nothing because of the rounding keeps
 * one point of the aspect it has most of, and recipes that lead back to themselves do not leave empty results behind.
 *
 * @param <K> what an item is known by
 */
public final class AspectRules<K> {

    private static final float KEPT = 0.75F;
    /** Thaumcraft limits every aspect of a calculated item to this. */
    private static final int LIMIT = 64;

    private final Function<K, Map<String, Integer>> known;
    private final Map<K, List<Way<K>>> ways = new LinkedHashMap<>();
    private final Map<K, List<K>> twins = new LinkedHashMap<>();
    private final Map<K, Map<String, Integer>> values = new HashMap<>();

    /** @param known the aspects that are certain, empty for things without any, null for those to be calculated */
    public AspectRules(Function<K, Map<String, Integer>> known) {
        this.known = known;
    }

    /**
     * @param inputs   for every ingredient the items that fit
     * @param returned what stays in the grid, like buckets
     * @param added    what the work itself adds, like the fire of a furnace
     */
    public void addWay(K result, int count, List<List<K>> inputs, List<K> returned, Map<String, Integer> added) {
        if (inputs.isEmpty() || count < 1) return;
        this.ways.computeIfAbsent(result, key -> new ArrayList<>())
            .add(new Way<>(count, inputs, returned, added));
    }

    /** The result is worth as much as the original if no recipe says more about it: old copper, dyed boxes. */
    public void addTwin(K result, K original) {
        if (!result.equals(original)) this.twins.computeIfAbsent(result, key -> new ArrayList<>())
            .add(original);
    }

    /** The aspects of everything that could be calculated. */
    public Map<K, Map<String, Integer>> solve() {
        while (step(false) || copyTwins() || step(true)) {}
        return Collections.unmodifiableMap(this.values);
    }

    private boolean step(boolean incomplete) {
        Map<K, Map<String, Integer>> found = new HashMap<>();
        this.ways.forEach((result, list) -> {
            if (get(result) != null) return;
            Map<String, Integer> best = null;
            for (Way<K> way : list) {
                Map<String, Integer> aspects = calculate(way, incomplete);
                if (aspects != null && !aspects.isEmpty() && (best == null || size(aspects) < size(best)))
                    best = aspects;
            }
            if (best != null) found.put(result, best);
        });
        this.values.putAll(found);
        return !found.isEmpty();
    }

    private boolean copyTwins() {
        Map<K, Map<String, Integer>> found = new HashMap<>();
        this.twins.forEach((result, originals) -> {
            if (get(result) != null) return;
            for (K original : originals) {
                Map<String, Integer> aspects = get(original);
                if (aspects != null && !aspects.isEmpty()) found.putIfAbsent(result, aspects);
            }
        });
        this.values.putAll(found);
        return !found.isEmpty();
    }

    private Map<String, Integer> get(K key) {
        Map<String, Integer> value = this.values.get(key);
        return value != null ? value : this.known.apply(key);
    }

    private Map<String, Integer> calculate(Way<K> way, boolean incomplete) {
        Map<String, Integer> sum = new LinkedHashMap<>();
        for (List<K> choice : way.inputs) {
            Map<String, Integer> cheapest = null;
            for (K input : choice) {
                Map<String, Integer> aspects = get(input);
                if (aspects != null && (cheapest == null || size(aspects) < size(cheapest))) cheapest = aspects;
            }
            if (cheapest != null) cheapest.forEach((aspect, amount) -> sum.merge(aspect, amount, Integer::sum));
            else if (!incomplete) return null;
        }
        for (K left : way.returned) {
            Map<String, Integer> aspects = get(left);
            if (aspects != null) aspects.forEach((aspect, amount) -> sum.merge(aspect, -amount, Integer::sum));
        }
        Map<String, Integer> out = new LinkedHashMap<>();
        String main = null;
        for (Map.Entry<String, Integer> entry : sum.entrySet()) {
            if (entry.getValue() <= 0) continue;
            if (main == null || entry.getValue() > sum.get(main)) main = entry.getKey();
            int amount = Math.min(LIMIT, (int) (entry.getValue() * KEPT / way.count));
            if (amount > 0) out.put(entry.getKey(), amount);
        }
        if (main == null) return null;
        if (out.isEmpty()) out.put(main, 1);
        way.added.forEach((aspect, amount) -> out.merge(aspect, amount, Integer::sum));
        return out;
    }

    private static int size(Map<String, Integer> aspects) {
        int size = 0;
        for (int amount : aspects.values()) size += amount;
        return size;
    }

    private static final class Way<K> {

        private final int count;
        private final List<List<K>> inputs;
        private final List<K> returned;
        private final Map<String, Integer> added;

        private Way(int count, List<List<K>> inputs, List<K> returned, Map<String, Integer> added) {
            this.count = count;
            this.inputs = inputs;
            this.returned = returned;
            this.added = added;
        }
    }
}
