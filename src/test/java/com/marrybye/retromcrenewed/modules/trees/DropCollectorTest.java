package com.marrybye.retromcrenewed.modules.trees;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class DropCollectorTest {

    private final Item sapling = new Item().setHasSubtypes(true);
    private final DropCollector collector = new DropCollector();

    private boolean spawn(int count, int damage) {
        return this.collector.take(null, new EntityItem(null, 0, 0, 0, new ItemStack(this.sapling, count, damage)));
    }

    @Test
    public void itemsThatBlocksThrowAreCollected() {
        List<ItemStack> drops = this.collector.collect(null, () -> {
            assertTrue(this.spawn(1, 0));
            this.spawn(1, 3);
            this.spawn(2, 0);
        });
        assertEquals(2, drops.size());
        assertEquals(3, drops.get(0).stackSize);
        assertEquals(
            3,
            drops.get(1)
                .getItemDamage());
    }

    @Test
    public void otherItemsStayInTheWorld() {
        assertFalse(this.spawn(1, 0));
        try {
            this.collector.collect(null, () -> { throw new IllegalStateException(); });
        } catch (IllegalStateException expected) {
            // A leaf of another mod may fail.
        }
        assertFalse(this.spawn(1, 0));
    }

    @Test
    public void fullStacksGoOnInTheNextOne() {
        List<ItemStack> drops = new ArrayList<>();
        for (int i = 0; i < 3; i++) DropCollector.add(drops, new ItemStack(this.sapling, 50, 0));
        assertEquals(3, drops.size());
        assertEquals(
            150,
            drops.stream()
                .mapToInt(stack -> stack.stackSize)
                .sum());
        assertEquals(64, drops.get(0).stackSize);
    }
}
