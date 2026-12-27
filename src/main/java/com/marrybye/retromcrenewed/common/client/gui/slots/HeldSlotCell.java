package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.slots.HeldSlotAction;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;

/** One of the slots of an item that holds others. */
final class HeldSlotCell extends SlotCell {

    /** Gives the position of a slot in the window. */
    interface Layout {

        int getX(int index);

        int getY(int index);
    }

    /** Shows an item that is in another one. Clicks do not go through this slot. */
    static final class ContentSlot extends Slot {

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

    private final Slot holder;
    private final ItemStack example;

    private HeldSlotCell(Slot slot, Slot holder, ItemStack example) {
        super(slot);
        this.holder = holder;
        this.example = example;
    }

    /** @param holder a slot that the server knows, with an item that holds others */
    static List<SlotCell> create(Slot holder, int first, int count, Layout layout) {
        IItemWithSlots item = (IItemWithSlots) holder.getStack()
            .getItem();
        List<ItemStack> contents = item.getContents(holder.getStack());
        List<SlotCell> cells = new ArrayList<>();
        for (int i = 0; i < count && first + i < contents.size(); i++) {
            Slot shown = new ContentSlot(first + i, contents.get(first + i), layout.getX(i), layout.getY(i));
            cells.add(new HeldSlotCell(shown, holder, item.getExample()));
        }
        return cells;
    }

    int getPlace() {
        return this.slot.getSlotIndex();
    }

    void click(GuiContainer gui, int button, boolean isQuick) {
        RealSlots.run(gui, HeldSlotAction.click(this.holder, getPlace(), button, isQuick));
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
        if (button <= 1) click(gui, button, GuiScreen.isShiftKeyDown());
        return true;
    }
}
