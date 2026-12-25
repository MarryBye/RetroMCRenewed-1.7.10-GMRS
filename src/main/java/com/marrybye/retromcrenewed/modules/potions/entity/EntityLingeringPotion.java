package com.marrybye.retromcrenewed.modules.potions.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.potions.item.ItemLingeringPotion;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;

/** ThrownLingeringPotion of 26.4. */
public class EntityLingeringPotion extends EntityPotion implements IEntityAdditionalSpawnData {

    private ItemStack item;

    public EntityLingeringPotion(World world) {
        super(world);
    }

    public EntityLingeringPotion(World world, EntityLivingBase thrower, ItemStack item) {
        super(world, thrower, item);
        this.item = item;
    }

    public EntityLingeringPotion(World world, double x, double y, double z, ItemStack item) {
        super(world, x, y, z, item);
        this.item = item;
    }

    public ItemStack getItem() {
        return this.item;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (this.worldObj.isRemote) return;
        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(this.worldObj);
        if (hit.entityHit != null) cloud.setPosition(hit.entityHit.posX, hit.entityHit.posY, hit.entityHit.posZ);
        // 26.4 moves the potion to where it hit before it breaks.
        else cloud.setPosition(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
        cloud.setOwner(this.getThrower());
        cloud.setRadius(3);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setDuration(600);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-3F / 600);
        cloud.setPotion(this.item, ItemLingeringPotion.DURATION);
        this.worldObj.spawnEntityInWorld(cloud);
        this.worldObj.playAuxSFX(
            2002,
            (int) Math.round(this.posX),
            (int) Math.round(this.posY),
            (int) Math.round(this.posZ),
            this.item == null ? 0 : this.item.getItemDamage());
        this.setDead();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.item != null) tag.setTag("Item", this.item.writeToNBT(new NBTTagCompound()));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.item = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Item"));
        if (this.item == null) this.setDead();
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        ByteBufUtils.writeItemStack(buffer, this.item);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.item = ByteBufUtils.readItemStack(buffer);
    }
}
