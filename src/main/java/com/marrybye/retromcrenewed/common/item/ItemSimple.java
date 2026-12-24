package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

public class ItemSimple extends Item {

    public ItemSimple(String name) {
        setTextureName("retromcrenewed:" + name);
        setUnlocalizedName("retromcrenewed." + name);
        setCreativeTab(ModTabs.NATURE);
    }
}
