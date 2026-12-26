package com.marrybye.retromcrenewed.api.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * How the weapons of other mods attack. Items are named like {@code "neorism:heart_seeker"}. Call it before the first
 * world is loaded.
 */
public final class Weapons {

    private static final Map<String, Float> SPEEDS = new HashMap<>();
    private static final Set<String> SWEEPING = new HashSet<>();

    private Weapons() {}

    /** @param speed attacks per second, as in the tooltip */
    public static void setAttackSpeed(String item, float speed) {
        SPEEDS.put(item, speed);
    }

    /** The weapon hits everything around its target. */
    public static void addSweeping(String item) {
        SWEEPING.add(item);
    }

    /** Null for weapons that nobody has registered. */
    public static Float getAttackSpeed(String item) {
        return SPEEDS.get(item);
    }

    public static boolean isSweeping(String item) {
        return SWEEPING.contains(item);
    }
}
