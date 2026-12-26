package com.marrybye.retromcrenewed.modules.trees;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** Which log it was; its metadata is that of the block. */
public class TileEntityChoppedLog extends TileEntity {

    /** After so many blows the trunk is four pixels thick. */
    public static final int MAX_CHOPS = 6;

    private Block log = Blocks.log;
    private int chops = 1;

    void setLog(Block log) {
        this.log = log;
    }

    public Block getLog() {
        return this.log;
    }

    public int getChops() {
        return this.chops;
    }

    void chop() {
        this.chops++;
        this.markDirty();
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("log", Block.blockRegistry.getNameForObject(this.log));
        tag.setByte("chops", (byte) this.chops);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        Block saved = Block.getBlockFromName(tag.getString("log"));
        this.log = saved == null || saved == Blocks.air ? Blocks.log : saved;
        this.chops = Math.max(1, Math.min(MAX_CHOPS, tag.getByte("chops")));
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }
}
