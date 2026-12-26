package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.modules.wetlands.item.ItemTadpoleBucket;

import cpw.mods.fml.common.registry.GameRegistry;

/** The items of the mangrove swamps. */
public final class WetlandItems {

    public static Item mangrovePropagule;
    public static Item tadpoleBucket;

    private WetlandItems() {}

    public static void register() {
        mangrovePropagule = Item.getItemFromBlock(WetlandBlocks.mangrovePropagule);
        tadpoleBucket = new ItemTadpoleBucket();
        GameRegistry.registerItem(tadpoleBucket, "tadpole_bucket");
    }
}
