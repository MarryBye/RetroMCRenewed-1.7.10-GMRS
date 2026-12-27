package com.marrybye.retromcrenewed.modules.weather.world;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import com.marrybye.retromcrenewed.modules.weather.WeatherModule;
import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;

/**
 * Biomes that other mods put over a few blocks of another one, such as those around the nodes of Thaumcraft. They keep
 * the weather of the land that they are in, otherwise it rains on a single spot in the snow or in a desert.
 */
public final class ChangedBiomes {

    private static final Set<BiomeGenBase> BIOMES = Collections.newSetFromMap(new IdentityHashMap<>());

    private ChangedBiomes() {}

    public static void add(BiomeGenBase biome) {
        BIOMES.add(biome);
    }

    public static boolean contains(BiomeGenBase biome) {
        return BIOMES.contains(biome);
    }

    /** The biome that decides about the weather. Without a world it is asked by the drawing of the client. */
    public static BiomeGenBase getForWeather(World world, int x, int z, BiomeGenBase biome) {
        if (!contains(biome)) return biome;
        // The client does not know the seed, so the server tells it.
        BiomeGenBase original = world == null || world.isRemote ? WeatherModule.get()
            .getClientOriginalBiome(x, z) : generated(world, x, z);
        return original == null ? biome : original;
    }

    private static BiomeGenBase generated(World world, int x, int z) {
        return world.getWorldChunkManager()
            .getBiomeGenAt(x, z);
    }

    /** What clients have to know about a chunk, or null if nothing in it was changed. */
    public static OriginalBiomesMessage describe(Chunk chunk) {
        if (BIOMES.isEmpty()) return null;
        OriginalBiomesMessage message = new OriginalBiomesMessage(chunk.xPosition, chunk.zPosition);
        byte[] ids = chunk.getBiomeArray();
        for (int i = 0; i < ids.length; i++) {
            BiomeGenBase biome = BiomeGenBase.getBiomeGenArray()[ids[i] & 255];
            if (contains(biome)) message
                .add(i, generated(chunk.worldObj, chunk.xPosition * 16 + (i & 15), chunk.zPosition * 16 + (i >> 4)));
        }
        return message.isEmpty() ? null : message;
    }
}
