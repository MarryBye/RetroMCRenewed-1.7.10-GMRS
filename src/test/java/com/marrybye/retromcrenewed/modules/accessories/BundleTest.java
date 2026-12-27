package com.marrybye.retromcrenewed.modules.accessories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ObjectIntIdentityMap;
import net.minecraft.util.RegistryNamespaced;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.StorageSpec;
import com.marrybye.retromcrenewed.common.slots.StorageTrinkets;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemBundle;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchel;

/** The bundle keeps a few kinds of supplies, many of each. */
public class BundleTest {

    private static final Item COAL = new Item();
    private static final Item STICK = new Item();
    private static final Item SWORD = new Item().setMaxStackSize(1);
    private static final int FULL = 64 * ItemBundle.DEPTH;
    private static ItemBundle item;
    private static ItemSatchel satchel;

    private ItemStack bundle;

    @BeforeClass
    public static void createItems() throws ReflectiveOperationException {
        // The registry itself needs a running mod loader; tags only need the numbers.
        Field numbers = RegistryNamespaced.class.getDeclaredField("underlyingIntegerMap");
        numbers.setAccessible(true);
        ObjectIntIdentityMap map = (ObjectIntIdentityMap) numbers.get(Item.itemRegistry);
        int id = 30000;
        for (Item other : Arrays.asList(COAL, STICK, SWORD)) map.func_148746_a(other, id++);
        item = new ItemBundle();
        satchel = new ItemSatchel();
        StorageTrinkets.register(
            new StorageSpec(item).priority(20)
                .chosenKinds());
        StorageTrinkets.register(new StorageSpec(satchel).priority(10));
    }

    @Before
    public void createBundle() {
        this.bundle = new ItemStack(item);
    }

    private static Slot slot(ItemStack stack) {
        InventoryBasic inventory = new InventoryBasic("test", false, 1);
        inventory.setInventorySlotContents(0, stack);
        return new Slot(inventory, 0, 0, 0);
    }

    private ItemStack inside(int place) {
        return item.getContents(this.bundle)
            .get(place);
    }

    @Test
    public void holdsSeveralStacksOfOneKindInOnePlace() {
        ItemStack coal = new ItemStack(COAL, 500);
        HeldSlots.insertToSame(this.bundle, coal);
        assertEquals("does not begin by itself", 500, coal.stackSize);
        ItemStack first = new ItemStack(COAL, 1);
        HeldSlots.insertAll(this.bundle, first);
        HeldSlots.insertToSame(this.bundle, coal);
        assertEquals(500 - FULL + 1, coal.stackSize);
        assertEquals(FULL, inside(0).stackSize);
        assertNull(inside(1));
    }

    @Test
    public void givesNormalStacksAndRemembersTheKind() {
        HeldSlots.insertAll(this.bundle, new ItemStack(COAL, 100));
        assertEquals(64, HeldSlots.take(this.bundle, new ItemStack(COAL)).stackSize);
        assertEquals(36, HeldSlots.take(this.bundle, new ItemStack(COAL)).stackSize);
        assertNull(HeldSlots.take(this.bundle, new ItemStack(COAL)));
        assertEquals(
            COAL,
            item.getKept(this.bundle, 0)
                .getItem());
        // Other things go beside it, the same comes back.
        HeldSlots.insertAll(this.bundle, new ItemStack(STICK, 5));
        assertNull(inside(0));
        assertEquals(5, inside(1).stackSize);
        assertTrue(HeldSlots.insertToSame(this.bundle, new ItemStack(COAL, 3)));
        assertEquals(3, inside(0).stackSize);
        // The colour of coal is its damage: charcoal is something else.
        assertFalse(HeldSlots.insertToSame(this.bundle, new ItemStack(COAL, 3, 1)));
    }

    @Test
    public void forgottenPlaceIsFreeAndNothingStaysInTheTag() {
        HeldSlots.insertAll(this.bundle, new ItemStack(COAL));
        HeldSlots.take(this.bundle, new ItemStack(COAL));
        item.forget(this.bundle, 0);
        assertNull(this.bundle.getTagCompound());
        assertFalse(HeldSlots.insertToSame(this.bundle, new ItemStack(COAL)));
    }

    @Test
    public void toolsOfOldWorldsStayUntilTheyAreTakenOut() {
        NBTTagList items = new NBTTagList();
        NBTTagCompound tag = new ItemStack(SWORD).writeToNBT(new NBTTagCompound());
        tag.setByte("Slot", (byte) 2);
        items.appendTag(tag);
        this.bundle.setTagCompound(new NBTTagCompound());
        this.bundle.getTagCompound()
            .setTag("Items", items);
        assertEquals(SWORD, inside(2).getItem());
        assertFalse(item.accepts(new ItemStack(SWORD)));
        HeldSlots.insertAll(this.bundle, new ItemStack(COAL, 5));
        assertEquals(SWORD, inside(2).getItem());
        assertEquals(1, HeldSlots.take(this.bundle, new ItemStack(SWORD)).stackSize);
        assertNull(item.getKept(this.bundle, 2));
    }

    @Test
    public void chosenKindsGoIntoTheBundleAndOthersIntoTheSatchel() {
        Slot worn = slot(this.bundle);
        Slot bag = slot(new ItemStack(satchel));
        List<Slot> both = Arrays.asList(bag, worn);
        ItemStack coal = new ItemStack(COAL);
        assertEquals(Arrays.asList(bag, worn), StorageTrinkets.rank(both, coal));
        HeldSlots.insertAll(this.bundle, coal.copy());
        HeldSlots.insertAll(bag.getStack(), coal.copy());
        assertEquals(Arrays.asList(worn, bag), StorageTrinkets.rank(both, coal));
        // Also when nothing of it is left.
        HeldSlots.take(this.bundle, coal);
        assertEquals(Arrays.asList(worn, bag), StorageTrinkets.rank(both, coal));
        assertEquals(Arrays.asList(bag, worn), StorageTrinkets.rank(both, new ItemStack(STICK)));
        assertEquals(Arrays.asList(bag), StorageTrinkets.rank(both, new ItemStack(SWORD)));
        // What does not fit any more goes on into the satchel.
        HeldSlots.insertAll(this.bundle, new ItemStack(COAL, FULL));
        assertEquals(
            bag,
            StorageTrinkets.rank(both, coal)
                .get(0));
    }
}
