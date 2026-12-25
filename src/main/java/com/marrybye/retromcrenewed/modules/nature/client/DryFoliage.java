package com.marrybye.retromcrenewed.modules.nature.client;

import java.io.IOException;

import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenSwamp;

import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

/** DryFoliageColor: the colour of leaf litter by the climate. */
final class DryFoliage implements IResourceManagerReloadListener {

    private static final ResourceLocation MAP = new ResourceLocation(
        "retromcrenewed",
        "textures/colormap/dry_foliage.png");
    private static final int SIZE = 256;
    private static final int MUTATED = 128;
    /** Swamps and dark forests have a colour of their own. */
    private static final int DARK = 0x7B5334;

    private int[] colors = new int[SIZE * SIZE];

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        try {
            this.colors = TextureUtil.readImageData(manager, MAP);
        } catch (IOException e) {
            throw new IllegalStateException("The mod lacks " + MAP, e);
        }
    }

    /** As grass of 1.7.10, the mean of the blocks around. */
    int get(IBlockAccess world, int x, int z) {
        int red = 0;
        int green = 0;
        int blue = 0;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            int color = this.get(world.getBiomeGenForCoords(x + dx, z + dz));
            red += color >> 16 & 255;
            green += color >> 8 & 255;
            blue += color & 255;
        }
        return red / 9 << 16 | green / 9 << 8 | blue / 9;
    }

    private int get(BiomeGenBase biome) {
        if (biome instanceof BiomeGenSwamp || biome == WetlandBiomes.mangroveSwamp
            || biome.biomeID % MUTATED == BiomeGenBase.roofedForest.biomeID) return DARK;
        double temperature = MathHelper.clamp_float(biome.temperature, 0, 1);
        double rain = MathHelper.clamp_float(biome.rainfall, 0, 1) * temperature;
        int column = (int) ((1 - temperature) * 255);
        int row = (int) ((1 - rain) * 255);
        return this.colors[row << 8 | column] & 0xFFFFFF;
    }
}
