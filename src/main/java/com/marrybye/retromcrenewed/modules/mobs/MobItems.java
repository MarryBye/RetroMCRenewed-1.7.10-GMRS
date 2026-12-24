package com.marrybye.retromcrenewed.modules.mobs;

import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.modules.mobs.item.ItemIceBall;
import com.marrybye.retromcrenewed.modules.mobs.item.ItemSpawnEgg;

import cpw.mods.fml.common.registry.GameRegistry;

/** The items of the climate mobs. */
public final class MobItems {

    public static Item iceBall;
    public static Item spawnEgg;

    private MobItems() {}

    public static void register() {
        iceBall = new ItemIceBall();
        GameRegistry.registerItem(iceBall, "ice_ball");
        spawnEgg = new ItemSpawnEgg();
        GameRegistry.registerItem(spawnEgg, "spawn_egg");
    }
}
