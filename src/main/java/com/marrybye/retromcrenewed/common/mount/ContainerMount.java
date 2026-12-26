package com.marrybye.retromcrenewed.common.mount;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The inventory of a horse of 1.7.10, and beside it on the right the slots of the chest. */
public final class ContainerMount extends Container {

    public static final int WINDOW_WIDTH = 176;
    /** Between the two windows. */
    public static final int GAP = 2;
    public static final int BORDER = 7;
    private static final int SLOT = 18;
    private static final int GEAR = 0;
    private static final int CHEST = 1;
    private static final int FIRST_ITEM = 2;
    /** A screen is at least 320 wide and 240 high. */
    private static final int MAX_ROWS = 10;
    /** Slots that the chest does not have. */
    private static final int OUTSIDE = -10000;

    public final EntityLivingBase mount;
    private final MountChest chest;
    private final int firstOfPlayer;
    private int shownSlots = -1;

    public ContainerMount(InventoryPlayer player, EntityLivingBase mount) {
        this.mount = mount;
        IChestMount owner = (IChestMount) mount;
        this.chest = owner.getMountChest();
        this.addSlotToContainer(new GearSlot(owner));
        this.addSlotToContainer(new ChestSlot(this.chest, 8, 36));
        for (int slot = 1; slot < this.chest.getSizeInventory(); slot++)
            this.addSlotToContainer(new ItemSlot(this.chest, slot, OUTSIDE, OUTSIDE));
        this.firstOfPlayer = this.inventorySlots.size();
        for (int i = 0; i < 27; i++)
            this.addSlotToContainer(new Slot(player, i + 9, 8 + i % 9 * SLOT, 84 + i / 9 * SLOT));
        for (int i = 0; i < 9; i++) this.addSlotToContainer(new Slot(player, i, 8 + i * SLOT, 142));
        this.arrange();
    }

    /** Places the slots of the chest that is there now. Whether something has changed. */
    public boolean arrange() {
        int slots = this.chest.getSlots();
        if (slots == this.shownSlots) return false;
        this.shownSlots = slots;
        int columns = this.getColumns();
        for (int i = 0; i < this.chest.getSizeInventory() - 1; i++) {
            Slot slot = this.getSlot(FIRST_ITEM + i);
            slot.xDisplayPosition = i < slots ? WINDOW_WIDTH + GAP + BORDER + 1 + i % columns * SLOT : OUTSIDE;
            slot.yDisplayPosition = i < slots ? BORDER + 1 + i / columns * SLOT : OUTSIDE;
        }
        return true;
    }

    public int getSlots() {
        return this.shownSlots;
    }

    /** The fewest that fill every row, but no narrow strip. */
    private int getColumns() {
        int columns = 3;
        while (this.shownSlots % columns != 0 || this.shownSlots / columns > MAX_ROWS) columns++;
        return columns;
    }

    /** Of the window beside, 0 without a chest. */
    public int getChestWidth() {
        return this.shownSlots == 0 ? 0 : 2 * BORDER + this.getColumns() * SLOT;
    }

    public int getChestHeight() {
        return this.shownSlots == 0 ? 0 : 2 * BORDER + this.shownSlots / this.getColumns() * SLOT;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.chest.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = this.getSlot(index);
        if (!slot.getHasStack() || !slot.canTakeStack(player)) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index < this.firstOfPlayer) {
            if (!this.mergeItemStack(stack, this.firstOfPlayer, this.inventorySlots.size(), true)) return null;
        } else if (!this.wear(GEAR, stack) && !this.wear(CHEST, stack)
            && !this.mergeItemStack(stack, FIRST_ITEM, FIRST_ITEM + this.chest.getSlots(), false)) return null;
        slot.putStack(stack.stackSize == 0 ? null : stack);
        return before;
    }

    private boolean wear(int index, ItemStack stack) {
        Slot slot = this.getSlot(index);
        if (slot.getHasStack() || !slot.isItemValid(stack)) return false;
        slot.putStack(stack.splitStack(1));
        return true;
    }

    /** The saddle or harness, which the animal keeps in its own way. */
    public static final class GearSlot extends Slot {

        public final IChestMount owner;

        GearSlot(IChestMount owner) {
            super(new InventoryBasic("", false, 1), 0, 8, 18);
            this.owner = owner;
        }

        @Override
        public ItemStack getStack() {
            return this.owner.getGear();
        }

        @Override
        public void putStack(ItemStack stack) {
            this.owner.setGear(stack);
        }

        @Override
        public ItemStack decrStackSize(int count) {
            ItemStack stack = this.getStack();
            this.putStack(null);
            return stack;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return this.owner.isGear(stack);
        }

        @Override
        public boolean canTakeStack(EntityPlayer player) {
            return this.owner.canTakeGear();
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }

    /** It stays until it is empty. */
    public static final class ChestSlot extends Slot {

        public ChestSlot(MountChest chest, int x, int y) {
            super(chest, MountChest.CHEST, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return this.inventory.isItemValidForSlot(MountChest.CHEST, stack);
        }

        @Override
        public boolean canTakeStack(EntityPlayer player) {
            return !((MountChest) this.inventory).hasContent();
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }

    /** Is not there while the chest is smaller. */
    public static final class ItemSlot extends Slot {

        public ItemSlot(MountChest chest, int slot, int x, int y) {
            super(chest, slot, x, y);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public boolean func_111238_b() {
            return this.getSlotIndex() <= ((MountChest) this.inventory).getSlots();
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return this.inventory.isItemValidForSlot(this.getSlotIndex(), stack);
        }
    }
}
