package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import net.minecraft.world.biome.BiomeGenBase;

/**
 * Places where mobs appear besides the spawn lists of the biomes, which everybody can read: in structures, in water,
 * or by a spawner of a mod.
 */
public final class MobSpawns {

    private static final List<MobSpawn> SPAWNS = new ArrayList<>();

    private static final List<BiFunction<Class<?>, BiomeGenBase, Class<?>>> CHANGES = new ArrayList<>();

    private MobSpawns() {}

    /** Only tells about the place. The mob has to be spawned by whoever adds it. */
    public static void add(MobSpawn spawn) {
        SPAWNS.add(spawn);
    }

    /**
     * For mobs that take the place of others when those spawn.
     *
     * @param change the class that lives in this biome instead of the one in its list, or the same one
     */
    public static void addChange(BiFunction<Class<?>, BiomeGenBase, Class<?>> change) {
        CHANGES.add(change);
    }

    /** What lives in this biome when its list has a mob of this class. */
    public static Class<?> change(Class<?> mob, BiomeGenBase biome) {
        for (BiFunction<Class<?>, BiomeGenBase, Class<?>> change : CHANGES) mob = change.apply(mob, biome);
        return mob;
    }

    /** Without those that are turned off. */
    public static List<MobSpawn> getAll() {
        return SPAWNS.stream()
            .filter(MobSpawn::isEnabled)
            .collect(Collectors.toList());
    }
}
