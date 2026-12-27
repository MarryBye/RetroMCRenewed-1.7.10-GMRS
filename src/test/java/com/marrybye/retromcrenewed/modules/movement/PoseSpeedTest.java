package com.marrybye.retromcrenewed.modules.movement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PoseSpeedTest {

    private static int countTicks(boolean lies, boolean inWater) {
        float now = lies ? 0 : 1;
        int ticks = 0;
        while (now != (lies ? 1 : 0)) {
            now = PoseSpeed.turn(now, lies, inWater);
            assertTrue(now >= 0 && now <= 1);
            ticks++;
        }
        return ticks;
    }

    @Test
    public void crawlingStartsAndEndsFast() {
        assertEquals(4, countTicks(true, false));
        assertEquals(4, countTicks(false, false));
    }

    @Test
    public void swimmingIsAsSlowAsInModernVersions() {
        assertEquals(12, countTicks(true, true));
        assertEquals(12, countTicks(false, true));
    }

    @Test
    public void cameraArrivesInTwoTicks() {
        float left = 1;
        for (int i = 0; i < 2; i++) left -= left * PoseSpeed.CAMERA;
        assertTrue(left > 0 && left < 0.05F);
    }
}
