package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** Has a place for a lantern while it is worn. */
public class ItemBelt extends Item {

    public ItemBelt() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("§7" + StatCollector.translateToLocal("item.retromcrenewed.belt.info"));
    }
}
