package com.marrybye.retromcrenewed.modules.accessories.client;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ClockHudTest {

    @Test
    public void dayBeginsAtSix() {
        assertEquals("06:00", ClockHud.getTime(0));
        assertEquals("12:00", ClockHud.getTime(6000));
        assertEquals("00:00", ClockHud.getTime(18000));
        assertEquals("05:59", ClockHud.getTime(23999));
        assertEquals("06:30", ClockHud.getTime(24000 * 100 + 500));
    }
}
