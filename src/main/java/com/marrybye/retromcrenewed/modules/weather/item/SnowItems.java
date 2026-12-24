package com.marrybye.retromcrenewed.modules.weather.item;

import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;

public final class SnowItems {

    public static Item powderSnowBucket;

    private SnowItems() {}

    public static void init() {
        powderSnowBucket = new ItemPowderSnowBucket();
        GameRegistry.registerItem(powderSnowBucket, "powder_snow_bucket");
    }
}
