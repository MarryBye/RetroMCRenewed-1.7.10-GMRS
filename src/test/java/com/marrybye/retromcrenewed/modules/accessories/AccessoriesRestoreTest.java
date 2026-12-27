package com.marrybye.retromcrenewed.modules.accessories;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class AccessoriesRestoreTest {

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

    private static ItemStack named(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagCompound display = new NBTTagCompound();
        display.setString("Name", name);
        tag.setTag("display", display);
        stack.setTagCompound(tag);
        return stack;
    }

    @Test
    public void secondEmptyDeathDoesNotEraseFirstDeathsDroppedCosmeticArmor() {
        PlayerAccessories accessories = new PlayerAccessories();
        Item chest = new StubArmor(1);
        accessories.rememberDrop(BodyPart.CHEST.ordinal(), named(chest, "Tunic"));

        // Simulate a second death while naked: recordRealArmor(0), no rememberDrop calls.
        accessories.recordRealArmor(0);

        assertTrue(accessories.hasDropped());
        assertNotNull(accessories.getDropped(BodyPart.CHEST.ordinal()));
        assertEquals(
            chest,
            accessories.getDropped(BodyPart.CHEST.ordinal())
                .getItem());
    }

    @Test
    public void pickupConsumesExactDroppedCosmeticStackIntoCosmeticSlot() {
        PlayerAccessories accessories = new PlayerAccessories();
        Item helmet = new StubArmor(0);
        ItemStack cosmeticHelm = named(helmet, "Crown");
        accessories.rememberDrop(BodyPart.HEAD.ordinal(), cosmeticHelm);

        // A plain helmet with different NBT must NOT match.
        ItemStack wrongHelm = new ItemStack(helmet);
        assertFalse(accessories.tryRestorePickup(null, wrongHelm));
        assertNull(accessories.getCosmetic(BodyPart.HEAD));
        assertTrue(accessories.hasDropped());

        // The exact dropped stack matches and equips straight into the cosmetic head slot.
        ItemStack recovered = cosmeticHelm.copy();
        assertTrue(accessories.tryRestorePickup(null, recovered));
        assertEquals(0, recovered.stackSize);
        assertNotNull(accessories.getCosmetic(BodyPart.HEAD));
        assertEquals(
            helmet,
            accessories.getCosmetic(BodyPart.HEAD)
                .getItem());
        assertFalse(accessories.hasDropped());
    }

    @Test
    public void alreadyOccupiedSlotClearsPendingDropInsteadOfOverwriting() {
        PlayerAccessories accessories = new PlayerAccessories();
        Item helmet = new StubArmor(0);
        ItemStack oldHelm = named(helmet, "Old Crown");
        ItemStack manualHelm = named(helmet, "New Crown");
        accessories.rememberDrop(BodyPart.HEAD.ordinal(), oldHelm);
        accessories.setOwn(BodyPart.HEAD.ordinal(), manualHelm);

        assertFalse(accessories.tryRestorePickup(null, oldHelm.copy()));
        assertEquals(manualHelm, accessories.getCosmetic(BodyPart.HEAD));
        assertFalse(accessories.hasDropped());
    }
}
