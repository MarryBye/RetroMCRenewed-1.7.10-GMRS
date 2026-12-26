package com.marrybye.retromcrenewed.modules.terrain.biome;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerAddSnow;
import net.minecraft.world.gen.layer.GenLayerEdge;
import net.minecraft.world.gen.layer.GenLayerHills;
import net.minecraft.world.gen.layer.GenLayerRareBiome;
import net.minecraft.world.gen.layer.GenLayerRiver;
import net.minecraft.world.gen.layer.GenLayerRiverInit;
import net.minecraft.world.gen.layer.GenLayerRiverMix;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraft.world.gen.layer.IntCache;

import com.marrybye.retromcrenewed.modules.terrain.continents.ContinentLayout;

/** Vanilla land biomes cut out by the continent layout, for worlds with vanilla terrain. */
public final class ContinentBiomeLayer extends GenLayer {

    private final ContinentLayout layout;

    public ContinentBiomeLayer(ContinentLayout layout, long seed, WorldType type) {
        super(1L);
        this.layout = layout;
        this.parent = landBiomes(seed, type);
        parent.initWorldGenSeed(seed);
    }

    /** The vanilla layer stack without the layers that create oceans, islands and shores. */
    private static GenLayer landBiomes(long seed, WorldType type) {
        GenLayer climate = new GenLayerAddSnow(2L, new Land());
        climate = new GenLayerEdge(2L, climate, GenLayerEdge.Mode.COOL_WARM);
        climate = new GenLayerEdge(2L, climate, GenLayerEdge.Mode.HEAT_ICE);
        climate = new GenLayerEdge(3L, climate, GenLayerEdge.Mode.SPECIAL);
        climate = new GenLayerZoom(2002L, climate);
        climate = new GenLayerZoom(2003L, climate);

        int zooms = getModdedBiomeSize(type, (byte) (type == WorldType.LARGE_BIOMES ? 6 : 4));
        GenLayer riverSource = new GenLayerRiverInit(100L, climate);
        GenLayer hills = GenLayerZoom.magnify(1000L, riverSource, 2);
        GenLayer biomes = new GenLayerHills(1000L, type.getBiomeLayer(seed, climate), hills);
        biomes = new GenLayerRareBiome(1001L, biomes);
        for (int i = 0; i < zooms; i++) {
            biomes = new GenLayerZoom(1000L + i, biomes);
        }
        GenLayer rivers = GenLayerZoom.magnify(1000L, hills, zooms);
        rivers = new GenLayerSmooth(1000L, new GenLayerRiver(1L, rivers));
        return new GenLayerRiverMix(100L, new GenLayerSmooth(1000L, biomes), rivers);
    }

    @Override
    public int[] getInts(int areaX, int areaZ, int width, int depth) {
        int[] land = parent.getInts(areaX, areaZ, width, depth);
        int[] result = IntCache.getIntCache(width * depth);
        for (int z = 0; z < depth; z++) {
            for (int x = 0; x < width; x++) {
                int index = x + z * width;
                double continents = layout.sample(areaX + x << 2, areaZ + z << 2);
                result[index] = continents >= -0.11 ? land[index] : atSea(continents, land[index]);
            }
        }
        return result;
    }

    private static int atSea(double continents, int landId) {
        BiomeGenBase land = BiomeGenBase.getBiome(landId);
        if (continents >= ContinentLayout.COAST) {
            return shore(land).biomeID;
        } else if (continents < -1.05) {
            return BiomeGenBase.mushroomIsland.biomeID;
        } else if (land.getEnableSnow()) {
            return BiomeGenBase.frozenOcean.biomeID;
        }
        return (continents < -0.455 ? BiomeGenBase.deepOcean : BiomeGenBase.ocean).biomeID;
    }

    private static BiomeGenBase shore(BiomeGenBase land) {
        if (land == BiomeGenBase.river || land == BiomeGenBase.frozenRiver
            || land == BiomeGenBase.swampland
            || land instanceof BiomeGenMesa) {
            return land;
        } else if (land == BiomeGenBase.extremeHills || land == BiomeGenBase.extremeHillsPlus
            || land == BiomeGenBase.extremeHillsEdge) {
                return BiomeGenBase.stoneBeach;
            }
        return land.getEnableSnow() ? BiomeGenBase.coldBeach : BiomeGenBase.beach;
    }

    private static final class Land extends GenLayer {

        Land() {
            super(1L);
        }

        @Override
        public int[] getInts(int areaX, int areaZ, int width, int depth) {
            int[] result = IntCache.getIntCache(width * depth);
            java.util.Arrays.fill(result, 0, width * depth, 1);
            return result;
        }
    }
}
