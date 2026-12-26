package com.marrybye.retromcrenewed.modules.accessories.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig.Side;

public class AccessoryRowsTest {

    private static String columns(AccessoryRows rows, int count) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) text.append(rows.getColumn(i))
            .append(' ');
        return text.toString()
            .trim();
    }

    @Test
    public void opensOnTheChosenSide() {
        assertEquals("1 2 3", columns(new AccessoryRows(Side.RIGHT, true, 3, 9, 9), 3));
        assertEquals("-1 -2 -3", columns(new AccessoryRows(Side.LEFT, true, 3, 9, 9), 3));
        assertEquals("1 2 3 -2", columns(new AccessoryRows(Side.BOTH, true, 4, 9, 9), 4));
        assertEquals("1 2 -1 -2", columns(new AccessoryRows(Side.BOTH, false, 4, 9, 9), 4));
    }

    @Test
    public void cosmeticArmorIsAcrossFromTheAccessories() {
        assertEquals(1, new AccessoryRows(Side.LEFT, true, 3, 9, 9).getCosmeticColumn());
        assertEquals(-1, new AccessoryRows(Side.RIGHT, true, 3, 9, 9).getCosmeticColumn());
    }

    @Test
    public void noTwoSlotsShareAPlace() {
        for (Side side : Side.values()) for (int count = 0; count < 20; count++) for (int room = 0; room < 8; room++) {
            AccessoryRows rows = new AccessoryRows(side, true, count, room, 9);
            Set<String> places = new HashSet<>();
            places.add("0 0");
            assertTrue(places.add(rows.getCosmeticColumn() + " 0"));
            for (int i = 0; i < count; i++)
                assertTrue(side + " " + count, places.add(rows.getColumn(i) + " " + rows.getRow(i)));
        }
    }
}
