package com.marrybye.retromcrenewed.common.mount;

import java.util.function.ToIntFunction;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;

/**
 * The chest on a mount and what is in it. The first slot is the chest itself, which every player sees; the others are
 * always there, but only as many of them can be used as the chest has.
 */
public final class MountChest extends InventoryBasic {

    public static final int CHEST = 0;
    private static final int MAX_SLOTS = ChestTier.NETHERITE.slots;
    private static final String TAG = "RMC_Chest";
    private static final double REACH = 8;

    private final EntityLivingBase mount;
    private final int dataId;
    private final ToIntFunction<ItemStack> sizes;

    /** Called in {@code entityInit}. */
    public static void init(EntityLivingBase mount, int dataId) {
        mount.getDataWatcher()
            .addObjectByDataType(dataId, 5);
    }

    /** @param sizes how many slots an item gives this animal, 0 if it cannot carry it */
    public MountChest(EntityLivingBase mount, int dataId, ToIntFunction<ItemStack> sizes) {
        super("container.chest", false, 1 + MAX_SLOTS);
        this.mount = mount;
        this.dataId = dataId;
        this.sizes = sizes;
    }

    /** Null without a chest. */
    public ItemStack getChest() {
        return this.mount.getDataWatcher()
            .getWatchableObjectItemStack(this.dataId);
    }

    /**
     * How many slots the chest has, 0 without one. Chests that the animal could carry once stay until they are empty.
     */
    public int getSlots() {
        ItemStack chest = this.getChest();
        return this.fits(chest) ? this.sizes.applyAsInt(chest) : ChestTier.getSlots(chest);
    }

    private boolean fits(ItemStack stack) {
        return stack != null && this.sizes.applyAsInt(stack) > 0;
    }

    public boolean hasContent() {
        for (int slot = 1; slot < this.getSizeInventory(); slot++) if (this.getStackInSlot(slot) != null) return true;
        return false;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot == CHEST ? this.getChest() : super.getStackInSlot(slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot != CHEST) super.setInventorySlotContents(slot, stack);
        else {
            this.mount.getDataWatcher()
                .updateObject(this.dataId, stack);
            this.markDirty();
        }
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        return slot == CHEST ? this.getStackInSlotOnClosing(CHEST) : super.decrStackSize(slot, count);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot != CHEST) return super.getStackInSlotOnClosing(slot);
        ItemStack chest = this.getChest();
        this.setInventorySlotContents(CHEST, null);
        return chest;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == CHEST ? this.fits(stack) : slot <= this.getSlots();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.mount.isEntityAlive() && this.mount.getDistanceSqToEntity(player) <= REACH * REACH;
    }

    /** Clicked with a chest in the hand, like a donkey. */
    public boolean equip(EntityPlayer player, ItemStack held) {
        if (this.getChest() != null || !this.fits(held)) return false;
        if (this.mount.worldObj.isRemote) return true;
        ItemStack chest = held.copy();
        chest.stackSize = 1;
        this.setInventorySlotContents(CHEST, chest);
        this.mount.playSound("mob.chickenplop", 1, 1);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
        return true;
    }

    /** When the mount dies. */
    public void drop() {
        for (int slot = 0; slot < this.getSizeInventory(); slot++) {
            ItemStack stack = this.getStackInSlotOnClosing(slot);
            if (stack != null) this.mount.entityDropItem(stack, 0);
        }
    }

    public void write(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < this.getSizeInventory(); slot++) {
            ItemStack stack = this.getStackInSlot(slot);
            if (stack == null) continue;
            NBTTagCompound item = new NBTTagCompound();
            item.setByte("Slot", (byte) slot);
            list.appendTag(stack.writeToNBT(item));
        }
        if (list.tagCount() > 0) tag.setTag(TAG, list);
    }

    public void read(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList(TAG, Constants.NBT.TAG_COMPOUND);
        for (int slot = 0; slot < this.getSizeInventory(); slot++) this.setInventorySlotContents(slot, null);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound item = list.getCompoundTagAt(i);
            int slot = item.getByte("Slot");
            if (slot >= 0 && slot < this.getSizeInventory())
                this.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(item));
        }
    }
}
