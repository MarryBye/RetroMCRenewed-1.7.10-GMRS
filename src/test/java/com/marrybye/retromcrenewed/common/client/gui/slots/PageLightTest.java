package com.marrybye.retromcrenewed.common.client.gui.slots;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class PageLightTest {

    private static final Item STONE = new Item();
    private static final Item DIRT = new Item();

    private static List<ItemStack> page(ItemStack... stacks) {
        return Arrays.asList(stacks);
    }

    @Test
    public void whatComesIntoAClosedPageLightsIt() {
        PageLight light = new PageLight();
        light.update(page(null, null), false, 0);
        assertFalse(light.isLit(1));
        light.update(page(new ItemStack(STONE, 3), null), false, 10);
        assertTrue(light.isLit(11));
        assertFalse(light.isLit(10 + PageLight.TIME));
    }

    @Test
    public void anOpenPageNeedsNoLight() {
        PageLight light = new PageLight();
        light.update(page((ItemStack) null), true, 0);
        light.update(page(new ItemStack(STONE)), true, 10);
        assertFalse(light.isLit(11));
    }

    @Test
    public void theSameStackGrows() {
        ItemStack stack = new ItemStack(STONE, 3);
        PageLight light = new PageLight();
        light.update(page(stack), false, 0);
        stack.stackSize++;
        light.update(page(stack), false, 10);
        assertTrue(light.isLit(11));
    }

    @Test
    public void onlyMoreIsNews() {
        ItemStack stone = new ItemStack(STONE, 3);
        ItemStack dirt = new ItemStack(DIRT, 2);
        assertFalse(PageLight.hasMore(page(stone, dirt), page(dirt, stone)));
        assertFalse(PageLight.hasMore(page(stone, dirt), page(stone, null)));
        assertFalse(PageLight.hasMore(page(stone), Collections.emptyList()));
        assertTrue(PageLight.hasMore(page(stone), page(dirt)));
    }
}
