package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** PiglinBrute of 26.4: guards a bastion and attacks every player, with gold or without. */
public class EntityPiglinBrute extends EntityAbstractPiglin {

    private static final float ANGRY_SOUND_CHANCE = 0.0125F;
    private static final int HOME_DISTANCE = 20;

    public EntityPiglinBrute(World world) {
        super(world);
        this.experienceValue = 20;
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(8, new EntityAIMoveTowardsRestriction(this, 0.6D));
        this.tasks.addTask(9, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityAbstractPiglin.class, 8));
        this.tasks.addTask(11, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(50);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(7);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(12);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        this.setCurrentItemOrArmor(0, new ItemStack(Items.golden_axe));
        this.setHome();
        return super.onSpawnWithEgg(data);
    }

    private void setHome() {
        this.setHomeArea(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ),
            HOME_DISTANCE);
    }

    @Override
    protected boolean canHunt() {
        return false;
    }

    @Override
    public ArmPose getArmPose() {
        return this.isAggressive() && this.getHeldItem() != null ? ArmPose.ATTACKING : ArmPose.DEFAULT;
    }

    static boolean isNemesis(EntityLivingBase entity) {
        return entity instanceof EntityWither
            || entity instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == 1;
    }

    @Override
    protected EntityLivingBase findTarget() {
        if (this.getEnemy() != null) return this.getEnemy();
        EntityPlayer player = Surroundings.nearestPlayer(this, other -> this.getDistanceSqToEntity(other) < 144);
        return player != null ? player
            : Surroundings.nearest(this, EntityLivingBase.class, EntityPiglinBrute::isNemesis);
    }

    @Override
    protected void think() {
        boolean fought = this.getAttackTarget() != null;
        super.think();
        if (this.getAttackTarget() != null && !fought) this.playAngrySound();
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.getAttackTarget() != null && this.rand.nextFloat() < ANGRY_SOUND_CHANCE) this.playAngrySound();
    }

    private void playAngrySound() {
        this.playSound(this.getSound("angry"), this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    protected void onHurtBy(EntityLivingBase attacker) {
        if (!(attacker instanceof EntityAbstractPiglin)) this.retaliate(attacker);
    }

    @Override
    protected String getSoundName() {
        return "piglin_brute";
    }

    @Override
    protected String getLivingSound() {
        return this.getSound("ambient");
    }

    /** It stays with what it guards. */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("HomeX"))
            this.setHomeArea(tag.getInteger("HomeX"), tag.getInteger("HomeY"), tag.getInteger("HomeZ"), HOME_DISTANCE);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (!this.hasHome()) return;
        tag.setInteger("HomeX", this.getHomePosition().posX);
        tag.setInteger("HomeY", this.getHomePosition().posY);
        tag.setInteger("HomeZ", this.getHomePosition().posZ);
    }
}
