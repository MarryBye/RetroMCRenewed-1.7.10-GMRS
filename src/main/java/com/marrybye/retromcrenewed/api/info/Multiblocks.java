package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import org.apache.logging.log4j.LogManager;

/** Everything that is built out of several blocks, for players to read. */
public final class Multiblocks {

    private static final List<Supplier<? extends Collection<Multiblock>>> SOURCES = new ArrayList<>();

    private Multiblocks() {}

    public static void add(Multiblock multiblock) {
        add(() -> Collections.singletonList(multiblock));
    }

    /** For those that depend on options or are known late: it is asked again each time. */
    public static void add(Supplier<? extends Collection<Multiblock>> source) {
        SOURCES.add(source);
    }

    public static List<Multiblock> getAll() {
        List<Multiblock> all = new ArrayList<>();
        for (Supplier<? extends Collection<Multiblock>> source : SOURCES) {
            try {
                all.addAll(source.get());
            } catch (RuntimeException | LinkageError e) {
                LogManager.getLogger("RetroMC Renewed")
                    .warn("Some structures of several blocks are not known", e);
            }
        }
        return all;
    }
}
