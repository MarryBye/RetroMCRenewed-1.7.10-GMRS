package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadBinding;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiContainerInvoker;

/** What can be done with the item below the mouse. Every module says what it adds to it. */
public final class SlotHints {

    /** The lines for one item, in the words of the device that the player uses. */
    public static final class Lines {

        private final List<String> lines = new ArrayList<>();

        private void add(String control, String action) {
            this.lines.add(control + " → " + action);
        }

        /** A click with Shift, which the game itself does not let change. */
        public void shiftClick(String action) {
            if (!InputModeManager.isGamepadMode())
                add(KeyModifier.SHIFT.formatWithLabel(KeyModifier.getKeyName(LEFT)), action);
        }

        /** A click while the key is held; nothing if it has none. */
        public void click(KeyBinding key, String action) {
            if (!InputModeManager.isGamepadMode() && key.getKeyCode() != 0)
                add(KeyBindingExt.displayName(key) + " + " + KeyModifier.getKeyName(LEFT), action);
        }

        /** As the player has set it; nothing if it has no button. */
        public void gamepad(GamepadAction button, String action) {
            GamepadBinding binding = GamepadConfig.binding(button);
            if (InputModeManager.isGamepadMode() && !binding.isUnbound())
                add(binding.format(InputModeManager.activeStyle()), action);
        }

        /** As the player has set it; nothing if it has no key. */
        public void key(KeyBinding key, String action) {
            if (!InputModeManager.isGamepadMode() && key.getKeyCode() != 0) add(KeyBindingExt.displayName(key), action);
        }

        public List<String> get() {
            return this.lines;
        }
    }

    public interface Source {

        /** @param slot with an item in it */
        void describe(GuiContainer gui, Slot slot, Lines lines);
    }

    /** The number that keys give to the left button of the mouse. */
    private static final int LEFT = -100;
    private static final List<Source> SOURCES = new ArrayList<>();

    private SlotHints() {}

    public static void add(Source source) {
        SOURCES.add(source);
    }

    /** The slot at the mouse, also one of a storage or a panel, or null. */
    public static Slot findSlot(GuiContainer gui) {
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int mouseX = Cursors.mouseX();
        int mouseY = Cursors.mouseY();
        int x = mouseX - window.common$getLeft();
        int y = mouseY - window.common$getTop();
        List<SlotCell> cells = SlotPanels.covers(gui, x, y) ? SlotPanels.getCells(gui) : InventoryTabs.getCells(gui);
        for (SlotCell cell : cells) if (cell.isOver(x, y)) return cell.slot;
        return ((GuiContainerInvoker) gui).common$findSlot(mouseX, mouseY);
    }

    /** Whether the slot belongs to an item that holds others. */
    public static boolean isInItem(Slot slot) {
        return slot instanceof HeldSlotCell.ContentSlot;
    }

    /** Whether the described item is that of the slot. An item in another one is read anew every time. */
    public static boolean shows(Slot slot, ItemStack stack) {
        return isInItem(slot) ? ItemStack.areItemStacksEqual(slot.getStack(), stack) : slot.getStack() == stack;
    }

    public static List<String> describe(GuiContainer gui, Slot slot) {
        Lines lines = new Lines();
        for (Source source : SOURCES) source.describe(gui, slot, lines);
        return lines.get();
    }
}
