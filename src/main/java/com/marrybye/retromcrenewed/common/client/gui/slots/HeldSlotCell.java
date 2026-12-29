package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.IconText;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.common.slots.ClickGoal;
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
    /** What the empty place is kept for, or null. */
    private final ItemStack kept;

    private HeldSlotCell(Slot slot, Slot holder, ItemStack example, ItemStack kept) {
        super(slot);
        this.holder = holder;
        this.example = kept == null ? example : kept;
        this.kept = kept;
    }

    /** @param holder a slot that the server knows, with an item that holds others */
    static List<SlotCell> create(Slot holder, int first, int count, Layout layout) {
        IItemWithSlots item = (IItemWithSlots) holder.getStack()
            .getItem();
        List<ItemStack> contents = item.getContents(holder.getStack());
        List<SlotCell> cells = new ArrayList<>();
        for (int i = 0; i < count && first + i < contents.size(); i++) {
            Slot shown = new ContentSlot(first + i, contents.get(first + i), layout.getX(i), layout.getY(i));
            ItemStack kept = item.getKept(holder.getStack(), first + i);
            cells.add(new HeldSlotCell(shown, holder, item.getExample(), kept));
        }
        return cells;
    }

    int getPlace() {
        return this.slot.getSlotIndex();
    }

    void click(GuiContainer gui, int button, ClickGoal goal) {
        RealSlots.run(gui, HeldSlotAction.click(this.holder, getPlace(), button, InventoryTabs.getGoal(gui, goal)));
    }

    void drop(GuiContainer gui, boolean isAll) {
        RealSlots.drop(gui, this.holder, getPlace(), isAll);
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
    protected String getTooltip(int x, int y) {
        if (this.kept == null || !isOver(x, y)) return null;
        return StatCollector.translateToLocalFormatted(
            "gui.retromcrenewed.slot.kept",
            this.kept.getDisplayName(),
            InputModeManager.isGamepadMode() ? IconText.gamepad(GamepadButton.NORTH) : IconText.mouse(1));
    }

    @Override
    protected boolean click(GuiContainer gui, int x, int y, int button) {
        if (!isOver(x, y)) return false;
        if (button <= 1) click(
            gui,
            button,
            StowKey.isHeld() ? ClickGoal.INVENTORY : GuiScreen.isShiftKeyDown() ? ClickGoal.HOTBAR : ClickGoal.MOUSE);
        return true;
    }
}
