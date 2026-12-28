package com.marrybye.retromcrenewed.common.client.gui.slots;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlHints;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlIcon;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiContainerInvoker;

/** Throws the item below the mouse on the ground, out of slots and out of items that hold others. */
public final class SlotDrop {

    private static final int THROW = 4;

    private SlotDrop() {}

    private static KeyBinding getKey() {
        return Minecraft.getMinecraft().gameSettings.keyBindDrop;
    }

    /** @return whether the key has done something */
    public static boolean onKey(GuiContainer gui, int key) {
        return KeyBindingExt.matches(getKey(), key) && drop(gui, GuiScreen.isCtrlKeyDown());
    }

    /** @param isAll the whole stack and not one of it */
    public static boolean drop(GuiContainer gui, boolean isAll) {
        if (Minecraft.getMinecraft().thePlayer.inventory.getItemStack() != null) return false;
        SlotCell cell = SlotHints.findCell(gui);
        if (cell instanceof HeldSlotCell held) {
            held.drop(gui, isAll);
            return true;
        }
        GuiContainerInvoker slots = (GuiContainerInvoker) gui;
        Slot slot = slots.common$findSlot(Cursors.mouseX(), Cursors.mouseY());
        if (slot == null || !slot.getHasStack()) return false;
        slots.common$click(slot, slot.slotNumber, isAll ? 1 : 0, THROW);
        return true;
    }

    public static void describe(Slot slot, ControlHints hints) {
        if (!SlotHints.isInItem(slot) && !slot.canTakeStack(Minecraft.getMinecraft().thePlayer)) return;
        String one = StatCollector.translateToLocal("retromcrenewed.inventory.hint.drop");
        String all = StatCollector.translateToLocal("retromcrenewed.inventory.hint.drop_all");
        boolean isStack = slot.getStack().stackSize > 1;
        hints.key(getKey(), one);
        hints.gamepad(GamepadAction.SLOT_DROP, one);
        if (!isStack) return;
        if (!InputModeManager.isGamepadMode() && getKey().getKeyCode() != 0)
            hints.add(all, ControlIcon.key(KeyModifier.CONTROL.prefix()), ControlIcon.key(getKey().getKeyCode()));
        hints.gamepad(GamepadAction.SLOT_DROP_ALL, all);
    }
}
