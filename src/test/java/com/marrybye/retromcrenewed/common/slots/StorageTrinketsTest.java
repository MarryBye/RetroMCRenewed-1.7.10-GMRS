package com.marrybye.retromcrenewed.common.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class StorageTrinketsTest {

    @Before
    public void setUp() {
        StorageTrinkets.clear();
    }

    @After
    public void tearDown() {
        StorageTrinkets.clear();
    }

    @Test
    public void progressiveSlotsGrowUntilSlotOrItemLimit() {
        StorageSpec quiverSpec = StorageSpec.builder("quiver_test")
            .slotLimit(12)
            .itemLimit(256)
            .progressiveSlots(true)
            .autoPickup(false, false)
            .build();

        assertEquals(1, quiverSpec.visibleSlotCount(null, 0, 0));
        assertEquals(4, quiverSpec.visibleSlotCount(null, 3, 120));
        // Once item cap (256) is reached, no extra empty slot is added
        assertEquals(4, quiverSpec.visibleSlotCount(null, 4, 256));
        // Never exceeds slotLimit (12)
        assertEquals(12, quiverSpec.visibleSlotCount(null, 12, 200));
        assertEquals(56, quiverSpec.remainingItemCapacity(null, 200));
        assertEquals(0, quiverSpec.remainingItemCapacity(null, 300));
        assertFalse(quiverSpec.autoPickupPartial());
        assertFalse(quiverSpec.autoPickupOverflow());
    }

    @Test
    public void fixedStorageSupportsUnlimitedItemsAndAutoPickup() {
        StorageSpec satchelSpec = StorageSpec.builder("satchel_test")
            .slotLimit(54)
            .columns(9)
            .autoPickup(true, true)
            .build();

        assertEquals(54, satchelSpec.visibleSlotCount(null, 0, 0));
        assertEquals(Integer.MAX_VALUE, satchelSpec.remainingItemCapacity(null, 500));
        assertTrue(satchelSpec.autoPickupPartial());
        assertTrue(satchelSpec.autoPickupOverflow());
    }

    @Test
    public void registryPreservesOrderAndSupportsDynamicAdditions() {
        StorageTrinkets.register(
            StorageSpec.builder("quiver")
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("bundle")
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("satchel")
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("herb_pouch")
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("tool_belt")
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("gem_case")
                .build());

        assertEquals(
            6,
            StorageTrinkets.all()
                .size());
        assertEquals(
            "quiver",
            StorageTrinkets.all()
                .get(0)
                .id());
        assertEquals(
            "gem_case",
            StorageTrinkets.all()
                .get(5)
                .id());

        StorageTrinkets.unregister("herb_pouch");
        assertEquals(
            5,
            StorageTrinkets.all()
                .size());
    }
}
