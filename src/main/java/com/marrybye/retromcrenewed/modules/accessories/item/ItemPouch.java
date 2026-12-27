package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.item.IStorageItem;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;

/** Holds whole stacks of anything that holds nothing itself. */
public abstract class ItemPouch extends Item implements IItemWithSlots {

    private static final String ITEMS = "Items";
    /** The number in the tag of items ends at 127. */
    private static final String SIZE = "Size";
    /** So many lines of the contents, as with shulker boxes. */
    private static final int SHOWN = 5;

    private final int slots;

    protected ItemPouch(int slots) {
        this.slots = slots;
        this.setMaxStackSize(1);
    }

    protected int getSlots(ItemStack holder) {
        return this.slots;
    }

    @Override
    public List<ItemStack> getContents(ItemStack holder) {
        ItemStack[] contents = new ItemStack[this.getSlots(holder)];
        if (holder.hasTagCompound()) {
            NBTTagList list = holder.getTagCompound()
                .getTagList(ITEMS, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot");
                if (slot >= 0 && slot < contents.length) contents[slot] = read(tag);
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
            if (stack.stackSize > Byte.MAX_VALUE) {
                tag.setByte("Count", (byte) stack.getMaxStackSize());
                tag.setInteger(SIZE, stack.stackSize);
            }
            list.appendTag(tag);
        }
        NBTTagCompound tag = holder.hasTagCompound() ? holder.getTagCompound() : new NBTTagCompound();
        if (list.tagCount() > 0) tag.setTag(ITEMS, list);
        else tag.removeTag(ITEMS);
        holder.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    private static ItemStack read(NBTTagCompound tag) {
        ItemStack stack = ItemStack.loadItemStackFromNBT(tag);
        if (stack != null && tag.hasKey(SIZE)) stack.stackSize = tag.getInteger(SIZE);
        return stack;
    }

    /** No containers in containers. */
    @Override
    public boolean accepts(ItemStack stack) {
        return !IStorageItem.isStorage(stack);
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
        int count = 0;
        for (ItemStack inside : getContents(stack)) if (inside != null && ++count <= SHOWN)
            tooltip.add("§7" + inside.getDisplayName() + " x" + inside.stackSize);
        if (count > SHOWN) tooltip.add(
            "§7§o"
                + StatCollector.translateToLocalFormatted("container.retromcrenewed.shulkerBox.more", count - SHOWN));
    }

}
