package com.marrybye.retromcrenewed.modules.accessories;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchel;

public class SatchelTierTest {

    @Test
    public void startingSatchelHasChestCapacityAndEachTierAddsOneRow() {
        assertEquals(27, ItemSatchel.getSlotCount(null));
        assertEquals(36, ItemSatchel.getSlotCount(ChestTier.COPPER));
        assertEquals(45, ItemSatchel.getSlotCount(ChestTier.IRON));
        assertEquals(54, ItemSatchel.getSlotCount(ChestTier.GOLD));
        assertEquals(63, ItemSatchel.getSlotCount(ChestTier.DIAMOND));
        assertEquals(72, ItemSatchel.getSlotCount(ChestTier.NETHERITE));
    }
}
