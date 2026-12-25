package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.World;

/** Text of a sign of any wood. */
public class TileEntityShapeSign extends TileEntitySign implements IShapeTile {

    private static final String TEXT = "Text";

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
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    /** The packet of signs in 1.7.10 only has the text. This one arrives at {@link #onDataPacket} with both. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.material.write(tag);
        for (int i = 0; i < this.signText.length; i++) tag.setString(TEXT + i, this.signText[i]);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        NBTTagCompound tag = packet.func_148857_g();
        this.material.read(tag);
        for (int i = 0; i < this.signText.length; i++) this.signText[i] = tag.getString(TEXT + i);
        ShapeBlocks.update(this);
    }

    /** The screen of 1.7.10 only turns its own standing sign to the player. */
    @Override
    public Block getBlockType() {
        Block block = super.getBlockType();
        return this.hasWorldObj() && this.worldObj.isRemote
            && block instanceof IShapeBlock shape
            && shape.getShape() == Shape.SIGN ? Blocks.standing_sign : block;
    }
}
