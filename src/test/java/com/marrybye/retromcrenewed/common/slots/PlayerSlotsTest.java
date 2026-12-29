package com.marrybye.retromcrenewed.common.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

public class PlayerSlotsTest {

    private static final IInventory NOTHING = new InventoryBasic("", true, 0);

    private static class Window extends Container {

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }

        void add(int first, int count, ItemStack[] stacks) {
            for (int i = first; i < first + count; i++) {
                int index = i;
                addSlotToContainer(new Slot(NOTHING, i, 0, 0) {

                    @Override
                    public ItemStack getStack() {
                        return stacks[index];
                    }
                });
            }
        }
    }

    @Test
    public void slotsBehindAWrapperAreFound() {
        ItemStack[] main = new ItemStack[36];
        main[12] = new ItemStack(new Item(), 3);
        Window window = new Window();
        window.add(0, 36, new ItemStack[36]);
        window.add(0, 9, main);
        window.add(9, 27, main);
        assertSlots(PlayerSlots.findWrapped(window.inventorySlots, main), window, 36, 72);
    }

    @Test
    public void withNothingToSeeTheLastOnesBelongToThePlayer() {
        ItemStack[] main = new ItemStack[36];
        Window window = new Window();
        window.add(0, 36, new ItemStack[36]);
        window.add(9, 27, main);
        window.add(0, 9, main);
        assertSlots(PlayerSlots.findWrapped(window.inventorySlots, main), window, 36, 72);
    }

    @Test
    public void aChestIsNotTheInventory() {
        ItemStack[] main = new ItemStack[36];
        main[9] = new ItemStack(new Item());
        Window window = new Window();
        window.add(0, 36, new ItemStack[36]);
        assertTrue(
            PlayerSlots.findWrapped(window.inventorySlots, main)
                .isEmpty());
    }

    private static void assertSlots(Set<Slot> found, Window window, int first, int end) {
        assertEquals(end - first, found.size());
        for (int i = first; i < end; i++) assertTrue("slot " + i, found.contains(window.getSlot(i)));
    }
}
