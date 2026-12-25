package com.marrybye.retromcrenewed.common.client.gui.slots;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** One place of a panel: a slot of the container that is moved here, or one that only the panel knows. */
public class SlotCell {

    protected static final int SIZE = 18;

    public final Slot slot;

    public SlotCell(Slot slot) {
        this.slot = slot;
    }

    public final int getX() {
        return this.slot.xDisplayPosition;
    }

    public final int getY() {
        return this.slot.yDisplayPosition;
    }

    protected static boolean contains(int left, int top, int width, int height, int x, int y) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    /** Whether the mouse, relative to the window, points at the slot. */
    public boolean isOver(int x, int y) {
        return contains(getX() - 1, getY() - 1, SIZE, SIZE, x, y);
    }

    /** What an empty slot shows. */
    protected void drawEmpty() {}

    protected void drawFront(int mouseX, int mouseY) {}

    /** @return whether the click is done; otherwise the game handles it if the slot is one of the container */
    protected boolean click(GuiContainer gui, int x, int y, int button) {
        return false;
    }

    /** The item that is described, or null. */
    protected ItemStack getDescribed() {
        return null;
    }

    /** Text for the mouse without an item, or null. */
    protected String getTooltip(int x, int y) {
        return null;
    }

    /** The panel closes or is built again. */
    protected void release() {}
}
