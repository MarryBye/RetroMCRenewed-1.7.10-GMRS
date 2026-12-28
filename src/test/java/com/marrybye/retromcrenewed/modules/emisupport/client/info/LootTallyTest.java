package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class LootTallyTest {

    private final Item bone = new Item();
    private final Item sword = new Item().setMaxDamage(100);

    @Test
    public void countsHowOftenAndHowMany() {
        LootTally tally = new LootTally();
        tally.add(Arrays.asList(new ItemStack(this.bone, 1), new ItemStack(this.bone, 2)));
        tally.add(Collections.singletonList(new ItemStack(this.bone, 1)));
        tally.add(Collections.emptyList());
        tally.add(Collections.singletonList(null));
        LootTally.Line line = tally.find(new ItemStack(this.bone));
        assertEquals(0.5D, tally.getChance(line), 0);
        assertEquals(1, line.getMin());
        assertEquals(3, line.getMax());
    }

    @Test
    public void wornToolsAreOneKindButOtherDamageIsNot() {
        LootTally tally = new LootTally();
        tally.add(Collections.singletonList(new ItemStack(this.sword, 1, 7)));
        tally.add(Collections.singletonList(new ItemStack(this.sword, 1, 50)));
        tally.add(Collections.singletonList(new ItemStack(this.bone, 1, 1)));
        assertEquals(
            2,
            tally.getLines()
                .size());
        assertNull(tally.find(new ItemStack(this.bone, 1, 2)));
    }
}
