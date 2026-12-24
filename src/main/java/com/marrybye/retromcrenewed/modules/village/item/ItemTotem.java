package com.marrybye.retromcrenewed.modules.village.item;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

/** Saves its holder from death, see {@link TotemHandler}. */
public class ItemTotem extends Item {

    public ItemTotem() {
        this.setUnlocalizedName("retromcrenewed.totem_of_undying");
        this.setTextureName("retromcrenewed:totem_of_undying");
        this.setMaxStackSize(1);
        this.setCreativeTab(ModTabs.VILLAGE);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }
}
