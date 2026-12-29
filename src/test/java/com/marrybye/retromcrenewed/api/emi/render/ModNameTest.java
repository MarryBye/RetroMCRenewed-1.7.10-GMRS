package com.marrybye.retromcrenewed.api.emi.render;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ModNameTest {

    @Test
    public void theNameOfTheModIsNotWrittenTwice() {
        assertTrue(EmiTooltipComponents.isModName("\u00a79\u00a7oBiomes O' Plenty", "Biomes O' Plenty"));
        assertTrue(EmiTooltipComponents.isModName("\u00a79[Thaumcraft]", "Thaumcraft"));
        assertFalse(EmiTooltipComponents.isModName("Thaumcraft Research", "Thaumcraft"));
        assertFalse(EmiTooltipComponents.isModName("", "Thaumcraft"));
    }
}
