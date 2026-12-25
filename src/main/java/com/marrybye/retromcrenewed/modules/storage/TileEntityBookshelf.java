package com.marrybye.retromcrenewed.modules.storage;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.block.TileEntityItems;

public class TileEntityBookshelf extends TileEntityItems {

    private static final String LAST_SLOT = "last_interacted_slot";

    private int lastSlot = -1;

    public TileEntityBookshelf() {
        super(6);
    }

    /** The one that was changed last, or -1. */
    public int getLastSlot() {
        return this.lastSlot;
    }

    @Override
    protected void onSlotChanged(int slot) {
        this.lastSlot = slot;
        super.onSlotChanged(slot);
        this.sync();
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return BlockChiseledBookshelf.isBook(stack);
    }

    @Override
    public String getInventoryName() {
        return "tile.retromcrenewed.chiseled_bookshelf.name";
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.lastSlot = tag.hasKey(LAST_SLOT) ? tag.getInteger(LAST_SLOT) : -1;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger(LAST_SLOT, this.lastSlot);
    }
}
