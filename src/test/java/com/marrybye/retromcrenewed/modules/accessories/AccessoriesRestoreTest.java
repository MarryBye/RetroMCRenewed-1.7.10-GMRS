package com.marrybye.retromcrenewed.modules.accessories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

/** What was worn at death knows its place, whatever way it comes back. */
public class AccessoriesRestoreTest {

    private static final String OWNER = "owner";

    private static final class StubArmor extends Item {

        private final int armorType;

        StubArmor(int armorType) {
            this.armorType = armorType;
        }

        @Override
        public boolean isValidArmor(ItemStack stack, int type, Entity entity) {
            return type == this.armorType;
        }
    }

    private static ItemStack lost(int place) {
        ItemStack stack = new ItemStack(new StubArmor(place));
        LostItems.mark(stack, OWNER, PlayerAccessories.getPlaceName(place));
        return stack;
    }

    @Test
    public void everyPlaceIsFoundAgain() {
        for (int place = 0; place < PlayerAccessories.SIZE; place++)
            assertEquals(place, LostItems.getPlace(lost(place), OWNER));
        assertEquals(-1, PlayerAccessories.findPlace("of another version"));
    }

    @Test
    public void onlyTheOwnerHasAPlaceForIt() {
        ItemStack helmet = lost(BodyPart.HEAD.ordinal());
        assertEquals(-1, LostItems.getPlace(helmet, "somebody else"));
        assertEquals(-1, LostItems.getPlace(new ItemStack(helmet.getItem()), OWNER));
        assertEquals(-1, LostItems.getPlace(null, OWNER));
    }

    @Test
    public void nothingOfTheMarkStays() {
        ItemStack plain = lost(BodyPart.HEAD.ordinal());
        assertTrue(LostItems.isLost(plain));
        LostItems.clear(plain);
        assertFalse(LostItems.isLost(plain));
        assertNull(plain.getTagCompound());

        ItemStack named = new ItemStack(plain.getItem());
        named.setTagCompound(new NBTTagCompound());
        named.getTagCompound()
            .setInteger("Colour", 5);
        ItemStack before = named.copy();
        LostItems.mark(named, OWNER, "belt");
        LostItems.clear(named);
        assertTrue(ItemStack.areItemStacksEqual(before, named));
        LostItems.clear(null);
    }

    @Test
    public void graveMayWriteItToDisk() {
        ItemStack chest = lost(BodyPart.CHEST.ordinal());
        assertEquals(BodyPart.CHEST.ordinal(), LostItems.getPlace(chest.copy(), OWNER));
    }

    @Test
    public void takenPlaceIsNotOverwritten() {
        PlayerAccessories worn = new PlayerAccessories();
        int head = BodyPart.HEAD.ordinal();
        ItemStack helmet = lost(head);
        assertTrue(worn.isFreeFor(null, head, helmet));
        worn.setOwn(head, new ItemStack(helmet.getItem()));
        assertFalse(worn.isFreeFor(null, head, helmet));
        assertFalse(worn.isFreeFor(null, BodyPart.CHEST.ordinal(), helmet));
    }

    @Test
    public void beltIsWaitedForButNotForever() {
        PlayerAccessories worn = new PlayerAccessories();
        assertTrue(worn.isMissingBelt(PlayerAccessories.FIRST_WORN + WornSlot.LANTERN.ordinal()));
        assertFalse(worn.isMissingBelt(PlayerAccessories.FIRST_WORN + WornSlot.BELT.ordinal()));
        assertFalse(worn.isMissingBelt(-1));
        int ticks = 0;
        while (worn.waitForBelt(200)) ticks++;
        assertEquals(200, ticks);
    }
}
