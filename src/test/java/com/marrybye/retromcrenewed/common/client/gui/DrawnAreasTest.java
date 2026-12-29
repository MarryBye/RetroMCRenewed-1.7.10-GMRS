package com.marrybye.retromcrenewed.common.client.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class DrawnAreasTest {

    private static final Rectangle FULL = new Rectangle(0, 0, 427, 240);
    private static final Rectangle WINDOW = new Rectangle(125, 37, 176, 166);

    private static boolean isPart(int x, int y, int width, int height) {
        return DrawnAreas.isPart(new Rectangle(x, y, width, height), WINDOW, FULL);
    }

    @Test
    public void onlyWhatSticksOutCounts() {
        assertTrue("a tab at the right", isPart(299, 50, 24, 24));
        assertTrue("a window that is drawn larger than it says", isPart(125, 37, 210, 166));
        assertFalse("inside", isPart(130, 40, 100, 100));
        assertFalse("a letter", isPart(310, 50, 8, 8));
        assertFalse("the whole screen", isPart(0, 0, 427, 240));
        assertFalse(isPart(310, 50, 0, 20));
    }

    @Test
    public void widgetsAreInsideAndSmall() {
        assertTrue("a button", DrawnAreas.isWidget(new Rectangle(140, 90, 18, 18), WINDOW));
        assertFalse("the background", DrawnAreas.isWidget(new Rectangle(125, 37, 176, 166), WINDOW));
        assertFalse("beside the window", DrawnAreas.isWidget(new Rectangle(310, 90, 18, 18), WINDOW));
    }

    @Test
    public void partsOfOnePictureAreJoined() {
        List<Rectangle> joined = DrawnAreas.join(
            Arrays.asList(
                new Rectangle(300, 40, 24, 24),
                new Rectangle(302, 42, 20, 20),
                new Rectangle(300, 80, 24, 24)));
        assertEquals(2, joined.size());
        assertTrue(joined.contains(new Rectangle(300, 40, 24, 24)));
    }

    @Test
    public void aCornerDoesNotJoin() {
        assertEquals(
            2,
            DrawnAreas.join(Arrays.asList(new Rectangle(0, 0, 100, 10), new Rectangle(95, 5, 10, 100)))
                .size());
    }
}
