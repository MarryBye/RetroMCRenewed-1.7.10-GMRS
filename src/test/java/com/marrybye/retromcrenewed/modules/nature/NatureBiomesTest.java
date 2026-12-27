package com.marrybye.retromcrenewed.modules.nature;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;

public class NatureBiomesTest {

    @Test
    public void breakColdPreventsAdjacentColdRegionsFromMerging() {
        // 5x5 input with a 3x3 output center; all cold (4) in the input.
        int width = 3;
        int depth = 3;
        int[] zones = new int[(width + 2) * (depth + 2)];
        for (int i = 0; i < zones.length; i++) zones[i] = 4;

        int[] result = NatureBiomes.breakCold(zones, width, depth);
        for (int i = 0; i < width * depth; i++) {
            assertEquals("Adjacent cold zones must become cool (3)", 3, result[i]);
        }
    }

    @Test
    public void breakColdKeepsIsolatedColdZone() {
        int width = 3;
        int depth = 3;
        int[] zones = new int[(width + 2) * (depth + 2)];
        for (int i = 0; i < zones.length; i++) zones[i] = 3;
        // Single isolated cold cell at center (1, 1) -> input coords (2, 2)
        zones[2 + 2 * (width + 2)] = 4;

        int[] result = NatureBiomes.breakCold(zones, width, depth);
        assertEquals(4, result[1 + 1 * width]);
    }

    @Test
    public void evenBiomesIncreasesRareZoneFrequency() {
        boolean prev = NatureConfig.evenBiomes;
        try {
            NatureConfig.evenBiomes = true;
            assertTrue(NatureBiomes.getRareZones(13) < 13);
            NatureConfig.evenBiomes = false;
            assertEquals(13, NatureBiomes.getRareZones(13));
        } finally {
            NatureConfig.evenBiomes = prev;
        }
    }
}
