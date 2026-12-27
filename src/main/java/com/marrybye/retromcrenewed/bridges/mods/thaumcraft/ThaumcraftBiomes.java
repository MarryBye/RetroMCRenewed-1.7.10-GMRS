package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;

import cpw.mods.fml.common.FMLLog;

/**
 * Dark and pure nodes, as on the stones on hills, in mounds, totems and silverwoods, and taint turn the land around
 * them
 * into biomes of their own. All of these are warm and wet.
 */
final class ThaumcraftBiomes {

    private static final String[] FIELDS = { "biomeEerie", "biomeMagicalForest", "biomeTaint" };

    private ThaumcraftBiomes() {}

    static void register() {
        try {
            Class<?> generator = Class.forName("thaumcraft.common.lib.world.ThaumcraftWorldGenerator");
            for (String field : FIELDS) {
                if (generator.getField(field)
                    .get(null) instanceof BiomeGenBase biome) ChangedBiomes.add(biome);
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            FMLLog.warning("[RetroMC Renewed/weather] The biomes of Thaumcraft keep their own weather: %s", e);
        }
    }
}
