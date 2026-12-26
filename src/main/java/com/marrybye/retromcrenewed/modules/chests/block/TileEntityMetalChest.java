package com.marrybye.retromcrenewed.modules.chests.block;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.mixins.early.common.TileEntityChestAccessor;
import com.marrybye.retromcrenewed.modules.copper.block.TileEntityCopperChest;
import com.marrybye.retromcrenewed.modules.tweaks.chest.ChestRules;
import com.marrybye.retromcrenewed.modules.tweaks.chest.IPairedChest;

public class TileEntityMetalChest extends TileEntityCopperChest implements IPairedChest {

    private static final String TIER = "Tier";

    private ChestTier tier;

    public TileEntityMetalChest() {
        this.setTier(ChestTier.GOLD);
    }

    public ChestTier getTier() {
        return this.tier;
    }

    /** Only while it is empty. */
    public void setTier(ChestTier tier) {
        if (this.tier == tier) return;
        this.tier = tier;
        ((TileEntityChestAccessor) this).common$setContents(new ItemStack[tier.slots]);
    }

    @Override
    public int getSizeInventory() {
        return this.tier.slots;
    }

    @Override
    public int func_145980_j() {
        return BlockMetalChest.TYPE;
    }

    @Override
    public boolean canPairWith(TileEntityChest other) {
        return other instanceof TileEntityMetalChest chest && chest.tier == this.tier;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setByte(TIER, (byte) this.tier.ordinal());
    }

    /** The slots are read for the size, so the tier comes first. */
    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.setTier(ChestTier.get(tag.getByte(TIER)));
        super.readFromNBT(tag);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte(TIER, (byte) this.tier.ordinal());
        int side = ChestRules.getStoredSide(this);
        if (side != 0) tag.setInteger(ChestRules.PARTNER_TAG, side);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    /** The other half is read by the rules for all chests. */
    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        this.setTier(
            ChestTier.get(
                packet.func_148857_g()
                    .getByte(TIER)));
        super.onDataPacket(network, packet);
    }
}
