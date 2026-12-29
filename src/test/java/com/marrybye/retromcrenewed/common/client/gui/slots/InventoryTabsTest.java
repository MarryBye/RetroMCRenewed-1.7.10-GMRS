package com.marrybye.retromcrenewed.common.client.gui.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

public class InventoryTabsTest {

    private static List<int[]> grid(int left, int top, int columns) {
        List<int[]> slots = new ArrayList<>();
        for (int i = 0; i < 27; i++) slots.add(new int[] { left + i % columns * 18, top + i / columns * 18 });
        return slots;
    }

    private static StorageTabsLayout find(int[]... taken) {
        return StorageTabsLayout.find(grid(8, 84, 9), Arrays.asList(taken), 63, 176);
    }

    @Test
    public void buttonsAreAboveTheInventoryOfAnyScreen() {
        StorageTabsLayout own = find();
        assertEquals(7, own.left);
        assertEquals(83, own.top);
        assertEquals(70, own.barTop);
        assertEquals(169, own.barRight);
        assertEquals(173, own.scrollLeft);
        StorageTabsLayout big = StorageTabsLayout.find(grid(44, 174, 9), Collections.emptyList(), 63, 248);
        assertEquals(160, big.barTop);
        assertEquals(205, big.barRight);
    }

    @Test
    public void buttonsMakeRoomForWhatIsThere() {
        assertEquals("left of a slot", 120, find(new int[] { 120, 60, 18, 18 }).barRight);
        assertEquals("nothing is in the way there", 169, find(new int[] { 120, 40, 18, 18 }).barRight);
        assertEquals("beside the window", 176 + 2 + 63, find(new int[] { 0, 66, 176, 14 }).barRight);
    }

    @Test
    public void onlyWholeInventoriesHaveTabs() {
        assertNull(StorageTabsLayout.find(grid(8, 84, 3), Collections.emptyList(), 63, 176));
        assertNull(StorageTabsLayout.find(grid(8, 84, 9).subList(0, 20), Collections.emptyList(), 63, 176));
    }

    @Test
    public void allSlotsAreInThePlaceOfTheInventory() {
        int[][] storages = { { 1, 1 }, { 3, 3 }, { 6, 6 }, { 9, 9 }, { 9, 3 }, { 12, 6 }, { 15, 5 }, { 18, 9 },
            { 24, 8 }, { 27, 9 } };
        for (StorageTabsLayout layout : new StorageTabsLayout[] { StorageTabsLayout.CREATIVE, find() })
            for (int[] storage : storages) {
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
        HeldSlotCell.Layout slots = find().center(3, 3);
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
