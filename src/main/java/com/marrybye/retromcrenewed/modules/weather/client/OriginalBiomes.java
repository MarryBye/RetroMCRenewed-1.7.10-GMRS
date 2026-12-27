package com.marrybye.retromcrenewed.modules.weather.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;
import com.marrybye.retromcrenewed.modules.weather.world.SnowLogging;

/** What the server told about changed biomes. Angelica reads it from the threads that draw chunks. */
public final class OriginalBiomes {

    private static final Map<Long, short[]> BY_CHUNK = new ConcurrentHashMap<>();

    private OriginalBiomes() {}

    public static void put(int chunkX, int chunkZ, short[] ids) {
        BY_CHUNK.put(SnowLogging.chunkKey(chunkX, chunkZ), ids);
    }

    /** Null where nothing is known. */
    public static BiomeGenBase get(int x, int z) {
        short[] ids = BY_CHUNK.get(SnowLogging.chunkKey(x >> 4, z >> 4));
        if (ids == null) return null;
        short id = ids[(z & 15) << 4 | x & 15];
        return id == OriginalBiomesMessage.UNKNOWN ? null : BiomeGenBase.getBiomeGenArray()[id];
    }

    static void clearChunk(int chunkX, int chunkZ) {
        BY_CHUNK.remove(SnowLogging.chunkKey(chunkX, chunkZ));
    }

    static void clear() {
        BY_CHUNK.clear();
    }
}
