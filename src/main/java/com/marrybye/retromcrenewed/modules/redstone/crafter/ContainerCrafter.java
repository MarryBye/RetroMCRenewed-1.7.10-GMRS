package com.marrybye.retromcrenewed.modules.redstone.crafter;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.inventory.IFixedOrder;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CrafterMenu of 26.4. A click on an empty place closes or opens it, on both sides alike. */
public class ContainerCrafter extends Container implements IFixedOrder {

    private static final int SIZE = TileEntityCrafter.SIZE;
    private static final int INVENTORY_END = SIZE + 36;
    private static final int PICKUP = 0;
    private static final int SWAP = 2;
    private static final int TRIGGERED = SIZE;

    private final TileEntityCrafter crafter;
    private final IInventory result = new InventoryBasic("", false, 1);
    /** What the players know; the last one is the redstone signal. */
    private final boolean[] sent = new boolean[SIZE + 1];

    public ContainerCrafter(InventoryPlayer player, TileEntityCrafter crafter) {
        this.crafter = crafter;
        for (int slot = 0; slot < SIZE; slot++)
            this.addSlotToContainer(new Slot(crafter, slot, 26 + slot % 3 * 18, 17 + slot / 3 * 18) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return !ContainerCrafter.this.isDisabled(this.getSlotIndex());
                }
            });
        for (int slot = 0; slot < 27; slot++)
            this.addSlotToContainer(new Slot(player, slot + 9, 8 + slot % 9 * 18, 84 + slot / 9 * 18));
        for (int slot = 0; slot < 9; slot++) this.addSlotToContainer(new Slot(player, slot, 8 + slot * 18, 142));
        this.addSlotToContainer(new Slot(this.result, 0, 134, 35) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return false;
            }
        });
    }

    public boolean isDisabled(int slot) {
        return slot >= 0 && slot < SIZE && this.crafter.isDisabled(slot);
    }

    public boolean isPowered() {
        return this.crafter.isTriggered();
    }

    private boolean getState(int id) {
        return id == TRIGGERED ? this.crafter.isTriggered() : this.crafter.isDisabled(id);
    }

    @Override
    public void addCraftingToCrafters(ICrafting player) {
        super.addCraftingToCrafters(player);
        for (int id = 0; id < this.sent.length; id++) player.sendProgressBarUpdate(this, id, this.getState(id) ? 1 : 0);
    }

    @Override
    public void detectAndSendChanges() {
        this.result.setInventorySlotContents(0, this.crafter.findResult());
        super.detectAndSendChanges();
        for (int id = 0; id < this.sent.length; id++) {
            boolean state = this.getState(id);
            if (this.sent[id] == state) continue;
            this.sent[id] = state;
            for (Object player : this.crafters) ((ICrafting) player).sendProgressBarUpdate(this, id, state ? 1 : 0);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        if (id == TRIGGERED) this.crafter.receiveTriggered(value != 0);
        else if (id >= 0 && id < SIZE) this.crafter.receiveDisabled(id, value != 0);
    }

    /** Whether the click closes or opens a place. */
    public boolean isToggle(int slot, int button, int mode, EntityPlayer player) {
        if (slot < 0 || slot >= SIZE || this.crafter.getStackInSlot(slot) != null) return false;
        if (mode == PICKUP) return this.isDisabled(slot) || player.inventory.getItemStack() == null;
        return mode == SWAP && this.isDisabled(slot)
            && button >= 0
            && button < 9
            && player.inventory.getStackInSlot(button) != null;
    }

    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        if (this.isToggle(slot, button, mode, player)) this.crafter.setDisabled(slot, !this.isDisabled(slot));
        return super.slotClick(slot, button, mode, player);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.crafter.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (index >= INVENTORY_END || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index < SIZE) {
            if (!this.mergeItemStack(stack, SIZE, INVENTORY_END, true)) return null;
        } else if (!this.mergeIntoGrid(stack)) return null;
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (stack.stackSize == before.stackSize) return null;
        slot.onPickupFromSlot(player, stack);
        return before;
    }

    /** Vanilla does not ask the slots whether they take the item. */
    private boolean mergeIntoGrid(ItemStack stack) {
        boolean merged = false;
        for (int slot = 0; slot < SIZE && stack.stackSize > 0; slot++)
            if (this.crafter.getStackInSlot(slot) != null) merged |= this.mergeItemStack(stack, slot, slot + 1, false);
        for (int slot = 0; slot < SIZE && stack.stackSize > 0; slot++)
            if (!this.isDisabled(slot)) merged |= this.mergeItemStack(stack, slot, slot + 1, false);
        return merged;
    }
}
