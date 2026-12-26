package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;

/**
 * The slots of a bundle, a quiver or a satchel. They open to the right; in another panel towards its middle, so that
 * the mouse
 * reaches the slots further out without crossing them.
 */
public final class HeldSlotsPanel implements SlotPanels.Source {

    /** Shows an item that is in another one. Clicks do not go through this slot. */
    private static final class ContentSlot extends Slot {

        private final ItemStack content;

        ContentSlot(int place, ItemStack content, int x, int y) {
            super(null, place, x, y);
            this.content = content;
        }

        @Override
        public ItemStack getStack() {
            return this.content;
        }

        @Override
        public IIcon getBackgroundIconIndex() {
            return null;
        }
    }

    private static final class ContentCell extends SlotCell {

        private final Slot holder;
        private final int holderNumber;
        private final ItemStack example;

        ContentCell(Slot slot, Slot holder, int holderNumber, ItemStack example) {
            super(slot);
            this.holder = holder;
            this.holderNumber = holderNumber;
            this.example = example;
        }

        @Override
        protected void drawEmpty() {
            if (this.example != null) SlotOutline.draw(this.example, getX(), getY());
        }

        @Override
        protected ItemStack getDescribed() {
            return this.slot.getStack();
        }

        @Override
        protected boolean click(GuiContainer gui, int x, int y, int button) {
            if (!isOver(x, y)) return false;
            if (button > 1) return true;
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            boolean isQuick = GuiScreen.isShiftKeyDown();
            HeldSlots.click(player, this.holder, this.slot.getSlotIndex(), button, isQuick);
            // The creative inventory is one of the client, which tells the server what has changed.
            if (gui instanceof GuiContainerCreative) player.inventoryContainer.detectAndSendChanges();
            else HeldSlots.send(this.holderNumber, this.slot.getSlotIndex(), button, isQuick);
            return true;
        }
    }

    /** The slot that the server knows, or null for the items to choose from in the creative inventory. */
    private static Slot getReal(GuiContainer gui, Slot slot) {
        List<Slot> shown = gui.inventorySlots.inventorySlots;
        if (!(gui instanceof GuiContainerCreative creative)) return slot;
        List<Slot> slots = Minecraft.getMinecraft().thePlayer.inventoryContainer.inventorySlots;
        int index = shown.indexOf(slot);
        if (creative.func_147056_g() == CreativeTabs.tabInventory.getTabIndex())
            return index >= 0 && index < slots.size() ? slots.get(index) : null;
        InventoryPlayer inventory = Minecraft.getMinecraft().thePlayer.inventory;
        if (slot.inventory != inventory) return null;
        for (Slot own : slots) if (own.inventory == inventory && own.getSlotIndex() == slot.getSlotIndex()) return own;
        return null;
    }

    @Override
    public List<SlotCell> open(GuiContainer gui, Slot slot, Slot below) {
        ItemStack stack = slot.getStack();
        if (stack == null || !(stack.getItem() instanceof IItemWithSlots item)) return null;
        Slot real = getReal(gui, slot);
        if (real == null || HeldSlots.getHolder(real) == null) return null;
        List<ItemStack> contents = item.getContents(real.getStack());
        List<SlotCell> cells = new ArrayList<>();
        cells.add(new SlotCell(slot));
        int left = ((SlotPanels.Screen) gui).common$getLeft() + slot.xDisplayPosition;
        // As many as the wider side of a small screen has room for.
        int room = Math.max(left, gui.width - left - SlotCell.SIZE) / SlotCell.SIZE;
        int most = Math.max(1, Math.min(item.getColumns(real.getStack()), room));
        int columns = Math.min(most, contents.size());
        int width = SlotCell.SIZE * columns;
        boolean opensLeft = below != null && slot.xDisplayPosition > below.xDisplayPosition;
        if (opensLeft ? left < width : left + SlotCell.SIZE + width > gui.width) opensLeft = !opensLeft;
        int direction = opensLeft ? -SlotCell.SIZE : SlotCell.SIZE;
        for (int place = 0; place < contents.size(); place++) {
            Slot shown = new ContentSlot(
                place,
                contents.get(place),
                slot.xDisplayPosition + direction * (1 + place % most),
                slot.yDisplayPosition + SlotCell.SIZE * (place / most));
            cells.add(new ContentCell(shown, real, real.slotNumber, item.getExample()));
        }
        return cells;
    }
}
