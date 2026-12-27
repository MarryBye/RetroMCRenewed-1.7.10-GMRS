package com.marrybye.retromcrenewed.common.client.gui.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;

public class InventoryTabsTest {

    @Test
    public void layoutFitsAllAccessorySizesInsideMainInventoryAreaWithoutOverlap() {
        int[][] cases = { { 1, 1 }, { 3, 3 }, { 6, 6 }, { 9, 3 }, { 12, 4 }, { 15, 5 }, { 18, 6 }, { 24, 8 },
            { 27, 9 } };
        for (int[] spec : cases) {
            int count = spec[0];
            int cols = spec[1];
            int[][] coords = InventoryTabs.layout(count, cols);
            assertEquals("Expected exact slot count for " + count, count, coords.length);
            Set<String> seen = new HashSet<>();
            for (int[] pt : coords) {
                int x = pt[0];
                int y = pt[1];
                assertTrue("Slot x out of left bound: " + x, x >= InventoryTabs.AREA_LEFT);
                assertTrue(
                    "Slot x out of right bound: " + x,
                    x + 16 <= InventoryTabs.AREA_LEFT + InventoryTabs.AREA_WIDTH);
                assertTrue("Slot y out of top bound: " + y, y >= InventoryTabs.AREA_TOP);
                assertTrue(
                    "Slot y out of bottom bound: " + y,
                    y + 16 <= InventoryTabs.AREA_TOP + InventoryTabs.AREA_HEIGHT);
                assertTrue("Duplicate slot coordinate: " + x + "," + y, seen.add(x + "," + y));
            }
        }
    }

    @Test
    public void layoutCentersSingleRowAccessories() {
        int[][] bundle = InventoryTabs.layout(3, 3);
        // 3 slots = 54px wide inside 162px -> (162-54)/2 = 54 -> AREA_LEFT(7) + 54 + 1 = 62
        assertEquals(62, bundle[0][0]);
        assertEquals(80, bundle[1][0]);
        assertEquals(98, bundle[2][0]);
        // 1 row = 18px tall inside 54px -> (54-18)/2 = 18 -> AREA_TOP(83) + 18 + 1 = 102
        assertEquals(102, bundle[0][1]);
    }

    @Test
    public void paginationClampsHorizontalAndVerticalScrollOffsets() {
        // Up to 5 tabs fit without overflow; > 5 tabs show 4 buttons + < > arrows
        assertEquals(0, InventoryTabs.clampScroll(-3, 5));
        assertEquals(0, InventoryTabs.clampScroll(2, 5));
        assertEquals(0, InventoryTabs.clampScroll(-1, 7));
        assertEquals(3, InventoryTabs.clampScroll(3, 7));
        assertEquals(3, InventoryTabs.clampScroll(10, 7));

        // Vertical row scrolling: 27 slots = 3 rows (0 scroll), each extra tier adds +1 row
        assertEquals(0, InventoryTabs.maxRowScroll(3));
        assertEquals(0, InventoryTabs.maxRowScroll(27));
        assertEquals(1, InventoryTabs.maxRowScroll(36));
        assertEquals(2, InventoryTabs.maxRowScroll(45));
        assertEquals(3, InventoryTabs.maxRowScroll(54));
        assertEquals(4, InventoryTabs.maxRowScroll(63));
        assertEquals(5, InventoryTabs.maxRowScroll(72));
    }

    @Test
    public void interactiveCursorsMatchButtonAndScrollbarStates() {
        assertEquals(CursorType.POINTING_HAND, InventoryTabs.cursorForButton(true));
        assertEquals(CursorType.NOT_ALLOWED, InventoryTabs.cursorForButton(false));
        assertEquals(CursorType.POINTING_HAND, InventoryTabs.cursorForScrollbar(false));
        assertEquals(CursorType.RESIZE_NS, InventoryTabs.cursorForScrollbar(true));
    }

    @Test
    public void creativeGeometryFitsAllSlotsInsideCreativeSurvivalArea() {
        InventoryTabs.Geometry geo = InventoryTabs.CREATIVE_GEO;
        int[][] coords = InventoryTabs.layout(27, 9, geo);
        assertEquals(27, coords.length);
        for (int[] pt : coords) {
            assertTrue(pt[0] >= geo.areaLeft && pt[0] + 16 <= geo.areaLeft + InventoryTabs.AREA_WIDTH);
            assertTrue(pt[1] >= geo.areaTop && pt[1] + 16 <= geo.areaTop + InventoryTabs.AREA_HEIGHT);
        }
    }
}
