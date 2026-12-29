package com.marrybye.retromcrenewed.common.block;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.util.AxisAlignedBB;

import org.junit.Test;

public class CenterSupportTest {

    private static final int X = -30;
    private static final int Y = 64;
    private static final int Z = 1000;

    private static AxisAlignedBB box(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        return AxisAlignedBB
            .getBoundingBox(X + fromX / 16, Y + fromY / 16, Z + fromZ / 16, X + toX / 16, Y + toY / 16, Z + toZ / 16);
    }

    private static boolean carriesBelow(AxisAlignedBB... boxes) {
        return CenterSupport.coversCenter(Arrays.asList(boxes), X, Y, Z);
    }

    private static boolean carriesAbove(AxisAlignedBB... boxes) {
        return CenterSupport.coversCenter(Arrays.asList(boxes), X, Y + 1, Z);
    }

    @Test
    public void chainsCarryOnlyAlongTheirAxis() {
        AxisAlignedBB upright = box(6.5, 0, 6.5, 9.5, 16, 9.5);
        assertTrue(carriesBelow(upright));
        assertTrue(carriesAbove(upright));
        assertFalse(carriesBelow(box(0, 6.5, 6.5, 16, 9.5, 9.5)));
    }

    @Test
    public void slabsCarryOnTheSideThatTheyTouch() {
        AxisAlignedBB lower = box(0, 0, 0, 16, 8, 16);
        assertTrue(carriesBelow(lower));
        assertFalse(carriesAbove(lower));
        AxisAlignedBB upper = box(0, 8, 0, 16, 16, 16);
        assertFalse(carriesBelow(upper));
        assertTrue(carriesAbove(upper));
    }

    @Test
    public void stairsCarryBelowTheirFullHalf() {
        assertTrue(carriesBelow(box(0, 0, 0, 16, 8, 16), box(8, 8, 0, 16, 16, 16)));
        // Upside down only one half of the lower face is there.
        assertFalse(carriesBelow(box(0, 8, 0, 16, 16, 16), box(8, 0, 0, 16, 8, 16)));
    }

    @Test
    public void boxesCoverTheMiddleTogether() {
        assertTrue(carriesBelow(box(0, 0, 0, 8, 16, 16), box(8, 0, 0, 16, 16, 16)));
        assertFalse(carriesBelow(box(0, 0, 0, 8, 16, 16), box(8, 0, 8, 16, 16, 16)));
    }

    @Test
    public void blocksWithoutBoxesCarryNothing() {
        assertFalse(CenterSupport.coversCenter(Collections.emptyList(), X, Y, Z));
    }
}
