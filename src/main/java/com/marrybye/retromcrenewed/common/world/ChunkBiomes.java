package com.marrybye.retromcrenewed.common.world;

import java.lang.reflect.Method;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import cpw.mods.fml.common.FMLLog;

/**
 * The biomes of the 256 columns of a chunk. Mods that raise the limit of ids keep them elsewhere, and EndlessIDs stops
 * the
 * game when somebody asks for the array of 1.7.10.
 */
public final class ChunkBiomes {

    /** Of EndlessIDs, null without it. */
    private static final Method LONGER_ARRAY = findLongerArray();

    private ChunkBiomes() {}

    private static Method findLongerArray() {
        try {
            return Chunk.class.getMethod("getBiomeShortArray");
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** @param column z * 16 + x */
    public static BiomeGenBase get(Chunk chunk, int column) {
        return chunk.getBiomeGenForWorldCoords(column & 15, column >> 4, chunk.worldObj.getWorldChunkManager());
    }

    /** @param column z * 16 + x */
    public static void set(Chunk chunk, int column, BiomeGenBase biome) {
        if (LONGER_ARRAY == null) {
            chunk.getBiomeArray()[column] = (byte) biome.biomeID;
        } else try {
            ((short[]) LONGER_ARRAY.invoke(chunk))[column] = (short) biome.biomeID;
        } catch (ReflectiveOperationException e) {
            FMLLog.warning("The biome of a chunk cannot be changed: %s", e);
        }
        chunk.isModified = true;
    }
}
