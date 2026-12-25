package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Remembers the material of a {@link IShapeBlock}. */
public class TileEntityShape extends TileEntity implements IShapeTile {

    private final MaterialTag material = new MaterialTag();

    @Override
    public ShapeMaterial getShapeMaterial() {
        return this.material.get();
    }

    @Override
    public void setShapeMaterial(ShapeMaterial material) {
        this.material.set(material);
        ShapeBlocks.update(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.material.read(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        this.material.write(tag);
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    /** Doors and gates change their metadata. */
    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.material.write(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.material.read(packet.func_148857_g());
        ShapeBlocks.update(this);
    }
}
