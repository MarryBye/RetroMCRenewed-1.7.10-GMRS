package com.marrybye.retromcrenewed.modules.tweaks.client;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.util.AxisAlignedBB;

import org.junit.Test;

public class WorldEntryTest {

    private static AxisAlignedBB playerAt(double x, double z) {
        return AxisAlignedBB.getBoundingBox(x - 0.3, 64, z - 0.3, x + 0.3, 65.8, z + 0.3);
    }

    @Test
    public void waitsForTheChunkOfThePlayer() {
        assertFalse(WorldEntry.hasLand(playerAt(8, 8), (x, z) -> false));
        assertTrue(WorldEntry.hasLand(playerAt(8, 8), (x, z) -> x == 0 && z == 0));
        assertTrue(WorldEntry.hasLand(playerAt(-8, -24), (x, z) -> x == -1 && z == -2));
    }

    @Test
    public void waitsForAllChunksBelowThePlayer() {
        assertFalse(WorldEntry.hasLand(playerAt(16, 8), (x, z) -> x == 1 && z == 0));
        assertFalse(WorldEntry.hasLand(playerAt(0, 0), (x, z) -> x != -1 || z != -1));
        assertTrue(WorldEntry.hasLand(playerAt(16, 8), (x, z) -> x <= 1 && z == 0));
    }
}
