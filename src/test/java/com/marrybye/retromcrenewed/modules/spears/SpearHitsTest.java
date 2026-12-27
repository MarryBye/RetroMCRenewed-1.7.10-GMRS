package com.marrybye.retromcrenewed.modules.spears;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import org.junit.Test;

public class SpearHitsTest {

    private static final double MAX = 4.5D;

    /** Someone as wide as a zombie in front of the eyes, whose middle is that far away. */
    private static boolean hits(double distance, boolean charges) {
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(distance - 0.3D, -1.6D, -0.3D, distance + 0.3D, 0.2D, 0.3D);
        Vec3 from = Vec3.createVectorHelper(SpearHits.getMinReach(true, charges), 0, 0);
        return SpearHits.crosses(box, from, Vec3.createVectorHelper(MAX, 0, 0));
    }

    @Test
    public void stabsHitWhoeverIsClose() {
        for (double distance : new double[] { 0, 0.6D, 1, 1.5D, 2, 3, 4.5D })
            assertTrue("at " + distance, hits(distance, false));
        assertFalse(hits(5, false));
    }

    @Test
    public void chargesKeepTheReachOfModernSpears() {
        assertFalse(hits(1, true));
        assertTrue(hits(2, true));
        assertEquals(2, SpearHits.getMinReach(true, true), 0);
        assertEquals(1, SpearHits.getMinReach(false, true), 0);
    }
}
