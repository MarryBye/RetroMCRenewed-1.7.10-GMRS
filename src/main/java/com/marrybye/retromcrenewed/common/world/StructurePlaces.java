package com.marrybye.retromcrenewed.common.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.world.World;

/** Where modules generate structures without the structure classes of 1.7.10, for /locate. */
public final class StructurePlaces {

    @FunctionalInterface
    public interface Place {

        /** Whether the structure starts in this chunk. The chunk may not exist yet. */
        boolean isAt(World world, int chunkX, int chunkZ);
    }

    private static final Map<Integer, Map<String, Place>> PLACES = new HashMap<>();

    private StructurePlaces() {}

    /** @param id the id of the structure in 26.4 */
    public static void add(String id, int dimension, Place place) {
        PLACES.computeIfAbsent(dimension, key -> new LinkedHashMap<>())
            .put(id, place);
    }

    /** The same for the overworld. */
    public static void add(String id, Place place) {
        add(id, 0, place);
    }

    public static Map<String, Place> in(int dimension) {
        return Collections.unmodifiableMap(PLACES.getOrDefault(dimension, Collections.emptyMap()));
    }

    /** RandomSpreadStructurePlacement of 26.4: one attempt in each region of the world. */
    public static boolean isRegionStart(World world, int chunkX, int chunkZ, int spacing, int separation, int salt,
        boolean triangular) {
        int regionX = Math.floorDiv(chunkX, spacing);
        int regionZ = Math.floorDiv(chunkZ, spacing);
        Random random = new Random(regionX * 341873128712L + regionZ * 132897987541L + world.getSeed() + salt);
        int range = spacing - separation;
        int offsetX = triangular ? (random.nextInt(range) + random.nextInt(range)) / 2 : random.nextInt(range);
        int offsetZ = triangular ? (random.nextInt(range) + random.nextInt(range)) / 2 : random.nextInt(range);
        return chunkX == regionX * spacing + offsetX && chunkZ == regionZ * spacing + offsetZ;
    }
}
