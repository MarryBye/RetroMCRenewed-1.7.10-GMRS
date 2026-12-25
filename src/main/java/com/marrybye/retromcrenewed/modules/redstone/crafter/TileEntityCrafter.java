package com.marrybye.retromcrenewed.modules.redstone.crafter;

import java.util.Arrays;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.block.TileEntityItems;

/** CrafterBlockEntity of 26.4. */
public class TileEntityCrafter extends TileEntityItems {

    static final int SIZE = 9;
    private static final int CRAFTING_TICKS = 6;

    private final boolean[] disabled = new boolean[SIZE];
    private boolean triggered;
    private int craftingTicks;
    /** What the clients know about it. */
    private boolean crafting;

    public TileEntityCrafter() {
        super(SIZE);
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote || this.craftingTicks == 0) return;
        if (--this.craftingTicks == 0) this.sync();
    }

    boolean isTriggered() {
        return this.triggered;
    }

    void setTriggered(boolean triggered) {
        this.triggered = triggered;
        if (!triggered) this.craftingTicks = 0;
        this.markDirty();
        this.sync();
    }

    boolean isCrafting() {
        return this.crafting || this.craftingTicks > 0;
    }

    void startCrafting() {
        this.craftingTicks = CRAFTING_TICKS;
        this.markDirty();
        this.sync();
    }

    boolean isDisabled(int slot) {
        return this.disabled[slot];
    }

    /** Only empty places can be closed. */
    void setDisabled(int slot, boolean disabled) {
        if (this.items[slot] != null) return;
        this.disabled[slot] = disabled;
        this.markDirty();
    }

    /** What the screen shows, also for a place with an item. */
    void receiveDisabled(int slot, boolean disabled) {
        this.disabled[slot] = disabled;
    }

    void receiveTriggered(boolean triggered) {
        this.triggered = triggered;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (stack != null) this.disabled[slot] = false;
        super.setInventorySlotContents(slot, stack);
    }

    /** Items from hoppers are spread evenly. */
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (this.disabled[slot]) return false;
        ItemStack there = this.items[slot];
        if (there == null) return true;
        if (there.stackSize >= there.getMaxStackSize()) return false;
        for (int i = slot + 1; i < SIZE; i++) {
            if (this.disabled[i]) continue;
            ItemStack other = this.items[i];
            if (other == null || other.stackSize < there.stackSize && other.isItemEqual(there)
                && ItemStack.areItemStackTagsEqual(other, there)) return false;
        }
        return true;
    }

    int getSignal() {
        int signal = 0;
        for (int slot = 0; slot < SIZE; slot++) if (this.items[slot] != null || this.disabled[slot]) signal++;
        return signal;
    }

    /** What the items give now, or null. */
    ItemStack findResult() {
        InventoryCrafting grid = new InventoryCrafting(new Grid(), 3, 3);
        for (int slot = 0; slot < SIZE; slot++) grid.setInventorySlotContents(slot, this.items[slot]);
        ItemStack result = CraftingManager.getInstance()
            .findMatchingRecipe(grid, this.worldObj);
        return result == null || result.getItem() == null ? null : result.copy();
    }

    @Override
    public String getInventoryName() {
        return "container.retromcrenewed.crafter";
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int slot = 0; slot < SIZE; slot++) this.disabled[slot] = false;
        for (int slot : tag.getIntArray("disabled_slots"))
            if (slot >= 0 && slot < SIZE && this.items[slot] == null) this.disabled[slot] = true;
        this.triggered = tag.getInteger("triggered") != 0;
        this.craftingTicks = tag.getInteger("crafting_ticks_remaining");
        if (this.worldObj != null && this.worldObj.isRemote) {
            this.crafting = this.craftingTicks > 0;
            this.craftingTicks = 0;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        int count = 0;
        int[] slots = new int[SIZE];
        for (int slot = 0; slot < SIZE; slot++) if (this.disabled[slot]) slots[count++] = slot;
        tag.setIntArray("disabled_slots", Arrays.copyOf(slots, count));
        tag.setInteger("triggered", this.triggered ? 1 : 0);
        tag.setInteger("crafting_ticks_remaining", this.craftingTicks);
    }

    /** InventoryCrafting tells a container about every change. */
    private static final class Grid extends Container {

        @Override
        public void onCraftMatrixChanged(IInventory inventory) {}

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }
    }
}
