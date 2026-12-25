package com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.container;

import java.lang.ref.WeakReference;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.BaubleType;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.IBauble;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded.BaubleExpandedSlots;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded.IBaubleExpanded;

/** What a player wears. {@code PlayerAccessories} keeps it, saves it and tells the clients about changes. */
public class InventoryBaubles implements IInventory {

    private static final String TAG = "Baubles.Inventory";

    public ItemStack[] stackList = new ItemStack[BaubleExpandedSlots.slotsCurrentlyUsed()];
    public WeakReference<EntityPlayer> player;
    /** Nothing is told to the items while it is on. */
    public boolean blockEvents;
    private Container eventHandler;

    public InventoryBaubles(EntityPlayer player) {
        this.player = new WeakReference<>(player);
    }

    public Container getEventHandler() {
        return this.eventHandler;
    }

    public void setEventHandler(Container eventHandler) {
        this.eventHandler = eventHandler;
    }

    @Override
    public int getSizeInventory() {
        return this.stackList.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot < 0 || slot >= this.stackList.length ? null : this.stackList[slot];
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.stackList[slot];
        this.stackList[slot] = null;
        return stack;
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.stackList[slot];
        if (stack == null) return null;
        if (stack.stackSize <= count) {
            setInventorySlotContents(slot, null);
            return stack;
        }
        ItemStack part = stack.splitStack(count);
        markChanged();
        return part;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        EntityPlayer wearer = this.player.get();
        ItemStack old = this.stackList[slot];
        if (!this.blockEvents && old != null && wearer != null && old.getItem() instanceof IBauble bauble) {
            bauble.onUnequipped(old, wearer);
        }
        this.stackList[slot] = stack;
        if (!this.blockEvents && stack != null && wearer != null && stack.getItem() instanceof IBauble bauble) {
            bauble.onEquipped(stack, wearer);
        }
        markChanged();
    }

    private void markChanged() {
        if (this.eventHandler != null) this.eventHandler.onCraftMatrixChanged(this);
    }

    @Override
    public String getInventoryName() {
        return "";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer user) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return fits(BaubleExpandedSlots.getSlotType(slot), stack, this.player.get());
    }

    static boolean fits(String slot, ItemStack stack, EntityPlayer player) {
        if (stack == null || !(stack.getItem() instanceof IBauble bauble) || !bauble.canEquip(stack, player)) {
            return false;
        }
        BaubleType legacy = bauble instanceof IBaubleExpanded ? null : bauble.getBaubleType(stack);
        String[] types = bauble instanceof IBaubleExpanded expanded ? expanded.getBaubleTypes(stack)
            : new String[] { BaubleExpandedSlots.getTypeFromBaubleType(legacy) };
        if (types == null) return false;
        for (String type : types) {
            if (slot.equals(type) || BaubleExpandedSlots.universalType.equals(type)) return true;
        }
        return false;
    }

    public void saveNBT(EntityPlayer from) {
        saveNBT(from.getEntityData());
    }

    public void saveNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < this.stackList.length; slot++) {
            if (this.stackList[slot] == null) continue;
            NBTTagCompound entry = this.stackList[slot].writeToNBT(new NBTTagCompound());
            entry.setByte("Slot", (byte) slot);
            list.appendTag(entry);
        }
        tag.setTag(TAG, list);
    }

    public void readNBT(EntityPlayer from) {
        readNBT(from.getEntityData());
    }

    public void readNBT(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList(TAG, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < this.stackList.length) this.stackList[slot] = ItemStack.loadItemStackFromNBT(entry);
        }
    }

    /** Clients learn of every change by themselves. */
    public void syncSlotToClients(int slot) {}
}
