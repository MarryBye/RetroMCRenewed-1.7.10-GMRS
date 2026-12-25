package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

import cpw.mods.fml.common.registry.GameRegistry;

public final class NatureItems {

    public static Item amethystShard;
    public static Item spyglass;

    private NatureItems() {}

    static void init() {
        amethystShard = add("amethyst_shard", new Item().setCreativeTab(CreativeTabs.tabMaterials));
        spyglass = add("spyglass", new ItemSpyglass());
    }

    private static Item add(String name, Item item) {
        item.setUnlocalizedName("retromcrenewed." + name)
            .setTextureName("retromcrenewed:" + name);
        GameRegistry.registerItem(item, name);
        return item;
    }
}
