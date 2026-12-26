package com.marrybye.retromcrenewed.modules.inventory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.Slot;

import org.junit.Test;

public class SortingTest {

    private static class SlotGhostItem extends Slot {

        SlotGhostItem() {
            super(null, 0, 0, 0);
        }
    }

    private static class FilterSlot extends SlotGhostItem {
    }

    @Test
    public void onlySlotsThatTouchAreSortedTogether() {
        List<Slot> slots = new ArrayList<>();
        // An input, two rows of storage and a column of upgrades.
        slots.add(new Slot(null, 0, 8, 10));
        for (int i = 0; i < 18; i++) slots.add(new Slot(null, i + 1, 8 + i % 9 * 18, 40 + i / 9 * 18));
        for (int i = 0; i < 4; i++) slots.add(new Slot(null, i + 19, 190, 10 + i * 18));
        assertEquals(slots.subList(1, 19), Sorting.getField(slots, slots.get(7)));
        assertEquals(slots.subList(0, 1), Sorting.getField(slots, slots.get(0)));
        assertEquals(slots.subList(19, 23), Sorting.getField(slots, slots.get(21)));
    }

    @Test
    public void slotsWithoutPlacesOnTheServerStayTogether() {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) slots.add(new Slot(null, i, 0, 0));
        assertEquals(slots, Sorting.getField(slots, slots.get(4)));
    }

    @Test
    public void slotsThatOnlyShowItemsAreKnownByTheirNames() {
        assertTrue(SlotKinds.isFake(SlotGhostItem.class));
        assertTrue(SlotKinds.isFake(FilterSlot.class));
        assertFalse(SlotKinds.isFake(Slot.class));
    }
}
