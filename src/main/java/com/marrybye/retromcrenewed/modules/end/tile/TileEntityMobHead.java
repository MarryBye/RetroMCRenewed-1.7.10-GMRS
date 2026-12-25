package com.marrybye.retromcrenewed.modules.end.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** How far a head is turned, and its movement while it has a redstone signal. */
public class TileEntityMobHead extends TileEntity {

    private int rotation;
    private int animation;
    private boolean animating;

    /** In steps of a sixteenth. */
    public int getRotation() {
        return this.rotation;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
        this.markDirty();
    }

    public float getAnimation(float partialTicks) {
        return this.animating ? this.animation + partialTicks : this.animation;
    }

    @Override
    public void updateEntity() {
        if (!this.worldObj.isRemote) return;
        this.animating = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
        if (this.animating) this.animation++;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.rotation = tag.getByte("Rot") & 15;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setByte("Rot", (byte) this.rotation);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }
}
