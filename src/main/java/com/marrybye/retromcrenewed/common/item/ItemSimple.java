package com.marrybye.retromcrenewed.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/** An item without behaviour of its own. */
public class ItemSimple extends Item {

    public ItemSimple(String name, CreativeTabs tab) {
        setTextureName("retromcrenewed:" + name);
        setUnlocalizedName("retromcrenewed." + name);
        setCreativeTab(tab);
    }
}
