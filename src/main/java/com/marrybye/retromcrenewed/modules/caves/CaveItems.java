package com.marrybye.retromcrenewed.modules.caves;

import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.modules.caves.item.ItemAxolotlBucket;
import com.marrybye.retromcrenewed.modules.caves.item.ItemGlowBerries;

import cpw.mods.fml.common.registry.GameRegistry;

/** The items of the caves. */
public final class CaveItems {

    public static Item glowBerries;
    public static Item axolotlBucket;

    private CaveItems() {}

    public static void register() {
        glowBerries = new ItemGlowBerries();
        GameRegistry.registerItem(glowBerries, "glow_berries");
        axolotlBucket = new ItemAxolotlBucket();
        GameRegistry.registerItem(axolotlBucket, "axolotl_bucket");
    }
}
