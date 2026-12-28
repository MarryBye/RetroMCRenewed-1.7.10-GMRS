package com.marrybye.retromcrenewed.modules.neiplugins.client;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;

import org.junit.Test;

public class FluidPlaceTest {

    private static final int ARROW = 80;

    @Test
    public void theNameSaysWhetherItIsAResult() {
        assertTrue(FluidPlace.isOutput("outputTank", ARROW, new Rectangle(10, 0, 16, 16)));
        assertFalse(FluidPlace.isOutput("inputs", ARROW, new Rectangle(120, 0, 16, 16)));
    }

    @Test
    public void withoutANameThePlaceDecides() {
        assertTrue(FluidPlace.isOutput("tanks", ARROW, new Rectangle(120, 0, 16, 16)));
        assertFalse(FluidPlace.isOutput("tanks", ARROW, new Rectangle(20, 0, 16, 16)));
        assertFalse(FluidPlace.isOutput("metal", ARROW, null));
    }
}
