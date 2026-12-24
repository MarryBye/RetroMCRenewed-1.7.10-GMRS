package com.marrybye.retromcrenewed.modules.weather.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.modules.weather.tile.TileEntitySnowCover;

import cpw.mods.fml.common.registry.GameRegistry;

public final class SnowBlocks {

    public static Block powderSnow;

    private SnowBlocks() {}

    public static void init() {
        powderSnow = new BlockPowderSnow();
        GameRegistry.registerBlock(powderSnow, "powder_snow");

        GameRegistry.registerTileEntity(TileEntitySnowCover.class, "snowfall.snow_cover");
    }
}
