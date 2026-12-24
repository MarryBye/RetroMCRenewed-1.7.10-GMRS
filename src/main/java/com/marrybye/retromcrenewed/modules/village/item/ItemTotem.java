package com.marrybye.retromcrenewed.modules.village.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Saves its holder from death, see {@link TotemHandler}. */
public class ItemTotem extends Item {

    public ItemTotem() {
        this.setUnlocalizedName("retromcrenewed.totem_of_undying");
        this.setTextureName("retromcrenewed:totem_of_undying");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }
}
