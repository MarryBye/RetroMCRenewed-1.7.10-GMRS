package com.marrybye.retromcrenewed.modules.tweaks;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LeafDecayTest {

    @Test
    public void placedLeavesStay() {
        for (int kind = 0; kind < 4; kind++) assertEquals(kind | 4, LeafDecay.markPlaced(kind, meta -> meta & 3));
        assertEquals(6, LeafDecay.markPlaced(6, meta -> meta & 3));
    }

    @Test
    public void otherLeavesBehindTheBitAreNotChanged() {
        assertEquals(1, LeafDecay.markPlaced(1, meta -> meta & 7));
    }
}
