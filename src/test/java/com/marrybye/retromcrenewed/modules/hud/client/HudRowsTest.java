package com.marrybye.retromcrenewed.modules.hud.client;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HudRowsTest {

    @Test
    public void textsOnlyMoveIfRowsAreThere() {
        // Only hearts and food, as the game expects.
        assertEquals(0, HudRows.getTextShift(49, HudRows.NAME));
        assertEquals(0, HudRows.getTextShift(49, HudRows.MESSAGE));
        // One more row, as armour or the hearts of a pig.
        assertEquals(0, HudRows.getTextShift(59, HudRows.NAME));
        assertEquals(6, HudRows.getTextShift(59, HudRows.MESSAGE));
        assertEquals(19, HudRows.getTextShift(79, HudRows.NAME));
    }
}
