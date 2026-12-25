package com.marrybye.retromcrenewed.modules.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;

import com.marrybye.retromcrenewed.common.block.TileEntityItems;

/** DecoratedPotBlockEntity of 26.4. */
public class TileEntityDecoratedPot extends TileEntityItems {

    static final int WOBBLE = 1;
    /** Something was put into it. */
    public static final int POSITIVE = 0;
    static final int NEGATIVE = 1;
    private static final int[] DURATIONS = { 7, 10 };

    private int[] sides = PotDecorations.none();
    /** Broken in a way that leaves only the sherds. */
    boolean cracked;
    private long wobbleStart;
    private int wobble = -1;

    public TileEntityDecoratedPot() {
        super(1);
    }

    public int[] getSides() {
        return this.sides;
    }

    void setSides(int[] sides) {
        this.sides = sides;
        this.markDirty();
        this.sync();
    }

    void wobble(int style) {
        this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), WOBBLE, style);
    }

    @Override
    public boolean receiveClientEvent(int event, int style) {
        if (event != WOBBLE || style < 0 || style >= DURATIONS.length) return super.receiveClientEvent(event, style);
        this.wobbleStart = this.worldObj.getTotalWorldTime();
        this.wobble = style;
        return true;
    }

    public int getWobble() {
        return this.wobble;
    }

    /** From 0 to 1 while it wobbles. */
    public float getWobbleProgress(float partialTicks) {
        return (this.worldObj.getTotalWorldTime() - this.wobbleStart + partialTicks) / DURATIONS[this.wobble];
    }

    @Override
    public String getInventoryName() {
        return "tile.retromcrenewed.decorated_pot.name";
    }

    /** The neck is higher than the block. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(
            this.xCoord,
            this.yCoord,
            this.zCoord,
            this.xCoord + 1,
            this.yCoord + 1.3D,
            this.zCoord + 1);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.sides = PotDecorations.read(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        PotDecorations.write(this.sides, tag);
    }
}
