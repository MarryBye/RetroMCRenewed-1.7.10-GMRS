package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlHints;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiContainerInvoker;

/** What can be done with the item below the mouse. Every module says what it adds to it. */
public final class SlotHints {

    public interface Source {

        /** @param slot with an item in it */
        void describe(GuiContainer gui, Slot slot, ControlHints hints);
    }

    private static final List<Source> SOURCES = new ArrayList<>();

    private SlotHints() {}

    public static void add(Source source) {
        SOURCES.add(source);
    }

    /** The slot at the mouse, also one of a storage or a panel, or null. */
    public static Slot findSlot(GuiContainer gui) {
        SlotCell cell = findCell(gui);
        return cell != null ? cell.slot
            : ((GuiContainerInvoker) gui).common$findSlot(Cursors.mouseX(), Cursors.mouseY());
    }

    /** That of a storage or a panel at the mouse, or null. */
    static SlotCell findCell(GuiContainer gui) {
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int x = Cursors.mouseX() - window.common$getLeft();
        int y = Cursors.mouseY() - window.common$getTop();
        List<SlotCell> cells = SlotPanels.covers(gui, x, y) ? SlotPanels.getCells(gui) : InventoryTabs.getCells(gui);
        for (SlotCell cell : cells) if (cell.isOver(x, y)) return cell;
        return null;
    }

    /** Whether the slot belongs to an item that holds others. */
    public static boolean isInItem(Slot slot) {
        return slot instanceof HeldSlotCell.ContentSlot;
    }

    /** Whether the described item is that of the slot. An item in another one is read anew every time. */
    public static boolean shows(Slot slot, ItemStack stack) {
        return isInItem(slot) ? ItemStack.areItemStacksEqual(slot.getStack(), stack) : slot.getStack() == stack;
    }

    public static void describe(GuiContainer gui, Slot slot, ControlHints hints) {
        for (Source source : SOURCES) source.describe(gui, slot, hints);
    }
}
