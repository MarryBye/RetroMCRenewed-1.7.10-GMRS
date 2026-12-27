package com.marrybye.retromcrenewed.common.client.gui.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class InventoryTabsTest {

    @Test
    public void allSlotsAreInThePlaceOfTheInventory() {
        int[][] storages = { { 1, 1 }, { 3, 3 }, { 6, 6 }, { 9, 9 }, { 9, 3 }, { 12, 6 }, { 15, 5 }, { 18, 9 },
            { 24, 8 }, { 27, 9 } };
        for (StorageTabsLayout layout : StorageTabsLayout.values()) for (int[] storage : storages) {
            HeldSlotCell.Layout slots = layout.center(storage[0], storage[1]);
            Set<String> places = new HashSet<>();
            for (int i = 0; i < storage[0]; i++) {
                int x = slots.getX(i);
                int y = slots.getY(i);
                assertTrue(x > layout.left && x + 16 < layout.left + layout.width + 1);
                assertTrue(y > layout.top && y + 16 < layout.top + layout.height + 1);
                assertTrue(places.add(x + "," + y));
            }
        }
    }

    @Test
    public void fewSlotsAreInTheMiddle() {
        HeldSlotCell.Layout slots = StorageTabsLayout.SURVIVAL.center(3, 3);
        assertEquals(62, slots.getX(0));
        assertEquals(98, slots.getX(2));
        assertEquals(102, slots.getY(0));
    }

    @Test
    public void everyRowAndTabCanBeReached() {
        assertEquals(0, StorageTabsLayout.countHiddenRows(27));
        assertEquals(1, StorageTabsLayout.countHiddenRows(28));
        assertEquals(5, StorageTabsLayout.countHiddenRows(72));
        assertEquals(5, StorageTabsLayout.countShownTabs(5));
        assertEquals(4, StorageTabsLayout.countShownTabs(6));
        assertEquals(0, StorageTabsLayout.clampFirstTab(2, 5));
        assertEquals(0, StorageTabsLayout.clampFirstTab(-1, 7));
        assertEquals(3, StorageTabsLayout.clampFirstTab(10, 7));
    }
}
