package com.marrybye.retromcrenewed.modules.end.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.IStorageItem;
import com.marrybye.retromcrenewed.modules.end.ShulkerShape;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;

/** ShulkerBoxBlockEntity of 26.4. */
public class TileEntityShulkerBox extends TileEntity implements IInventory {

    private static final String NAME = "CustomName";
    private static final int EVENT_OPEN = 1;
    private static final float STEP = 0.1F;
    private static final double REACH = 8;

    private enum State {
        CLOSED,
        OPENING,
        OPENED,
        CLOSING
    }

    private ItemStack[] items = new ItemStack[ChestTier.WOOD_SLOTS];
    private String customName;
    /** Of wool, or {@link BlockShulkerBox#NO_COLOR}. */
    private int color = BlockShulkerBox.NO_COLOR;
    /** Null for the box of 26.4. */
    private ChestTier tier;
    private int users;
    private State state = State.CLOSED;
    private float progress;
    private float lastProgress;

    @Override
    public void updateEntity() {
        this.lastProgress = this.progress;
        switch (this.state) {
            case CLOSED -> this.progress = 0;
            case OPENED -> this.progress = 1;
            case OPENING -> {
                if (this.lastProgress == 0) this.updateNeighbors();
                this.progress += STEP;
                if (this.progress >= 1) {
                    this.progress = 1;
                    this.state = State.OPENED;
                    this.updateNeighbors();
                }
                this.moveEntities();
            }
            case CLOSING -> {
                if (this.lastProgress == 1) this.updateNeighbors();
                this.progress -= STEP;
                if (this.progress <= 0) {
                    this.progress = 0;
                    this.state = State.CLOSED;
                    this.updateNeighbors();
                }
            }
        }
    }

    private void updateNeighbors() {
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
    }

    private void moveEntities() {
        ForgeDirection direction = BlockShulkerBox.getFacing(this.getBlockMetadata());
        AxisAlignedBB path = ShulkerShape
            .getLidPath(this.xCoord, this.yCoord, this.zCoord, direction, this.lastProgress, this.progress);
        ShulkerShape.push(this.worldObj, null, path, direction, this.progress - this.lastProgress + 0.01D);
    }

    public boolean isClosed() {
        return this.state == State.CLOSED;
    }

    public float getProgress(float partialTicks) {
        return this.lastProgress + (this.progress - this.lastProgress) * partialTicks;
    }

    @Override
    public boolean receiveClientEvent(int event, int value) {
        if (event != EVENT_OPEN) return super.receiveClientEvent(event, value);
        this.users = value;
        if (value == 0) this.state = State.CLOSING;
        if (value == 1) this.state = State.OPENING;
        return true;
    }

    public void open(EntityPlayer player) {
        if (!this.canUse(player)) return;
        this.setUsers(Math.max(this.users, 0) + 1);
        if (this.users == 1) this.playSound("open");
    }

    public void close(EntityPlayer player) {
        if (!this.canUse(player)) return;
        this.setUsers(this.users - 1);
        if (this.users <= 0) this.playSound("close");
    }

    private boolean canUse(EntityPlayer player) {
        return !this.worldObj.isRemote && !this.isInvalid() && !GameModes.isSpectator(player);
    }

    private void setUsers(int count) {
        this.users = count;
        this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), EVENT_OPEN, count);
    }

    private void playSound(String event) {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            "retromcrenewed:block.shulker_box." + event,
            0.5F,
            this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
    }

    public boolean isEmpty() {
        for (ItemStack stack : this.items) if (stack != null) return false;
        return true;
    }

    public int getColor() {
        return this.color;
    }

    public ChestTier getTier() {
        return this.tier;
    }

    /** Before the content is read. */
    private void setTier(ChestTier tier) {
        this.tier = tier;
        int size = ChestTier.getSlots(tier);
        if (this.items.length != size) this.items = new ItemStack[size];
    }

    /** For the picture on the client. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        if (this.customName != null) tag.setString(NAME, this.customName);
        return new S35PacketUpdateTileEntity(
            this.xCoord,
            this.yCoord,
            this.zCoord,
            BlockShulkerBox.getDamage(this.color, this.tier),
            tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readLook(new ItemStack(this.getBlockType(), 1, packet.func_148853_f()));
        this.readName(packet.func_148857_g());
    }

    private void readLook(ItemStack stack) {
        this.color = BlockShulkerBox.getColor(stack);
        this.setTier(BlockShulkerBox.getTier(stack));
    }

    private void readName(NBTTagCompound tag) {
        this.customName = tag.hasKey(NAME) ? tag.getString(NAME) : null;
    }

    public void readFromItem(ItemStack stack) {
        this.readLook(stack);
        if (!this.worldObj.isRemote) this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        ItemShulkerBox.readItems(ItemShulkerBox.getContents(stack), this.items);
        if (stack.hasDisplayName()) this.customName = stack.getDisplayName();
        this.markDirty();
    }

    public void writeToItem(ItemStack stack) {
        if (!this.isEmpty()) ItemShulkerBox.setContents(stack, ItemShulkerBox.writeItems(this.items));
        if (this.customName != null) stack.setStackDisplayName(this.customName);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        // Without a colour it is 0.
        this.color = tag.getByte("Color") - 1;
        this.setTier(ChestTier.fromNumber(tag.getByte("Tier")));
        ItemShulkerBox.readItems(tag.getTagList("Items", 10), this.items);
        this.readName(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setByte("Color", (byte) (this.color + 1));
        tag.setByte("Tier", ChestTier.toNumber(this.tier));
        NBTTagList list = ItemShulkerBox.writeItems(this.items);
        tag.setTag("Items", list);
        if (this.customName != null) tag.setString(NAME, this.customName);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB
            .getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1)
            .expand(0.5D, 0.5D, 0.5D);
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
        ItemStack taken = stack.stackSize <= count ? stack : stack.splitStack(count);
        if (taken == stack || stack.stackSize == 0) this.items[slot] = null;
        this.markDirty();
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
        this.markDirty();
    }

    @Override
    public String getInventoryName() {
        return this.hasCustomInventoryName() ? this.customName : "container.retromcrenewed.shulkerBox";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return this.customName != null;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
            && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= REACH * REACH;
    }

    /** The container calls {@link #open} and {@link #close}, which need the player. */
    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    /** A box does not fit into another one. */
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return !IStorageItem.isStorage(stack);
    }
}
