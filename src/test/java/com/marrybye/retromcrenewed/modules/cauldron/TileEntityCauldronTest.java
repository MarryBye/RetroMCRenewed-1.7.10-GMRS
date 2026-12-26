package com.marrybye.retromcrenewed.modules.cauldron;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TileEntityCauldronTest {

    @Test
    public void threeBottlesFillIt() {
        int portions = 0;
        for (int bottle = 1; bottle <= 3; ++bottle) {
            portions = TileEntityCauldron.addBottle(portions);
            assertEquals(bottle, TileEntityCauldron.toLevel(portions));
        }
        assertEquals(TileEntityCauldron.FULL, portions);
    }

    @Test
    public void bottlesAreNotDuplicated() {
        int portions = TileEntityCauldron.FULL;
        for (int bottle = 2; bottle >= 0; --bottle) {
            portions = TileEntityCauldron.takeBottle(portions);
            assertEquals(bottle, TileEntityCauldron.toLevel(portions));
        }
        // After 16 arrows.
        assertEquals(1, TileEntityCauldron.takeBottle(TileEntityCauldron.FULL - 1));
    }
}
