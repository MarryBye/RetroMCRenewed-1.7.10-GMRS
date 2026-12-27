package com.marrybye.retromcrenewed.modules.terrain;

import java.lang.reflect.Constructor;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

/** The biomes of the mod, which the modules create in the game. */
final class TestBiomes {

    private TestBiomes() {}

    static void init() {
        if (NatureBiomes.cherryGrove != null) return;
        NatureBiomes.cherryGrove = create(NatureBiomes.class, "CherryGrove", 60);
        NatureBiomes.bambooJungle = create(NatureBiomes.class, "BambooJungle", 61);
        NatureBiomes.dappledForest = create(NatureBiomes.class, "DappledForest", 62);
        WetlandBiomes.mangroveSwamp = create(WetlandBiomes.class, "MangroveSwamp", 63);
        PaleBiomes.paleGarden = create(PaleBiomes.class, "PaleGarden", 64);
    }

    private static BiomeGenBase create(Class<?> neighbour, String name, int id) {
        try {
            Constructor<?> constructor = Class.forName(
                neighbour.getPackage()
                    .getName() + ".BiomeGen"
                    + name)
                .getDeclaredConstructor(int.class);
            constructor.setAccessible(true);
            return (BiomeGenBase) constructor.newInstance(id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static boolean isSea(int id) {
        return id == BiomeGenBase.ocean.biomeID || id == BiomeGenBase.deepOcean.biomeID
            || id == BiomeGenBase.frozenOcean.biomeID;
    }

    /** Rivers and shores, which are narrow by nature. */
    static boolean isNarrow(int id) {
        return id == BiomeGenBase.river.biomeID || id == BiomeGenBase.frozenRiver.biomeID
            || id == BiomeGenBase.beach.biomeID
            || id == BiomeGenBase.coldBeach.biomeID
            || id == BiomeGenBase.stoneBeach.biomeID;
    }
}
