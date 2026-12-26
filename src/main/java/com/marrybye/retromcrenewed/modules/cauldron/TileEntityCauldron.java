package com.marrybye.retromcrenewed.modules.cauldron;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

/**
 * The potion in a cauldron, as in Bedrock Edition; Java Edition has none. One portion is enough for 16 arrows. Three
 * bottles fill the cauldron with four portions, so that it lasts for 64 arrows.
 */
public class TileEntityCauldron extends TileEntity {

    public static final int FULL = 4;

    private ItemStack potion;
    private int portions;

    public ItemStack getPotion() {
        return this.potion;
    }

    public int getColor() {
        return this.potion == null ? 0x385DC6 : PotionNames.getColor(PotionType.getEffects(this.potion));
    }

    public int getPortions() {
        return this.portions;
    }

    /** Height of the liquid for a number of portions. */
    static int toLevel(int portions) {
        return Math.min(portions, Cauldrons.FULL);
    }

    /** Portions after one more bottle. */
    static int addBottle(int portions) {
        return portions >= 2 ? FULL : portions + 1;
    }

    /** Portions after a bottle was filled; never more bottles come out than went in. */
    static int takeBottle(int portions) {
        return portions / 2;
    }

    public void set(ItemStack potion, int portions) {
        this.potion = potion.copy();
        this.potion.stackSize = 1;
        this.portions = portions;
        this.markDirty();
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.potion = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Potion"));
        this.portions = tag.getByte("Portions");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (this.potion != null) tag.setTag("Potion", this.potion.writeToNBT(new NBTTagCompound()));
        tag.setByte("Portions", (byte) this.portions);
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
        this.worldObj.func_147479_m(this.xCoord, this.yCoord, this.zCoord);
    }
}
