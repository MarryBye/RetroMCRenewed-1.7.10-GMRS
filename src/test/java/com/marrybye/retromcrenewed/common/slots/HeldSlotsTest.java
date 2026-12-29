package com.marrybye.retromcrenewed.common.slots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** The rules for items that hold others. What needs a player is in the scenario storages_and_gamepad. */
public class HeldSlotsTest {

    private static final Item APPLE = new Item();
    private static final Item ARROW = new Item();

    /** Two places for up to 64 items of one kind each, written into the tag as "0", "1". */
    private static class Bag extends Item implements IItemWithSlots {

        private static final Item[] ITEMS = { APPLE, ARROW };

        @Override
        public List<ItemStack> getContents(ItemStack holder) {
            ItemStack[] contents = new ItemStack[2];
            NBTTagCompound tag = holder.getTagCompound();
            for (int i = 0; tag != null && i < 2; i++) {
                int count = tag.getInteger("count" + i);
                if (count > 0) contents[i] = new ItemStack(ITEMS[tag.getInteger("item" + i)], count);
            }
            return new ArrayList<>(Arrays.asList(contents));
        }

        @Override
        public void setContents(ItemStack holder, List<ItemStack> contents) {
            NBTTagCompound tag = new NBTTagCompound();
            for (int i = 0; i < 2; i++) {
                ItemStack stack = contents.get(i);
                if (stack == null) continue;
                tag.setInteger("count" + i, stack.stackSize);
                tag.setInteger("item" + i, stack.getItem() == APPLE ? 0 : 1);
            }
            holder.setTagCompound(tag);
        }

        @Override
        public boolean accepts(ItemStack stack) {
            return stack.getItem() == APPLE || stack.getItem() == ARROW;
        }

        @Override
        public int getRoom(ItemStack holder, int slot, ItemStack stack) {
            ItemStack inside = getContents(holder).get(slot);
            return 64 - (inside == null ? 0 : inside.stackSize);
        }

        @Override
        public ItemStack getExample() {
            return null;
        }
    }

    private static final Bag BAG = new Bag();
    private static final Bag QUIVER = new Bag();

    private static Slot slot(ItemStack stack) {
        InventoryBasic inventory = new InventoryBasic("test", false, 1);
        inventory.setInventorySlotContents(0, stack);
        return new Slot(inventory, 0, 0, 0);
    }

    private static class SlotPhantom extends Slot {

        SlotPhantom(ItemStack stack) {
            super(slot(stack).inventory, 0, 0, 0);
        }
    }

    private static class SlotResult extends Slot {

        SlotResult(ItemStack stack) {
            super(slot(stack).inventory, 0, 0, 0);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }
    }

    @Test
    public void fillsTheSameStackFirstAndLosesNothing() {
        ItemStack bag = new ItemStack(BAG);
        assertTrue(HeldSlots.insertAll(bag, new ItemStack(ARROW, 60)));
        ItemStack arrows = new ItemStack(ARROW, 80);
        assertTrue(HeldSlots.insertAll(bag, arrows));
        assertEquals(12, arrows.stackSize);
        assertFalse(HeldSlots.insertAll(bag, arrows));
        assertFalse(HeldSlots.insertAll(bag, new ItemStack(APPLE)));
    }

    @Test
    public void takesThingsOnlyIntoThePartThatWasAskedFor() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        inventory.mainInventory[2] = new ItemStack(ARROW, 60);
        assertTrue(HeldSlots.moveToInventory(inventory, new ItemStack(ARROW, 5), ClickGoal.INVENTORY));
        assertEquals(60, inventory.mainInventory[2].stackSize);
        assertEquals(5, inventory.mainInventory[9].stackSize);
        // First to others of the kind.
        assertTrue(HeldSlots.moveToInventory(inventory, new ItemStack(ARROW, 10), ClickGoal.HOTBAR));
        assertEquals(64, inventory.mainInventory[2].stackSize);
        assertEquals(6, inventory.mainInventory[0].stackSize);
        assertEquals(5, inventory.mainInventory[9].stackSize);
    }

    @Test
    public void leavesThingsInTheBagIfThePartIsFull() {
        InventoryPlayer inventory = new InventoryPlayer(null);
        for (int slot = 0; slot < 9; slot++) inventory.mainInventory[slot] = new ItemStack(APPLE, 64);
        ItemStack arrows = new ItemStack(ARROW, 10);
        assertFalse(HeldSlots.moveToInventory(inventory, arrows, ClickGoal.HOTBAR));
        assertEquals(10, arrows.stackSize);
        assertNull(inventory.mainInventory[9]);
    }

    @Test
    public void throwsOneOrAllOfAPlaceAway() {
        ItemStack bag = new ItemStack(BAG);
        HeldSlots.insertAll(bag, new ItemStack(ARROW, 60));
        assertEquals(1, HeldSlots.takeOut(bag, 0, false).stackSize);
        assertEquals(
            59,
            BAG.getContents(bag)
                .get(0).stackSize);
        assertEquals(59, HeldSlots.takeOut(bag, 0, true).stackSize);
        assertNull(
            BAG.getContents(bag)
                .get(0));
        assertNull(HeldSlots.takeOut(bag, 0, true));
        assertNull(HeldSlots.takeOut(bag, 9, true));
        assertNull(HeldSlots.takeOut(bag, -1, false));
    }

    @Test
    public void collectsOnlyWhatIsThereAlready() {
        ItemStack bag = new ItemStack(BAG);
        ItemStack arrows = new ItemStack(ARROW, 5);
        assertFalse(HeldSlots.insertToSame(bag, arrows));
        HeldSlots.insertAll(bag, new ItemStack(ARROW));
        assertTrue(HeldSlots.insertToSame(bag, arrows));
        assertEquals(0, arrows.stackSize);
    }

    private static class SlotGhostItem extends SlotPhantom {

        SlotGhostItem(ItemStack stack) {
            super(stack);
        }
    }

    private static class FilterSlot extends SlotGhostItem {

        FilterSlot(ItemStack stack) {
            super(stack);
        }
    }

    @Test
    public void slotsThatOnlyShowItemsAreKnownByTheirNames() {
        assertTrue(SlotKinds.isFake(SlotGhostItem.class));
        assertTrue(SlotKinds.isFake(FilterSlot.class));
        assertFalse(SlotKinds.isFake(Slot.class));
    }

    @Test
    public void picturesAndResultsAreNoHolders() {
        assertNull(HeldSlots.getHolder(new SlotPhantom(new ItemStack(BAG))));
        assertNull(HeldSlots.getHolder(new SlotResult(new ItemStack(BAG))));
        assertNull(HeldSlots.getHolder(slot(new ItemStack(BAG, 2))));
        assertTrue(SlotKinds.isResult(new SlotResult(new ItemStack(APPLE))));
        ItemStack bag = new ItemStack(BAG);
        assertSame(bag, HeldSlots.getHolder(slot(bag)));
    }

    @Test
    public void favouritesComeBeforeTheSameKindBeforePriority() {
        StorageTrinkets.register(
            new StorageSpec(QUIVER).priority(1)
                .favourite(stack -> stack.getItem() == ARROW));
        StorageTrinkets.register(new StorageSpec(BAG).priority(50));
        Slot quiver = slot(new ItemStack(QUIVER));
        Slot bag = slot(new ItemStack(BAG));
        Slot bagWithApples = slot(new ItemStack(BAG));
        HeldSlots.insertAll(bagWithApples.getStack(), new ItemStack(APPLE));
        List<Slot> all = Arrays.asList(bag, bagWithApples, quiver);
        assertEquals(Arrays.asList(quiver, bag, bagWithApples), StorageTrinkets.rank(all, new ItemStack(ARROW)));
        assertEquals(Arrays.asList(bagWithApples, bag, quiver), StorageTrinkets.rank(all, new ItemStack(APPLE)));
        assertTrue(
            StorageTrinkets.rank(all, new ItemStack(BAG))
                .isEmpty());
    }

    private static Container container() {
        return new Container() {

            @Override
            public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer player) {
                return true;
            }
        };
    }

    @Test
    public void messageIsOnlyForTheWindowItWasSentFrom() {
        Container container = container();
        container.windowId = 7;
        ByteBuf buffer = Unpooled.buffer();
        HeldSlotAction.stow(new Slot(new InventoryBasic("", false, 1), 0, 0, 0))
            .in(container)
            .toBytes(buffer);
        HeldSlotAction received = new HeldSlotAction();
        received.fromBytes(buffer);
        assertTrue(received.isFor(container));
        container.windowId = 8;
        assertFalse(received.isFor(container));
    }

    /** Clients can send anything. */
    @Test
    public void messagesWithWrongSlotsDoNothing() {
        Container empty = container();
        for (int kind : new int[] { 0, 1, 2, 3, 200 }) for (int slot : new int[] { 0, 300, 9999 }) {
            ByteBuf buffer = Unpooled.buffer();
            buffer.writeByte(kind)
                .writeInt(0)
                .writeShort(slot)
                .writeShort(-7)
                .writeByte(9)
                .writeBoolean(true);
            HeldSlotAction action = new HeldSlotAction();
            action.fromBytes(buffer);
            assertFalse(action.run(null, empty));
        }
    }
}
