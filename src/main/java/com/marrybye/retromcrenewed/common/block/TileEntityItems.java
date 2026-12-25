package com.marrybye.retromcrenewed.common.block;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

/** Items in a block. Everything in it that is saved is known to the clients, too. */
public abstract class TileEntityItems extends TileEntity implements IInventory {

    private static final double REACH = 64.0D;

    protected final ItemStack[] items;

    protected TileEntityItems(int size) {
        this.items = new ItemStack[size];
    }

    /** One slot has changed. */
    protected void onSlotChanged(int slot) {
        this.markDirty();
    }

    protected final void sync() {
        if (this.worldObj != null) this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    public final boolean isEmpty() {
        for (ItemStack stack : this.items) if (stack != null) return false;
        return true;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public int getSizeInventory() {
        return this.items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.items[slot];
        if (stack == null) return null;
        ItemStack taken = stack.splitStack(Math.min(count, stack.stackSize));
        if (stack.stackSize <= 0) this.items[slot] = null;
        this.onSlotChanged(slot);
        return taken;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.items[slot];
        this.items[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.items[slot] = stack;
        if (stack != null) stack.stackSize = Math.min(stack.stackSize, this.getInventoryStackLimit());
        this.onSlotChanged(slot);
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
            && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= REACH;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    /** What comparators read from containers, {@code getRedstoneSignalFromContainer}. */
    public final int getFullness() {
        float full = 0;
        for (ItemStack stack : this.items) if (stack != null)
            full += (float) stack.stackSize / Math.min(this.getInventoryStackLimit(), stack.getMaxStackSize());
        return MathHelper.floor_float(full / this.items.length * 14) + (this.isEmpty() ? 0 : 1);
    }

    public final void dropContents() {
        if (this.worldObj.isRemote) return;
        for (int slot = 0; slot < this.items.length; slot++) {
            if (this.items[slot] == null) continue;
            this.worldObj.spawnEntityInWorld(
                new EntityItem(
                    this.worldObj,
                    this.xCoord + 0.5D,
                    this.yCoord + 0.5D,
                    this.zCoord + 0.5D,
                    this.items[slot]));
            this.items[slot] = null;
        }
        // For comparators.
        this.worldObj.func_147453_f(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int slot = 0; slot < this.items.length; slot++) this.items[slot] = null;
        NBTTagList list = tag.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < this.items.length) this.items[slot] = ItemStack.loadItemStackFromNBT(entry);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < this.items.length; slot++) {
            if (this.items[slot] == null) continue;
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte("Slot", (byte) slot);
            this.items[slot].writeToNBT(entry);
            list.appendTag(entry);
        }
        tag.setTag("Items", list);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
        this.sync();
    }
}
