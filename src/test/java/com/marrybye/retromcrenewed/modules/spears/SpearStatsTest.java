package com.marrybye.retromcrenewed.modules.spears;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SpearStatsTest {

    private final SpearStats iron = new SpearStats(0.95F, 0.95F, 0.6F, 2.5F, 11, 6.75F, 5.1F, 11.25F, 4.6F);

    @Test
    public void timesAreTicks() {
        assertEquals(19, this.iron.getSwingTicks());
        assertEquals(12, this.iron.delay);
        assertEquals(12 + 225, this.iron.getChargeTicks());
    }

    @Test
    public void slowerChargesDoLess() {
        assertTrue(this.iron.dismounts(50, 11, 1));
        assertFalse(this.iron.dismounts(51, 11, 1));
        assertFalse(this.iron.dismounts(10, 6, 1));
        assertTrue(this.iron.knocksBack(100, 6, 1));
        assertTrue(this.iron.hurts(200, 4.7D, 1));
        assertFalse(this.iron.hurts(200, 4, 1));
        assertTrue("mobs are slower", this.iron.hurts(200, 1, 0.2D));
    }
}
