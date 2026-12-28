package com.marrybye.retromcrenewed.modules.nature.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ScopeTest {

    /** Around the picture everything is black, so it must never vanish, whatever the clock says. */
    @Test
    public void thePictureStaysAHole() {
        ScopeFrame frame = new ScopeFrame();
        long[] times = { 0, -5, Long.MAX_VALUE, Long.MIN_VALUE, 7, -9_000_000_000_000L, 9_000_000_000_000L, 1 };
        for (long time : times) {
            float scale = frame.update(time);
            assertTrue(time + " " + scale, scale >= 0.5F && scale <= 1.125F);
        }
    }

    @Test
    public void thePictureGrows() {
        ScopeFrame frame = new ScopeFrame();
        long now = 0;
        for (int i = 0; i < 40; i++) frame.update(now += 50_000_000);
        assertEquals(1.125F, frame.update(now), 0.001F);
        frame.reset();
        assertEquals(0.5F, frame.update(now), 0.001F);
    }

    @Test
    public void theWheelChangesTheView() {
        ScopeZoom zoom = new ScopeZoom();
        assertEquals(10, zoom.getFactor());
        assertEquals(1, zoom.getTurning(), 0.001F);
        zoom.change(1);
        assertTrue(zoom.getFieldOfView() < ScopeZoom.NORMAL);
        zoom.change(-1);
        assertEquals(ScopeZoom.NORMAL, zoom.getFieldOfView(), 0.0001F);
        for (int i = 0; i < 50; i++) zoom.change(1);
        assertEquals(ScopeZoom.NEAREST, zoom.getFieldOfView(), 0);
        for (int i = 0; i < 50; i++) zoom.change(-1);
        assertEquals(ScopeZoom.WIDEST, zoom.getFieldOfView(), 0);
        // Never faster than without a spyglass.
        assertTrue(zoom.getTurning() < 8);
        zoom.reset();
        assertEquals(10, zoom.getFactor());
    }
}
