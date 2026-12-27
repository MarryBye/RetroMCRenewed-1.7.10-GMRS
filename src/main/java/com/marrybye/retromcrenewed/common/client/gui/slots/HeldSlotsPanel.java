package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;

/**
 * The slots of a bundle, a quiver or a satchel. They open to the right; in another panel towards its middle, so that
 * the mouse reaches the slots further out without crossing them.
 */
public final class HeldSlotsPanel implements SlotPanels.Source {

    @Override
    public List<SlotCell> open(GuiContainer gui, Slot slot, Slot below) {
        ItemStack stack = slot.getStack();
        if (stack == null || !(stack.getItem() instanceof IItemWithSlots item)) return null;
        Slot real = RealSlots.find(gui, slot);
        if (real == null || HeldSlots.getHolder(real) == null) return null;
        int count = item.getContents(real.getStack())
            .size();
        int left = ((SlotPanels.Screen) gui).common$getLeft() + slot.xDisplayPosition;
        // As many as the wider side of a small screen has room for.
        int room = Math.max(left, gui.width - left - SlotCell.SIZE) / SlotCell.SIZE;
        int most = Math.max(1, Math.min(item.getColumns(real.getStack()), room));
        int width = SlotCell.SIZE * Math.min(most, count);
        boolean opensLeft = below != null && slot.xDisplayPosition > below.xDisplayPosition;
        if (opensLeft ? left < width : left + SlotCell.SIZE + width > gui.width) opensLeft = !opensLeft;
        int direction = opensLeft ? -SlotCell.SIZE : SlotCell.SIZE;
        List<SlotCell> cells = HeldSlotCell.create(real, 0, count, new HeldSlotCell.Layout() {

            @Override
            public int getX(int index) {
                return slot.xDisplayPosition + direction * (1 + index % most);
            }

            @Override
            public int getY(int index) {
                return slot.yDisplayPosition + SlotCell.SIZE * (index / most);
            }
        });
        cells.add(0, new SlotCell(slot));
        return cells;
    }
}
