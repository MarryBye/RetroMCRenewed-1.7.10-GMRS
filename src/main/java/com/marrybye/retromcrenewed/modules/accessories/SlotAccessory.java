package com.marrybye.retromcrenewed.modules.accessories;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;

/**
 * One place of {@link PlayerAccessories} in the inventory of the player. All of them are always there, so that client
 * and server count alike; the screen shows those that {@link #isAvailable()}.
 */
public class SlotAccessory extends Slot {

    /** Outside of every screen. */
    public static final int NOWHERE = -10000;

    public final int place;
    private final EntityPlayer player;

    public SlotAccessory(EntityPlayer player, int place) {
        super(PlayerAccessories.get(player), place, NOWHERE, NOWHERE);
        this.player = player;
        this.place = place;
    }

    public boolean isCosmetic() {
        return this.place < PlayerAccessories.FIRST_WORN;
    }

    /** One of ours, or null for those of Baubles and for armour. */
    private WornSlot getWornSlot() {
        return isCosmetic() || isBauble() ? null : WornSlot.values()[this.place - PlayerAccessories.FIRST_WORN];
    }

    public boolean isBauble() {
        return this.place >= PlayerAccessories.FIRST_BAUBLE;
    }

    private int getBauble() {
        return this.place - PlayerAccessories.FIRST_BAUBLE;
    }

    private PlayerAccessories getAccessories() {
        return PlayerAccessories.get(this.player);
    }

    /** What it is for: cosmetic, a name of {@link WornSlot} or a type of Baubles. */
    public String getType() {
        if (isCosmetic()) return "cosmetic";
        return isBauble() ? Baubles.getSlotType(getBauble()) : getWornSlot().getName();
    }

    public BodyPart getPart() {
        if (isCosmetic()) return BodyPart.values()[this.place];
        return isBauble() ? BodyPart.of(getType()) : getWornSlot().part;
    }

    public boolean canHide() {
        return isBauble() || !isCosmetic() && getWornSlot().canHide;
    }

    /** Only places for which there are items in the game. */
    public boolean isAvailable() {
        if (getHasStack()) return true;
        if (isCosmetic()) return AccessoriesConfig.cosmeticArmor;
        if (!AccessoriesConfig.accessories || getWornSlot() == WornSlot.RIGHT_BUNDLE) return false;
        if (!isBauble()) return !getWornSlot().isOnBelt() || getAccessories().get(WornSlot.BELT) != null;
        String type = Baubles.getSlotType(getBauble());
        return type != null && AccessoryItems.hasBaubles(type);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        if (stack == null || !isAvailable()) return false;
        if (isCosmetic()) return stack.getItem()
            .isValidArmor(stack, this.place, this.player);
        return isBauble() ? Baubles.fits(this.player, getBauble(), stack) : getWornSlot().items.test(stack);
    }

    /** A belt stays as long as something hangs on it. */
    @Override
    public boolean canTakeStack(EntityPlayer taker) {
        ItemStack stack = getStack();
        if (stack == null) return true;
        if (getWornSlot() == WornSlot.BELT) {
            for (WornSlot slot : WornSlot.values())
                if (slot.isOnBelt() && getAccessories().get(slot) != null) return false;
        }
        return !isBauble() || Baubles.canTake(this.player, stack);
    }

    private IInventory getInventory() {
        return isBauble() ? Baubles.getInventory(this.player) : getAccessories();
    }

    private int getIndex() {
        return isBauble() ? getBauble() : this.place;
    }

    @Override
    public ItemStack getStack() {
        IInventory inventory = getInventory();
        return inventory == null || getIndex() >= inventory.getSizeInventory() ? null
            : inventory.getStackInSlot(getIndex());
    }

    @Override
    public void putStack(ItemStack stack) {
        IInventory inventory = getInventory();
        if (inventory == null || getIndex() >= inventory.getSizeInventory()) return;
        // The inventory of Baubles tells the items of every change, also when they stay the same.
        if (isBauble() && ItemStack.areItemStacksEqual(getStack(), stack)) return;
        inventory.setInventorySlotContents(getIndex(), stack);
        onSlotChanged();
    }

    @Override
    public ItemStack decrStackSize(int count) {
        return getStack() == null ? null : getInventory().decrStackSize(getIndex(), count);
    }

    @Override
    public void onSlotChanged() {
        this.player.inventory.markDirty();
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }
}
