package com.marrybye.retromcrenewed.modules.terrain.biome;

import java.util.function.ObjIntConsumer;

import net.minecraft.world.biome.BiomeGenBase;

/** Which biomes of the game and of this mod belong to a surface kind and climate. */
public interface BiomePlaces {

    /** The usual biome of the place. */
    BiomeGenBase get(TerrainKind kind, int t, int h, boolean variant);

    /** A rarer one, or null. */
    BiomeGenBase rare(TerrainKind kind, int t, int h, boolean variant);

    /** Others with their weights; the usual one has ten. */
    void addNeighbours(TerrainKind kind, int t, int h, ObjIntConsumer<BiomeGenBase> places);
}
