package com.marrybye.retromcrenewed.common.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2DPacketOpenWindow;

/** A chest of any size. It gets more columns when its rows would not fit on the screen. */
public class ContainerWideChest extends ContainerChest {

    private static final int VANILLA_COLUMNS = 9;
    /** With more of them it is higher than 240, which a screen has at least. */
    private static final int MAX_ROWS = 7;
    private static final int SLOT = 18;
    private static final int CHEST_WINDOW = 0;

    public final int columns;
    public final int rows;

    public ContainerWideChest(IInventory player, IInventory chest) {
        super(player, chest);
        int size = chest.getSizeInventory();
        this.columns = getColumns(size);
        this.rows = (size + this.columns - 1) / this.columns;
        this.inventorySlots.clear();
        this.inventoryItemStacks.clear();
        for (int i = 0; i < size; i++) this
            .addSlotToContainer(new CheckedSlot(chest, i, 8 + i % this.columns * SLOT, SLOT + i / this.columns * SLOT));
        int left = 8 + (this.columns - VANILLA_COLUMNS) * SLOT / 2;
        int top = 31 + this.rows * SLOT;
        for (int i = 0; i < 27; i++) this.addSlotToContainer(
            new Slot(player, i + 9, left + i % VANILLA_COLUMNS * SLOT, top + i / VANILLA_COLUMNS * SLOT));
        for (int i = 0; i < 9; i++) this.addSlotToContainer(new Slot(player, i, left + i * SLOT, top + 58));
    }

    /** As in the chests of 1.7.10 as long as that fits, else the smallest number that fills all rows. */
    public static int getColumns(int size) {
        if (size % VANILLA_COLUMNS == 0 && size <= VANILLA_COLUMNS * MAX_ROWS) return VANILLA_COLUMNS;
        for (int columns = VANILLA_COLUMNS + 1; columns < size; columns++)
            if (size % columns == 0 && size <= columns * MAX_ROWS) return columns;
        return Math.max(VANILLA_COLUMNS, size);
    }

    /** Whether the screen of 1.7.10 cannot show it. */
    public static boolean isNeeded(int size) {
        return size > 54 || size % VANILLA_COLUMNS != 0;
    }

    /** Like EntityPlayerMP.displayGUIChest. The client gets the same message, and opens our screen for this size. */
    public static void open(EntityPlayer player, IInventory chest) {
        if (!(player instanceof EntityPlayerMP opener)) return;
        if (!isNeeded(chest.getSizeInventory())) {
            player.displayGUIChest(chest);
            return;
        }
        if (opener.openContainer != opener.inventoryContainer) opener.closeScreen();
        opener.getNextWindowId();
        opener.playerNetServerHandler.sendPacket(
            new S2DPacketOpenWindow(
                opener.currentWindowId,
                CHEST_WINDOW,
                chest.getInventoryName(),
                chest.getSizeInventory(),
                chest.hasCustomInventoryName()));
        opener.openContainer = new ContainerWideChest(opener.inventory, chest);
        opener.openContainer.windowId = opener.currentWindowId;
        opener.openContainer.addCraftingToCrafters(opener);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        int size = this.getLowerChestInventory()
            .getSizeInventory();
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        boolean moved = index < size ? this.mergeItemStack(stack, size, this.inventorySlots.size(), true)
            : this.getSlot(0)
                .isItemValid(stack) && this.mergeItemStack(stack, 0, size, false);
        if (!moved) return null;
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        return before;
    }

    /** Asks the chest, which the slots of 1.7.10 do not do. */
    private static final class CheckedSlot extends Slot {

        CheckedSlot(IInventory chest, int index, int x, int y) {
            super(chest, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return this.inventory.isItemValidForSlot(this.getSlotIndex(), stack);
        }
    }
}
