package com.marrybye.retromcrenewed.core.mixin;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Mixins of one package that are loaded under the same condition. */
final class MixinSet {

    private final String directory;
    private final List<String> names;
    private boolean clientOnly;
    private final Set<String> required = new HashSet<>();
    private final Set<String> excluded = new HashSet<>();

    /** The names are separated by spaces. */
    MixinSet(String directory, String names) {
        this.directory = directory;
        this.names = Arrays.asList(names.split(" "));
    }

    MixinSet clientOnly() {
        this.clientOnly = true;
        return this;
    }

    /** Loaded only together with this core mod or mod. */
    MixinSet with(String mod) {
        this.required.add(mod);
        return this;
    }

    /** Not loaded together with any of these core mods or mods. */
    MixinSet without(String... mods) {
        this.excluded.addAll(Arrays.asList(mods));
        return this;
    }

    private boolean applies(boolean client, Set<String> loaded) {
        return (client || !this.clientOnly) && loaded.containsAll(this.required)
            && Collections.disjoint(loaded, this.excluded);
    }

    private Stream<String> paths() {
        return this.names.stream()
            .map(name -> this.directory + "." + name);
    }

    static List<String> select(List<MixinSet> sets, boolean client, Set<String> loaded) {
        return sets.stream()
            .filter(set -> set.applies(client, loaded))
            .flatMap(MixinSet::paths)
            .collect(Collectors.toList());
    }

    static List<String> all(List<MixinSet> sets) {
        return sets.stream()
            .flatMap(MixinSet::paths)
            .collect(Collectors.toList());
    }
}
