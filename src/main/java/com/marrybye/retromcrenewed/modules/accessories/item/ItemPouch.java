package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Holds whole stacks of anything that holds nothing itself. */
public abstract class ItemPouch extends Item implements IItemWithSlots {

    private static final String ITEMS = "Items";

    private final int slots;

    protected ItemPouch(int slots) {
        this.slots = slots;
        this.setMaxStackSize(1);
    }

    @Override
    public List<ItemStack> getContents(ItemStack holder) {
        ItemStack[] contents = new ItemStack[this.slots];
        if (holder.hasTagCompound()) {
            NBTTagList list = holder.getTagCompound()
                .getTagList(ITEMS, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot");
                if (slot >= 0 && slot < this.slots) contents[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
        return Arrays.asList(contents);
    }

    @Override
    public void setContents(ItemStack holder, List<ItemStack> contents) {
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < contents.size(); slot++) {
            ItemStack stack = contents.get(slot);
            if (stack == null) continue;
            NBTTagCompound tag = stack.writeToNBT(new NBTTagCompound());
            tag.setByte("Slot", (byte) slot);
            list.appendTag(tag);
        }
        NBTTagCompound tag = holder.hasTagCompound() ? holder.getTagCompound() : new NBTTagCompound();
        if (list.tagCount() > 0) tag.setTag(ITEMS, list);
        else tag.removeTag(ITEMS);
        holder.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    /** No containers in containers. */
    @Override
    public boolean accepts(ItemStack stack) {
        return !(stack.getItem() instanceof IItemWithSlots) && stack.getItem() != ModernBlocks.getItem("shulker_box");
    }

    @Override
    public int getRoom(ItemStack holder, int slot, ItemStack stack) {
        ItemStack inside = getContents(holder).get(slot);
        return stack.getMaxStackSize() - (inside == null ? 0 : inside.stackSize);
    }

    @Override
    public ItemStack getExample() {
        return null;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        for (ItemStack inside : getContents(stack))
            if (inside != null) tooltip.add("§7" + inside.getDisplayName() + " x" + inside.stackSize);
    }

}
