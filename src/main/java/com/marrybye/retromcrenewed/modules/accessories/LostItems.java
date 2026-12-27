package com.marrybye.retromcrenewed.modules.accessories;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.entity.Offhand;

/**
 * What was worn when its owner died goes back to its place when it comes back to them. The item itself knows where it
 * was, so it does not matter which way it takes: from the ground, out of a grave of any mod that keeps the data of
 * items, or through a chest. Whatever else gets it only gets the item.
 */
final class LostItems {

    private static final String LOST = "RetroMCLost";
    private static final String OWNER = "Owner";
    private static final String PLACE = "Place";
    /** So long something that hangs on a belt waits for the belt. */
    private static final int PATIENCE = 200;

    private LostItems() {}

    static void mark(ItemStack stack, String owner, String place) {
        NBTTagCompound lost = new NBTTagCompound();
        lost.setString(OWNER, owner);
        lost.setString(PLACE, place);
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setTag(LOST, lost);
    }

    static boolean isLost(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
            && stack.getTagCompound()
                .hasKey(LOST);
    }

    /** The place of the player where it was, or -1 if it was not theirs. */
    static int getPlace(ItemStack stack, String player) {
        if (!isLost(stack)) return -1;
        NBTTagCompound lost = stack.getTagCompound()
            .getCompoundTag(LOST);
        return lost.getString(OWNER)
            .equals(player) ? PlayerAccessories.findPlace(lost.getString(PLACE)) : -1;
    }

    /** It is a normal item again, which stacks with others. */
    static void clear(ItemStack stack) {
        if (!isLost(stack)) return;
        stack.getTagCompound()
            .removeTag(LOST);
        if (stack.getTagCompound()
            .hasNoTags()) stack.setTagCompound(null);
    }

    private static String getName(EntityPlayer player) {
        return player.getUniqueID()
            .toString();
    }

    static void mark(ItemStack stack, EntityPlayer owner, int place) {
        mark(stack, getName(owner), PlayerAccessories.getPlaceName(place));
    }

    static boolean belongsTo(ItemStack stack, EntityPlayer player) {
        return getPlace(stack, getName(player)) >= 0;
    }

    /** @return whether it is worn again; then the stack is empty */
    static boolean putOn(EntityPlayer player, ItemStack stack) {
        int place = getPlace(stack, getName(player));
        PlayerAccessories worn = PlayerAccessories.get(player);
        if (place < 0 || !worn.isFreeFor(player, place, stack)) return false;
        ItemStack own = stack.splitStack(1);
        clear(own);
        worn.setOwn(place, own);
        return true;
    }

    /**
     * Looks through the inventory of a player on the server.
     *
     * @return whether something has changed
     */
    static boolean putOnAll(EntityPlayer player) {
        InventoryPlayer inventory = player.inventory;
        boolean hasChanged = false;
        // Graves that know the slots of Baubles have put it back there themselves.
        PlayerAccessories worn = PlayerAccessories.get(player);
        for (int place = 0; place < PlayerAccessories.SIZE; place++) clear(worn.getOwn(place));
        // The belt first: a lantern and a bundle hang on it.
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (getPlace(stack, getName(player)) == PlayerAccessories.FIRST_WORN + WornSlot.BELT.ordinal())
                hasChanged |= takeCareOf(player, slot, stack);
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (isLost(stack)) hasChanged |= takeCareOf(player, slot, stack);
        }
        return hasChanged;
    }

    private static boolean takeCareOf(EntityPlayer player, int slot, ItemStack stack) {
        InventoryPlayer inventory = player.inventory;
        if (putOn(player, stack)) {
            if (stack.stackSize <= 0) inventory.setInventorySlotContents(slot, null);
            return true;
        }
        PlayerAccessories worn = PlayerAccessories.get(player);
        if (worn.isMissingBelt(getPlace(stack, getName(player))) && worn.waitForBelt(PATIENCE)) return false;
        clear(stack);
        // Some graves put every armour on. This was only to be seen, and now something else is.
        int armor = slot - inventory.mainInventory.length;
        if (armor >= 0 && slot != Offhand.getSlot(inventory)) {
            int free = inventory.getFirstEmptyStack();
            if (free >= 0) {
                inventory.setInventorySlotContents(slot, null);
                inventory.setInventorySlotContents(free, stack);
            }
        }
        return true;
    }
}
