package com.marrybye.retromcrenewed.modules.end.entity;

import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;

/** Endermite of 26.4: sometimes comes out of an ender pearl and does not live long. */
public class EntityEndermite extends EntityMob {

    private static final int MAX_LIFE = 2400;

    private int life;

    public EntityEndermite(World world) {
        super(world);
        this.setSize(0.4F, 0.3F);
        this.experienceValue = 3;
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        this.tasks.addTask(3, new EntityAIWander(this, 1));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(8);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(2);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onUpdate() {
        this.renderYawOffset = this.rotationYaw;
        super.onUpdate();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            if (!this.isNoDespawnRequired()) this.life++;
            if (this.life >= MAX_LIFE) this.setDead();
            return;
        }
        for (int i = 0; i < 2; i++) this.worldObj.spawnParticle(
            "portal",
            this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
            this.posY + this.rand.nextDouble() * this.height,
            this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
            (this.rand.nextDouble() - 0.5D) * 2,
            -this.rand.nextDouble(),
            (this.rand.nextDouble() - 0.5D) * 2);
    }

    @Override
    public float getEyeHeight() {
        return 0.13F;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return "retromcrenewed:entity.endermite.ambient";
    }

    @Override
    protected String getHurtSound() {
        return "retromcrenewed:entity.endermite.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "retromcrenewed:entity.endermite.death";
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Lifetime", this.life);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.life = tag.getInteger("Lifetime");
    }
}
