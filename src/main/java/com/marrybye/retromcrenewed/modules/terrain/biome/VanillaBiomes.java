package com.marrybye.retromcrenewed.modules.terrain.biome;

import static net.minecraft.world.biome.BiomeGenBase.*;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.nature.NatureConfig;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsConfig;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

/** For every surface kind and climate, the 1.7.10 biome closest to the one 1.21 places there. */
final class VanillaBiomes {

    private static final int MUTATION = 128;

    private VanillaBiomes() {}

    static BiomeGenBase get(TerrainKind kind, int t, int h, boolean variant) {
        switch (kind) {
            case MUSHROOM_ISLAND:
                return mushroomIsland;
            case DEEP_OCEAN:
                return t == 0 ? frozenOcean : deepOcean;
            case OCEAN:
                return t == 0 ? frozenOcean : ocean;
            case RIVER:
                return t == 0 ? frozenRiver : river;
            case SWAMP:
                return t >= 3 && hasMangroves() ? WetlandBiomes.mangroveSwamp : swampland;
            case BEACH:
                return t == 0 ? coldBeach : beach;
            case STONY_SHORE:
                return stoneBeach;
            case BADLANDS:
                return badlands(h, variant);
            case PLATEAU:
                return plateau(t, h, variant);
            case SLOPE:
                return h <= 1 ? iceMountains : coldTaigaHills;
            case PEAK:
                return t == 3 ? mutated(extremeHills) : iceMountains;
            case SHATTERED:
                return h >= 3 ? extremeHillsPlus : t < 2 && h < 2 ? mutated(extremeHills) : extremeHills;
            case SHATTERED_SAVANNA:
                return mutated(savanna);
            default:
                return middle(t, h, variant);
        }
    }

    private static BiomeGenBase middle(int t, int h, boolean variant) {
        switch (t) {
            case 0:
                if (variant && h == 0) {
                    return mutated(icePlains);
                }
                return h == 4 ? taiga : h == 3 || variant && h == 2 ? coldTaiga : icePlains;
            case 1:
                if (variant && h == 0 && hasDappledForest()) return NatureBiomes.dappledForest;
                return h <= 1 ? plains : h == 2 ? forest : h == 3 ? taiga : megaTaiga;
            case 2:
                switch (h) {
                    case 0:
                        return variant ? mutated(plains) : mutated(forest);
                    case 1:
                        return plains;
                    case 2:
                        return forest;
                    case 3:
                        return variant ? mutated(birchForest) : birchForest;
                    default:
                        return roofedForest;
                }
            case 3:
                if (h <= 1) {
                    return savanna;
                } else if (h == 2) {
                    return variant ? plains : forest;
                }
                if (variant && h == 4 && hasBamboo()) return NatureBiomes.bambooJungle;
                return variant && h == 3 ? jungleEdge : jungle;
            default:
                return desert;
        }
    }

    /** Mountain meadows do not exist in 1.7.10; Extreme Hills is its cool highland with few trees. */
    private static BiomeGenBase plateau(int t, int h, boolean variant) {
        // OverworldBiomeBuilder.PLATEAU_BIOMES_VARIANT
        if (variant && (h == 0 && t == 1 || h <= 1 && t == 2) && hasCherries()) return NatureBiomes.cherryGrove;
        switch (t) {
            case 0:
                return h >= 3 ? coldTaigaHills : variant && h == 0 ? mutated(icePlains) : icePlains;
            case 1:
                return h == 4 ? megaTaigaHills
                    : h == 3 && !variant ? taigaHills : h == 2 && !variant ? forestHills : extremeHills;
            case 2:
                if (h == 4) {
                    if (PaleBiomes.isGenerated()) return PaleBiomes.paleGarden;
                    return roofedForest;
                }
                return variant && h == 2 ? forestHills : variant && h == 3 ? birchForestHills : extremeHills;
            case 3:
                return h <= 1 ? savannaPlateau : h <= 3 ? forestHills : jungleHills;
            default:
                return h >= 3 ? mesaPlateau_F : variant && h <= 1 ? mutated(mesa) : mesaPlateau;
        }
    }

    private static BiomeGenBase badlands(int h, boolean variant) {
        return h >= 3 ? mesaPlateau_F : h < 2 && variant ? mutated(mesa) : mesa;
    }

    /** Our biomes have their places of 26.4 and do not take part in the search for those of other mods. */
    static boolean isPlaced(BiomeGenBase biome) {
        return biome == NatureBiomes.dappledForest || biome == NatureBiomes.bambooJungle
            || biome == NatureBiomes.cherryGrove
            || biome == WetlandBiomes.mangroveSwamp
            || biome == PaleBiomes.paleGarden;
    }

    private static boolean hasDappledForest() {
        return NatureConfig.generateDappledForests && NatureBiomes.dappledForest != null;
    }

    private static boolean hasBamboo() {
        return NatureConfig.generateBamboo && NatureBiomes.bambooJungle != null;
    }

    private static boolean hasCherries() {
        return NatureConfig.generateCherryGroves && NatureBiomes.cherryGrove != null;
    }

    private static boolean hasMangroves() {
        return WetlandsConfig.generateMangroveSwamps && WetlandBiomes.mangroveSwamp != null;
    }

    /** A rarer biome that only 1.7.10 has in the same place, or null. */
    static BiomeGenBase rare(TerrainKind kind, int t, int h, boolean variant) {
        BiomeGenBase usual = get(kind, t, h, variant);
        if (usual == desert && !variant) {
            return desertHills;
        } else if (!variant || kind != TerrainKind.MIDDLE && kind != TerrainKind.PLATEAU
            && kind != TerrainKind.SWAMP
            && kind != TerrainKind.SHATTERED) {
                return null;
            }
        BiomeGenBase mutation = mutated(usual);
        return mutation == usual ? null : mutation;
    }

    private static BiomeGenBase mutated(BiomeGenBase biome) {
        int id = biome.biomeID + MUTATION;
        BiomeGenBase[] all = getBiomeGenArray();
        BiomeGenBase variant = id < all.length ? all[id] : null;
        // Another mod may have replaced the mutation slot.
        return variant != null && BiomeTable.isFromGame(variant) ? variant : biome;
    }
}
