package com.marrybye.retromcrenewed.api.info;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class OreDepositTest {

    private final ItemStack ore = new ItemStack(new Item());

    @Test
    public void anEvenDepositIsTheSameEverywhere() {
        OreDeposit deposit = OreDeposit.of(this.ore, 5, 60);
        assertEquals(0, deposit.getShare(4), 0);
        assertEquals(1, deposit.getShare(5), 0);
        assertEquals(1, deposit.getShare(60), 0);
        assertEquals(0, deposit.getShare(61), 0);
    }

    @Test
    public void aPeakIsHighestInTheMiddle() {
        OreDeposit deposit = OreDeposit.of(this.ore, 0, 30)
            .shape(OreDeposit.Shape.PEAK);
        assertEquals(1, deposit.getShare(15), 0.01D);
        assertTrue(deposit.getShare(5) < deposit.getShare(10));
        assertEquals(deposit.getShare(5), deposit.getShare(25), 0.01D);
        assertEquals(0, deposit.getShare(31), 0);
    }

    @Test
    public void otherBlocksKeepThePlace() {
        ItemStack other = new ItemStack(new Item());
        OreDeposit deposit = OreDeposit.of(this.ore, 5, 60)
            .veins(8, 6)
            .dimensions(-1)
            .withBlocks(Collections.singletonList(other));
        assertEquals(Collections.singletonList(other), deposit.getBlocks());
        assertEquals(60, deposit.getMaxY());
        assertEquals(8, deposit.getVeins(), 0);
        assertEquals(-1, deposit.getDimensions()[0]);
    }
}
