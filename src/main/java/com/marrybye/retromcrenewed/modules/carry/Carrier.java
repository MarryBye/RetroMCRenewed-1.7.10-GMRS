package com.marrybye.retromcrenewed.modules.carry;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/** What a player carries. Only the server has the block; the clients know its item, which is what they see. */
public final class Carrier implements IExtendedEntityProperties {

    static final String IDENTIFIER = "retromcrenewed.carry";

    private CarriedBlock block;
    /** On a client, or what the clients know. */
    private ItemStack look;

    /** Null for the fake players of some mods. */
    public static Carrier get(EntityPlayer player) {
        return (Carrier) player.getExtendedProperties(IDENTIFIER);
    }

    public static boolean isCarrying(EntityPlayer player) {
        Carrier carrier = player == null ? null : get(player);
        if (carrier == null) return false;
        return player.worldObj.isRemote ? carrier.look != null : carrier.block != null;
    }

    public CarriedBlock getBlock() {
        return this.block;
    }

    public void setBlock(CarriedBlock block) {
        this.block = block;
    }

    public ItemStack getLook() {
        return this.look;
    }

    public void setLook(ItemStack look) {
        this.look = look;
    }

    /** Whether the clients have to be told. */
    boolean updateLook() {
        ItemStack now = this.block == null ? null : this.block.item;
        if (now == this.look) return false;
        this.look = now;
        return true;
    }

    @Override
    public void saveNBTData(NBTTagCompound entity) {
        if (this.block != null) entity.setTag(IDENTIFIER, this.block.write());
    }

    @Override
    public void loadNBTData(NBTTagCompound entity) {
        this.block = CarriedBlock.read(entity.getCompoundTag(IDENTIFIER));
    }

    @Override
    public void init(Entity entity, World world) {}
}
