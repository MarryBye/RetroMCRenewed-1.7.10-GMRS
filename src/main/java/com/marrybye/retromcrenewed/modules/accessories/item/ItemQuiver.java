package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.modules.accessories.Quiver;
import com.marrybye.retromcrenewed.modules.potions.Arrows;

/** Has slots for arrows; there is always an empty one until it is full. */
public class ItemQuiver extends Item implements IItemWithSlots {

    public ItemQuiver() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public List<ItemStack> getContents(ItemStack holder) {
        return Quiver.getSlots(holder);
    }

    @Override
    public void setContents(ItemStack holder, List<ItemStack> contents) {
        Quiver.setArrows(holder, contents);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return Arrows.isArrow(stack);
    }

    @Override
    public int getRoom(ItemStack holder, int slot, ItemStack stack) {
        ItemStack inside = getContents(holder).get(slot);
        return Math.min(
            stack.getMaxStackSize() - (inside == null ? 0 : inside.stackSize),
            Quiver.CAPACITY - Quiver.count(holder));
    }

    @Override
    public ItemStack getExample() {
        return new ItemStack(Items.arrow);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("§7" + Quiver.count(stack) + "/" + Quiver.CAPACITY);
    }
}
