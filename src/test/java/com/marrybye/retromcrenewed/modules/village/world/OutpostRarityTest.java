package com.marrybye.retromcrenewed.modules.village.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OutpostRarityTest {

    private static final int MODERN = 5;

    @Test
    public void halfOfTheOutpostsStayWhereTheyWere() {
        int modern = 0;
        int ours = 0;
        for (long seed = 1; seed <= 200; seed++) for (int x = 0; x < 320; x += 16) for (int z = 0; z < 320; z += 16) {
            boolean before = MapGenOutpost.isChosen(seed * 7919, x, z, MODERN);
            boolean now = MapGenOutpost.isChosen(seed * 7919, x, z, MapGenOutpost.RARITY);
            assertTrue("none at a new place", before || !now);
            if (before) modern++;
            if (now) ours++;
        }
        assertEquals(0.5D, ours / (double) modern, 0.05D);
    }
}
