package com.marrybye.retromcrenewed.modules.terrain.biome;

import static net.minecraft.world.biome.BiomeGenBase.*;

import java.util.function.ObjIntConsumer;

import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;

/**
 * The biomes of {@link RegionBiomeLayer}. The climates are those of OverworldBiomeBuilder of 26.4; what 1.7.10 has in
 * addition stands next to what it resembles. Kinds that this layer never asks for have the same biome as the similar
 * one.
 */
final class RegionPlaces implements BiomePlaces {

    private static final BiomePlaces SHORES = VanillaBiomes.PLACES;

    @Override
    public BiomeGenBase get(TerrainKind kind, int t, int h, boolean variant) {
        switch (kind) {
            case MIDDLE:
                return low(t, h);
            case BADLANDS:
                return mesa;
            case PLATEAU:
                return hills(t, h);
            case SHATTERED:
                return windswept(t, h);
            case SLOPE:
            case PEAK:
                return t <= 1 ? iceMountains : t == 2 ? VanillaBiomes.mutated(extremeHills) : hills(t, h);
            default:
                return SHORES.get(kind, t, h, variant);
        }
    }

    private static BiomeGenBase low(int t, int h) {
        switch (t) {
            case 0:
                return h <= 2 ? icePlains : coldTaiga;
            case 1:
                return h <= 1 ? plains : h == 2 ? forest : h == 3 ? taiga : megaTaiga;
            case 2:
                return h <= 1 ? plains : h == 2 ? forest : h == 3 ? birchForest : roofedForest;
            case 3:
                return h <= 1 ? savanna : h == 2 ? forest : jungle;
            default:
                // Unlike in 26.4, wet hot land is no desert: it would border on jungles.
                return h <= 2 ? desert : savanna;
        }
    }

    private static BiomeGenBase hills(int t, int h) {
        switch (t) {
            case 0:
                return h <= 2 ? iceMountains : coldTaigaHills;
            case 1:
                return h <= 2 ? extremeHills : h == 3 ? taigaHills : megaTaigaHills;
            case 2:
                return h <= 1 ? extremeHills : h == 2 ? forestHills : h == 3 ? birchForestHills : roofedForest;
            case 3:
                return h <= 1 ? savannaPlateau : h == 2 ? forestHills : jungleHills;
            default:
                return h >= 2 ? mesaPlateau_F : mesaPlateau;
        }
    }

    private static BiomeGenBase windswept(int t, int h) {
        switch (t) {
            case 0:
                return iceMountains;
            case 1:
            case 2:
                return extremeHillsPlus;
            case 3:
                return h <= 1 ? VanillaBiomes.mutated(savanna) : extremeHillsPlus;
            default:
                return h <= 2 ? desertHills : savannaPlateau;
        }
    }

    @Override
    public BiomeGenBase rare(TerrainKind kind, int t, int h, boolean variant) {
        if (kind != TerrainKind.MIDDLE && kind != TerrainKind.PLATEAU
            && kind != TerrainKind.SHATTERED
            && kind != TerrainKind.BADLANDS
            && kind != TerrainKind.SWAMP) {
            return null;
        }
        BiomeGenBase usual = get(kind, t, h, variant);
        BiomeGenBase rare = VanillaBiomes.mutated(usual);
        return rare == usual ? null : rare;
    }

    @Override
    public void addNeighbours(TerrainKind kind, int t, int h, ObjIntConsumer<BiomeGenBase> places) {
        if (kind == TerrainKind.MIDDLE) {
            addLow(t, h, places);
        } else if (kind == TerrainKind.PLATEAU) {
            addHills(t, h, places);
        } else if (kind == TerrainKind.SHATTERED && (t == 1 || t == 2)) {
            places.accept(VanillaBiomes.mutated(extremeHills), 5);
        } else if (kind == TerrainKind.PEAK && t == 2) {
            places.accept(extremeHillsPlus, 10);
        }
    }

    private static void addLow(int t, int h, ObjIntConsumer<BiomeGenBase> places) {
        switch (t) {
            case 0:
                if (h == 2) places.accept(coldTaiga, 6);
                if (h <= 1) places.accept(VanillaBiomes.mutated(icePlains), 2);
                break;
            case 1:
                if (h <= 2 && VanillaBiomes.hasDappledForest()) places.accept(NatureBiomes.dappledForest, 8 - 2 * h);
                if (h == 1) places.accept(forest, 5);
                if (h == 2) places.accept(taiga, 6);
                if (h == 3) places.accept(megaTaiga, 5);
                if (h == 4) places.accept(taiga, 5);
                break;
            case 2:
                if (h <= 1) places.accept(VanillaBiomes.mutated(forest), 3);
                if (h == 1) places.accept(forest, 6);
                if (h == 2) places.accept(birchForest, 6);
                if (h == 3) places.accept(roofedForest, 5);
                if (h == 4 && PaleBiomes.isGenerated()) places.accept(PaleBiomes.paleGarden, 5);
                break;
            case 3:
                if (h == 1) places.accept(plains, 5);
                if (h == 2) places.accept(plains, 5);
                if (h == 2 || h == 3) places.accept(jungleEdge, 5);
                if (h == 2 || h == 3) places.accept(VanillaBiomes.mutated(jungleEdge), 1);
                if (h >= 3 && VanillaBiomes.hasBamboo()) places.accept(NatureBiomes.bambooJungle, 2 * h - 2);
                break;
            default:
                if (h == 3) places.accept(desert, 6);
                if (h == 4) places.accept(jungleEdge, 5);
                break;
        }
    }

    private static void addHills(int t, int h, ObjIntConsumer<BiomeGenBase> places) {
        // OverworldBiomeBuilder.PLATEAU_BIOMES_VARIANT
        if ((t == 1 || t == 2) && h <= 2 && VanillaBiomes.hasCherries()) {
            places.accept(NatureBiomes.cherryGrove, h == 2 ? 4 : 7);
        }
        if (t == 1 && (h == 1 || h == 2)) places.accept(forestHills, 4);
        if (t == 1 && h == 2) places.accept(taigaHills, 6);
        if (t == 2 && h == 1) places.accept(forestHills, 6);
        if (t == 2 && h == 3) places.accept(forestHills, 5);
        // OverworldBiomeBuilder.PLATEAU_BIOMES
        if (t == 2 && h == 4 && PaleBiomes.isGenerated()) places.accept(PaleBiomes.paleGarden, 12);
    }
}
