package com.marrybye.retromcrenewed.common.spawn;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MobCountsTest {

    private static final int[] CAPS = { 70, 10 };

    private static void fill(MobCounts counts, int category, int amount, int chunkX) {
        for (int i = 0; i < amount; i++) counts.add(category, chunkX, 0);
    }

    @Test
    public void capOfTheWorldGrowsWithTheArea() {
        MobCounts one = new MobCounts(CAPS, new double[][] { { 0, 0 } }, 289);
        fill(one, 0, 69, 0);
        assertTrue(one.hasRoomInWorld(0));
        fill(one, 0, 1, 0);
        assertFalse(one.hasRoomInWorld(0));
        assertTrue("categories do not share a cap", one.hasRoomInWorld(1));
        MobCounts two = new MobCounts(CAPS, new double[][] { { 0, 0 }, { 5000, 0 } }, 578);
        fill(two, 0, 70, 0);
        assertTrue(two.hasRoomInWorld(0));
    }

    @Test
    public void playersFarApartHaveTheirOwnCap() {
        MobCounts counts = new MobCounts(CAPS, new double[][] { { 0, 0 }, { 5000, 0 } }, 578);
        fill(counts, 0, 70, 0);
        assertFalse(counts.hasRoomAt(0, 1, 0));
        assertTrue("a farm of one player must not stop the mobs of another", counts.hasRoomAt(0, 5000 / 16, 0));
    }

    @Test
    public void aChunkBetweenPlayersNeedsRoomForOnlyOne() {
        MobCounts counts = new MobCounts(CAPS, new double[][] { { 0, 0 }, { 200, 0 } }, 400);
        fill(counts, 0, 70, -5);
        assertTrue(counts.hasRoomAt(0, 6, 0));
        assertFalse(counts.hasRoomAt(0, -5, 0));
    }

    @Test
    public void chunksOutOfRangeGetNoMobs() {
        MobCounts counts = new MobCounts(CAPS, new double[][] { { 8, 8 } }, 289);
        assertTrue(counts.isAnyNear(7, 0));
        assertFalse("128 blocks from the middle of the chunk", counts.isAnyNear(8, 0));
        assertFalse(counts.hasRoomAt(0, 8, 0));
    }

    @Test
    public void chargesPushOthersAway() {
        PotentialCalculator field = new PotentialCalculator();
        assertEquals(0, field.getEnergyChange(0, 0, 0, 0.7), 0);
        field.addCharge(0, 0, 0, 0.7);
        assertEquals(0.049, field.getEnergyChange(10, 0, 0, 0.7), 1e-9);
        assertTrue(field.getEnergyChange(0, 0, 0, 0.7) > 1e9);
        assertEquals(0, field.getEnergyChange(0, 0, 0, 0), 0);
        field.addCharge(20, 0, 0, 0.7);
        assertEquals(0.098, field.getEnergyChange(10, 0, 0, 0.7), 1e-9);
    }
}
