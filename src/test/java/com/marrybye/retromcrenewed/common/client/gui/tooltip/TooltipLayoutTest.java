package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;

import org.junit.Test;

public class TooltipLayoutTest {

    private static final int WIDTH = 427;
    private static final int HEIGHT = 240;
    private static final Rectangle SCREEN = new Rectangle(0, 0, WIDTH, HEIGHT);

    private static TooltipLayout at(int x, int y, boolean prefersLeft) {
        return new TooltipLayout(WIDTH, HEIGHT, x, y, prefersLeft);
    }

    @Test
    public void lettersStaySharpWherePossible() {
        assertEquals(2 / 3F, TooltipLayout.getSize(62, 3), 0.001F);
        assertEquals(0.62F, TooltipLayout.getSize(62, 4), 0.001F);
        assertEquals(1, TooltipLayout.getSize(100, 2), 0);
    }

    @Test
    public void lettersAreNeverSmallerThanPixels() {
        assertEquals(1, TooltipLayout.getSize(62, 1), 0);
        assertEquals(0.5F, TooltipLayout.getSize(40, 2), 0);
    }

    @Test
    public void nothingLeavesTheScreenOrCoversTheMouseAnywhere() {
        for (int x = 0; x < WIDTH; x += 7) for (int y = 0; y < HEIGHT; y += 7) {
            TooltipLayout layout = at(x, y, x % 2 == 0);
            Rectangle first = layout.placeFirst(layout.getWidest(), 90);
            assertTrue(SCREEN.contains(first));
            assertFalse(first.contains(x, y));
            Rectangle second = layout.placeNext(80, 60);
            Rectangle third = layout.placeNext(70, 40);
            assertNotNull(second);
            assertTrue(SCREEN.contains(second));
            assertFalse(second.contains(x, y) || second.intersects(first));
            if (third != null) assertFalse(third.intersects(first) || third.intersects(second));
        }
    }

    @Test
    public void theSideWithRoomIsTaken() {
        assertTrue(at(20, 100, false).placeFirst(100, 40).x > 20);
        assertTrue(at(400, 100, false).placeFirst(100, 40).x < 300);
        assertTrue(at(200, 100, true).placeFirst(100, 40).x < 100);
    }

    @Test
    public void whatBelongsToItIsAwayFromTheMouse() {
        TooltipLayout right = at(50, 100, false);
        Rectangle first = right.placeFirst(100, 40);
        assertTrue(right.placeNext(60, 30).x >= first.x + first.width);
        TooltipLayout left = at(380, 100, false);
        first = left.placeFirst(100, 40);
        assertTrue(left.placeNext(60, 30).x + 60 <= first.x);
    }

    @Test
    public void withoutRoomThereIsNoPlace() {
        TooltipLayout layout = at(200, 100, false);
        layout.placeFirst(100, HEIGHT - 4);
        assertNull(layout.placeNext(300, 100));
    }

    @Test
    public void scrollingStopsAtTheEnds() {
        TooltipScroll scroll = new TooltipScroll();
        assertEquals(0, scroll.update("a", 300, 200));
        scroll.scroll(-1);
        assertEquals(20, scroll.update("a", 300, 200));
        scroll.scroll(-100);
        assertEquals(100, scroll.update("a", 300, 200));
        scroll.scroll(100);
        assertEquals(0, scroll.update("a", 300, 200));
        scroll.scroll(-1);
        assertEquals("another tooltip begins at its top", 0, scroll.update("b", 300, 200));
        assertEquals(0, scroll.update("b", 100, 200));
        assertFalse(scroll.isNeeded());
    }
}
