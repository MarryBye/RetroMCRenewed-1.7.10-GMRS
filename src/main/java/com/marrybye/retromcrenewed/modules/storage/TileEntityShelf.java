package com.marrybye.retromcrenewed.modules.storage;

import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.block.TileEntityItems;

/** Three stacks, the wood, and how the shelf is connected with its neighbours. */
public class TileEntityShelf extends TileEntityItems {

    static final int SIZE = 3;
    /** Bits of the side chain: {@code LEFT} of 26.4 is only connected to the right, {@code CENTER} to both sides. */
    static final int TO_RIGHT = 1;
    static final int TO_LEFT = 2;

    private int wood;
    private boolean powered;
    private int chain;

    public TileEntityShelf() {
        super(SIZE);
    }

    public int getWood() {
        return this.wood;
    }

    void setWood(int wood) {
        this.wood = wood;
        this.markDirty();
        this.sync();
    }

    boolean isPowered() {
        return this.powered;
    }

    int getChain() {
        return this.chain;
    }

    void setPowered(boolean powered) {
        this.powered = powered;
        if (!powered) this.chain = 0;
        this.markDirty();
        this.sync();
    }

    void setChain(int chain) {
        if (this.chain == chain) return;
        this.chain = chain;
        this.markDirty();
        this.sync();
    }

    @Override
    protected void onSlotChanged(int slot) {
        super.onSlotChanged(slot);
        this.sync();
    }

    @Override
    public String getInventoryName() {
        return "tile.retromcrenewed." + BlockShelf.WOODS[this.wood] + "_shelf.name";
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        int read = tag.getByte("Color");
        this.wood = read >= 0 && read < BlockShelf.WOODS.length ? read : 0;
        this.powered = tag.getBoolean("powered");
        this.chain = tag.getByte("side_chain") & 3;
    }

    /** The key of the wood is the one that MergedBlocks writes. */
    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setByte("Color", (byte) this.wood);
        tag.setBoolean("powered", this.powered);
        tag.setByte("side_chain", (byte) this.chain);
    }
}
