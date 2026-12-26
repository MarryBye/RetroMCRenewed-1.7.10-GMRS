package com.marrybye.retromcrenewed.modules.camps.world;

import static net.minecraft.world.biome.BiomeGenBase.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.modules.camps.CampsConfig;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;

/**
 * The kinds of camps, one for each biome of 26.4, with the biomes of 1.7.10 that became it. 1.7.10 has no
 * meadow.
 */
public enum CampBiome {

    BAMBOO_JUNGLE,
    BIRCH_FOREST(birchForest, birchForestHills),
    CHERRY_GROVE,
    DAPPLED_FOREST,
    FLOWER_FOREST(mutated(forest)),
    FOREST(forest, forestHills),
    OLD_GROWTH_BIRCH_FOREST(mutated(birchForest), mutated(birchForestHills)),
    OLD_GROWTH_PINE_TAIGA(megaTaiga, megaTaigaHills),
    OLD_GROWTH_SPRUCE_TAIGA(mutated(megaTaiga), mutated(megaTaigaHills)),
    PALE_GARDEN,
    SAVANNA(savanna),
    SNOWY_TAIGA(coldTaiga, coldTaigaHills),
    SPARSE_JUNGLE(jungleEdge),
    SWAMP(swampland),
    TAIGA(taiga, taigaHills),
    WINDSWEPT_FOREST(extremeHillsPlus),
    WOODED_BADLANDS(mesaPlateau_F);

    private static final int SPACING = 37;
    private static final int SEPARATION = 8;
    private static final int SALT = 91231127;
    private static final String PREFIX = "abandoned_camp_";
    /** Biomes whose camps have maps, see abandoned_camp_common_chest. */
    public static final List<String> ON_MAPS = Collections.unmodifiableList(
        Arrays.asList(
            BAMBOO_JUNGLE.id,
            CHERRY_GROVE.id,
            BIRCH_FOREST.id,
            DAPPLED_FOREST.id,
            FLOWER_FOREST.id,
            PALE_GARDEN.id,
            SWAMP.id,
            WINDSWEPT_FOREST.id));

    final String id = this.name()
        .toLowerCase(Locale.ROOT);
    private final int[] biomes;

    CampBiome(Object... biomes) {
        this.biomes = new int[biomes.length];
        for (int i = 0; i < biomes.length; i++)
            this.biomes[i] = biomes[i] instanceof BiomeGenBase biome ? biome.biomeID : (Integer) biomes[i];
    }

    private static int mutated(BiomeGenBase biome) {
        return biome.biomeID + 128;
    }

    static void register() {
        for (CampBiome kind : values()) StructurePlaces.add(PREFIX + kind.id, kind::isAt);
    }

    /** Ids of the structures. @param id of the biome, or an empty text for all of them */
    public static List<String> getStructures(String id) {
        List<String> structures = new ArrayList<>();
        for (CampBiome kind : values())
            if (id.isEmpty() || id.equals(kind.id)) structures.add("minecraft:" + PREFIX + kind.id);
        return structures;
    }

    private boolean matches(BiomeGenBase biome) {
        switch (this) {
            case BAMBOO_JUNGLE:
                return biome == NatureBiomes.bambooJungle;
            case CHERRY_GROVE:
                return biome == NatureBiomes.cherryGrove;
            case DAPPLED_FOREST:
                return biome == NatureBiomes.dappledForest;
            case PALE_GARDEN:
                return biome == PaleBiomes.paleGarden;
            default:
                for (int own : this.biomes) if (own == biome.biomeID) return true;
                return false;
        }
    }

    /** Id of the biome of the camp that begins in a chunk, or null. */
    public static String getIdAt(World world, int chunkX, int chunkZ) {
        CampBiome kind = find(world, chunkX, chunkZ);
        return kind == null ? null : kind.id;
    }

    private boolean isAt(World world, int chunkX, int chunkZ) {
        return this == find(world, chunkX, chunkZ);
    }

    /** The kind of the camp that begins in a chunk, or null. All kinds share their places. */
    static CampBiome find(World world, int chunkX, int chunkZ) {
        if (!CampsConfig.generateCamps
            || !StructurePlaces.isRegionStart(world, chunkX, chunkZ, SPACING, SEPARATION, SALT, false)) return null;
        BiomeGenBase biome = world.getWorldChunkManager()
            .getBiomeGenAt(chunkX * 16 + 8, chunkZ * 16 + 8);
        for (CampBiome kind : values()) if (biome != null && kind.matches(biome)) return kind;
        return null;
    }
}
