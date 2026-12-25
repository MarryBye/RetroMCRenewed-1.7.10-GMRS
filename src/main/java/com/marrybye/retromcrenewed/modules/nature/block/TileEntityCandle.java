package com.marrybye.retromcrenewed.modules.nature.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** The colour of candles: 0 without a dye, or the colour of wool plus one. */
public class TileEntityCandle extends TileEntity {

    private static final String COLOR = "Color";

    private int color;

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color >= 0 && color < BlockCandle.COLORS ? color : 0;
        this.markDirty();
        if (this.worldObj != null) this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.setColor(tag.getByte(COLOR));
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setByte(COLOR, (byte) this.color);
    }

    @Override
    public Packet getDescriptionPacket() {
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, this.color, new NBTTagCompound());
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.setColor(packet.func_148853_f());
    }
}
