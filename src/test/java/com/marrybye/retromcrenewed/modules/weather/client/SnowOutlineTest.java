package com.marrybye.retromcrenewed.modules.weather.client;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.weather.client.SnowOutline.Area;

/** Snow fills exactly what the block leaves free, so that no two surfaces share a plane. */
public class SnowOutlineTest {

    private static void check(List<Area> free, Area... taken) {
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                double x = (i + 0.5) / 16;
                double z = (j + 0.5) / 16;
                int covers = 0;
                for (Area area : free) if (contains(area, x, z)) covers++;
                boolean isTaken = false;
                for (Area area : taken) isTaken |= contains(area, x, z);
                assertEquals(x + " " + z, isTaken ? 0 : 1, covers);
            }
        }
    }

    private static boolean contains(Area area, double x, double z) {
        return x > area.minX && x < area.maxX && z > area.minZ && z < area.maxZ;
    }

    @Test
    public void straightStairKeepsHalfTheSnow() {
        Area step = new Area(0.5, 0, 1, 1);
        List<Area> free = SnowOutline.without(SnowOutline.WHOLE, step);
        assertEquals(1, free.size());
        check(free, step);
    }

    @Test
    public void corners() {
        Area quarter = new Area(0.5, 0.5, 1, 1);
        check(SnowOutline.without(SnowOutline.WHOLE, quarter), quarter);
        Area half = new Area(0, 0, 0.5, 1);
        check(SnowOutline.without(SnowOutline.without(SnowOutline.WHOLE, half), quarter), half, quarter);
    }

    @Test
    public void door() {
        Area door = new Area(0, 0.8125, 1, 1);
        check(SnowOutline.without(SnowOutline.WHOLE, door), door);
    }
}
