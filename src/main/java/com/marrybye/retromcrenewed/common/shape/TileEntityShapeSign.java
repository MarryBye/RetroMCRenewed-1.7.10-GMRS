package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.World;

/** Text of a sign of any wood. */
public class TileEntityShapeSign extends TileEntitySign implements IShapeTile {

    /** How a hanging sign is attached: HangingSignBlock.Attachment. */
    public static final int CEILING = 0;
    public static final int CEILING_MIDDLE = 1;
    public static final int WALL = 2;

    private static final String ATTACHMENT = "Attachment";

    private final MaterialTag material = new MaterialTag();
    private int attachment;

    @Override
    public ShapeMaterial getShapeMaterial() {
        return this.material.get();
    }

    @Override
    public void setShapeMaterial(ShapeMaterial material) {
        this.material.set(material);
        ShapeBlocks.update(this);
    }

    public int getAttachment() {
        return this.attachment;
    }

    public void setAttachment(int attachment) {
        this.attachment = attachment;
        this.markDirty();
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.material.read(tag);
        this.attachment = tag.getByte(ATTACHMENT);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        this.material.write(tag);
        if (this.attachment != CEILING) tag.setByte(ATTACHMENT, (byte) this.attachment);
    }

    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        super.onDataPacket(manager, packet);
        ShapeBlocks.update(this);
    }
}
