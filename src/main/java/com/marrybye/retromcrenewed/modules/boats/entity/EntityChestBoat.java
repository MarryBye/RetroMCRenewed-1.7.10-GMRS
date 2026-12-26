package com.marrybye.retromcrenewed.modules.boats.entity;

import java.util.Arrays;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;
import com.marrybye.retromcrenewed.common.inventory.ITieredChest;

/** AbstractChestBoat of 26.4. */
public class EntityChestBoat extends EntityModernBoat implements IInventory, ITieredChest {

    private static final int DATA_TIER = 23;

    private ItemStack[] items = new ItemStack[ChestTier.WOOD_SLOTS];
    private boolean travels;

    public EntityChestBoat(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_TIER, (byte) 0);
    }

    @Override
    public ChestTier getChestTier() {
        return ChestTier.fromNumber(this.dataWatcher.getWatchableObjectByte(DATA_TIER));
    }

    @Override
    public void setChestTier(ChestTier tier) {
        this.dataWatcher.updateObject(DATA_TIER, ChestTier.toNumber(tier));
        this.items = Arrays.copyOf(this.items, tier.slots);
    }

    @Override
    protected ItemStack createItem() {
        return ChestTier.write(
            this.getWood()
                .getItem(true),
            this.getChestTier());
    }

    @Override
    protected int getMaxPassengers() {
        return 1;
    }

    @Override
    protected float getSingleOffset() {
        return 0.15F;
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (!player.isSneaking() && this.canBoard()) return super.interactFirst(player);
        if (!this.worldObj.isRemote) ContainerWideChest.open(player, this);
        return true;
    }

    /** Only called when it breaks; a boat that is unloaded stays alive. */
    @Override
    public void setDead() {
        if (!this.isDead && !this.worldObj.isRemote && !this.travels) {
            for (int slot = 0; slot < this.items.length; ++slot) {
                ItemStack stack = this.getStackInSlotOnClosing(slot);
                if (stack != null) this.entityDropItem(stack, 0);
            }
        }
        super.setDead();
    }

    /** Vanilla makes a copy and kills this one, which would drop everything a second time. */
    @Override
    public void travelToDimension(int dimension) {
        this.travels = true;
        super.travelToDimension(dimension);
        this.travels = false;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < this.items.length; ++slot) {
            if (this.items[slot] == null) continue;
            NBTTagCompound item = this.items[slot].writeToNBT(new NBTTagCompound());
            item.setByte("Slot", (byte) slot);
            list.appendTag(item);
        }
        tag.setTag("Items", list);
        ChestTier.write(tag, this.getChestTier());
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.dataWatcher.updateObject(DATA_TIER, ChestTier.toNumber(ChestTier.read(tag)));
        this.items = new ItemStack[ChestTier.getSlots(this.getChestTier())];
        NBTTagList list = tag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound item = list.getCompoundTagAt(i);
            int slot = item.getByte("Slot");
            if (slot >= 0 && slot < this.items.length) this.items[slot] = ItemStack.loadItemStackFromNBT(item);
        }
    }

    @Override
    public int getSizeInventory() {
        return this.items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.items[slot];
        if (stack == null) return null;
        ItemStack taken = stack.splitStack(MathHelper.clamp_int(count, 0, stack.stackSize));
        if (stack.stackSize == 0) this.items[slot] = null;
        return taken;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.items[slot];
        this.items[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.items[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit())
            stack.stackSize = this.getInventoryStackLimit();
    }

    /** The key; every player sees it in their own language. */
    @Override
    public String getInventoryName() {
        return this.getWood()
            .getItem(true)
            .getUnlocalizedName() + ".name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !this.isDead && player.getDistanceSqToEntity(this) <= 64;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }
}
