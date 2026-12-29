package com.marrybye.retromcrenewed.modules.accessories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class SatchelStationsTest {

    @Test
    public void aStationIsAddedAndNothingElseChanges() {
        ItemStack satchel = new ItemStack(new Item(), 1, 3);
        satchel.setStackDisplayName("Bag");
        ItemStack first = SatchelStations.build(satchel, "sawmill");
        ItemStack second = SatchelStations.build(first, "crafting_table");
        assertTrue(SatchelStations.has(second, "sawmill"));
        assertTrue(SatchelStations.has(second, "crafting_table"));
        assertFalse(SatchelStations.has(second, "stonecutter"));
        assertEquals("Bag", second.getDisplayName());
        assertEquals(3, second.getItemDamage());
        // The one in the grid stays as it is until it is taken.
        assertFalse(SatchelStations.has(satchel, "sawmill"));
        assertFalse(SatchelStations.has(first, "crafting_table"));
    }
}
